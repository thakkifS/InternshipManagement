package com.gamage.internship.service;

import com.gamage.internship.document.Submission;
import com.gamage.internship.model.SubmissionStatus;
import com.gamage.internship.repository.SubmissionRepository;
import com.gamage.internship.repository.TaskRepository;
import com.gamage.internship.model.TaskStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SubmissionService {
    
    private final SubmissionRepository submissionRepository;
    private final TaskRepository taskRepository;
    
    public Submission createSubmission(Submission submission) {
        var assignedTask = taskRepository.findById(submission.getTaskId())
                .orElseThrow(() -> new IllegalArgumentException("Selected task does not exist"));
        if (!assignedTask.getAssignedInternId().equals(submission.getInternId())) {
            throw new IllegalArgumentException("You can only submit work for your own assigned task");
        }
        if (submissionRepository.findByTaskId(submission.getTaskId()).stream()
                .anyMatch(existing -> existing.getStatus() == SubmissionStatus.PENDING)) {
            throw new IllegalArgumentException("This task already has a pending submission");
        }
        submission.setCreatedAt(LocalDateTime.now());
        submission.setUpdatedAt(LocalDateTime.now());
        submission.setSubmittedAt(LocalDateTime.now());
        if (submission.getStatus() == null) {
            submission.setStatus(SubmissionStatus.PENDING);
        }
        
        Submission saved = submissionRepository.save(submission);
        taskRepository.findById(submission.getTaskId()).ifPresent(task -> {
            task.setProgress(100);
            task.setStatus(TaskStatus.SUBMITTED);
            task.setUpdatedAt(LocalDateTime.now());
            taskRepository.save(task);
        });
        return saved;
    }
    
    public Optional<Submission> getSubmissionById(String id) {
        return submissionRepository.findById(id);
    }
    
    public List<Submission> getAllSubmissions() {
        return submissionRepository.findAll();
    }
    
    public List<Submission> getSubmissionsByIntern(String internId) {
        return submissionRepository.findByInternId(internId);
    }
    
    public List<Submission> getSubmissionsByTask(String taskId) {
        return submissionRepository.findByTaskId(taskId);
    }
    
    public List<Submission> getSubmissionsByStatus(SubmissionStatus status) {
        return submissionRepository.findByStatus(status);
    }
    
    public Submission reviewSubmission(String id, SubmissionStatus status, String feedback) {
        Submission submission = submissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Submission not found"));
        
        submission.setStatus(status);
        submission.setFeedback(feedback);
        submission.setReviewedAt(LocalDateTime.now());
        submission.setUpdatedAt(LocalDateTime.now());
        
        Submission saved = submissionRepository.save(submission);
        taskRepository.findById(submission.getTaskId()).ifPresent(task -> {
            task.setStatus(status == SubmissionStatus.APPROVED ? TaskStatus.COMPLETED : TaskStatus.REVISION_REQUIRED);
            task.setUpdatedAt(LocalDateTime.now());
            taskRepository.save(task);
        });
        return saved;
    }
    
    public Submission updateSubmission(String id, Submission submissionDetails) {
        Submission submission = submissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Submission not found"));
        
        if (submissionDetails.getRepositoryLink() != null) submission.setRepositoryLink(submissionDetails.getRepositoryLink());
        if (submissionDetails.getDocumentLink() != null) submission.setDocumentLink(submissionDetails.getDocumentLink());
        if (submissionDetails.getCompletionNotes() != null) submission.setCompletionNotes(submissionDetails.getCompletionNotes());
        
        submission.setUpdatedAt(LocalDateTime.now());
        return submissionRepository.save(submission);
    }
    
    public void deleteSubmission(String id) {
        submissionRepository.deleteById(id);
    }
}
