package com.gamage.internship.repository;

import com.gamage.internship.document.Submission;
import com.gamage.internship.model.SubmissionStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubmissionRepository extends MongoRepository<Submission, String> {
    List<Submission> findByInternId(String internId);
    List<Submission> findByTaskId(String taskId);
    List<Submission> findByStatus(SubmissionStatus status);
    List<Submission> findByInternIdAndStatus(String internId, SubmissionStatus status);
}
