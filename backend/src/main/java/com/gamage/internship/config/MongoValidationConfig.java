package com.gamage.internship.config;

import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Order(1)
@RequiredArgsConstructor
public class MongoValidationConfig implements CommandLineRunner {
    private final MongoTemplate mongo;

    @Override
    public void run(String... args) {
        apply("users", schema(List.of("email", "password", "fullName", "role", "active"), new Document()
                .append("email", stringPattern("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))
                .append("password", stringMin(6))
                .append("fullName", stringMin(2))
                .append("role", enumString("ADMIN", "INTERN"))
                .append("active", new Document("bsonType", "bool"))));
        apply("projects", schema(List.of("name", "description", "status", "endDate"), new Document()
                .append("name", stringMin(3)).append("description", stringMin(10))
                .append("status", enumString("PLANNED", "IN_PROGRESS", "COMPLETED", "ON_HOLD"))
                .append("endDate", new Document("bsonType", "date"))));
        apply("tasks", schema(List.of("projectId", "assignedInternId", "title", "description", "priority", "progress", "deadline"), new Document()
                .append("projectId", stringMin(1)).append("assignedInternId", stringMin(1))
                .append("title", stringMin(3)).append("description", stringMin(10))
                .append("priority", enumString("LOW", "MEDIUM", "HIGH", "URGENT"))
                .append("progress", new Document("bsonType", "int").append("minimum", 0).append("maximum", 100))
                .append("deadline", new Document("bsonType", "date"))));
        apply("work_logs", schema(List.of("internId", "date", "completedWork", "hoursWorked", "nextDayPlan"), new Document()
                .append("internId", stringMin(1)).append("date", new Document("bsonType", "date"))
                .append("completedWork", stringMin(1))
                .append("hoursWorked", new Document("bsonType", "int").append("minimum", 1).append("maximum", 24))
                .append("nextDayPlan", stringMin(1))));
        apply("submissions", schema(List.of("taskId", "internId", "repositoryLink", "completionNotes", "status"), new Document()
                .append("taskId", stringMin(1)).append("internId", stringMin(1))
                .append("repositoryLink", stringPattern("^https?://.+"))
                .append("completionNotes", stringMin(10))
                .append("status", enumString("PENDING", "APPROVED", "REVISION_REQUIRED"))));

        mongo.getCollection("tasks").createIndex(new Document("assignedInternId", 1));
        mongo.getCollection("projects").createIndex(new Document("assignedInternIds", 1));
        mongo.getCollection("submissions").createIndex(new Document("taskId", 1).append("internId", 1));
    }

    private void apply(String collection, Document jsonSchema) {
        if (!mongo.collectionExists(collection)) mongo.createCollection(collection);
        mongo.getDb().runCommand(new Document("collMod", collection)
                .append("validator", new Document("$jsonSchema", jsonSchema))
                .append("validationLevel", "strict")
                .append("validationAction", "error"));
    }

    private Document schema(List<String> required, Document properties) {
        return new Document("bsonType", "object").append("required", required).append("properties", properties);
    }

    private Document stringMin(int minimum) {
        return new Document("bsonType", "string").append("minLength", minimum);
    }

    private Document stringPattern(String pattern) {
        return new Document("bsonType", "string").append("pattern", pattern);
    }

    private Document enumString(String... values) {
        return new Document("bsonType", "string").append("enum", List.of(values));
    }
}
