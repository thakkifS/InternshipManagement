package com.gamage.internship.repository;

import com.gamage.internship.document.Project;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends MongoRepository<Project, String> {
    List<Project> findByCreatedBy(String createdBy);
    List<Project> findByActive(boolean active);
    List<Project> findByAssignedInternIdsContaining(String internId);
}
