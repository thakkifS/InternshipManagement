package com.gamage.internship.repository;

import com.gamage.internship.document.Task;
import com.gamage.internship.model.TaskStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends MongoRepository<Task, String> {
    List<Task> findByProjectId(String projectId);
    List<Task> findByAssignedInternId(String internId);
    List<Task> findByCreatedBy(String createdBy);
    List<Task> findByStatus(TaskStatus status);
    List<Task> findByAssignedInternIdAndStatus(String internId, TaskStatus status);
}
