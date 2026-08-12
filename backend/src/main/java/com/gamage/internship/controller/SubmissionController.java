package com.gamage.internship.controller;

import com.gamage.internship.document.Submission;
import com.gamage.internship.model.SubmissionStatus;
import com.gamage.internship.service.SubmissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/submissions")
@RequiredArgsConstructor
@Tag(name = "Submissions", description = "Submission management endpoints")
public class SubmissionController {
    
    private final SubmissionService submissionService;
    
    @PostMapping
    @Operation(summary = "Create new submission")
    public ResponseEntity<Submission> createSubmission(@Valid @RequestBody Submission submission) {
        return ResponseEntity.ok(submissionService.createSubmission(submission));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get submission by ID")
    public ResponseEntity<Submission> getSubmissionById(@PathVariable String id) {
        return ResponseEntity.ok(submissionService.getSubmissionById(id).orElseThrow(() -> new RuntimeException("Submission not found")));
    }
    
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all submissions")
    public ResponseEntity<List<Submission>> getAllSubmissions() {
        return ResponseEntity.ok(submissionService.getAllSubmissions());
    }
    
    @GetMapping("/intern/{internId}")
    @Operation(summary = "Get submissions by intern")
    public ResponseEntity<List<Submission>> getSubmissionsByIntern(@PathVariable String internId) {
        return ResponseEntity.ok(submissionService.getSubmissionsByIntern(internId));
    }
    
    @GetMapping("/task/{taskId}")
    @Operation(summary = "Get submissions by task")
    public ResponseEntity<List<Submission>> getSubmissionsByTask(@PathVariable String taskId) {
        return ResponseEntity.ok(submissionService.getSubmissionsByTask(taskId));
    }
    
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get submissions by status")
    public ResponseEntity<List<Submission>> getSubmissionsByStatus(@PathVariable SubmissionStatus status) {
        return ResponseEntity.ok(submissionService.getSubmissionsByStatus(status));
    }
    
    @PostMapping("/{id}/review")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Review submission")
    public ResponseEntity<Submission> reviewSubmission(
            @PathVariable String id,
            @RequestParam SubmissionStatus status,
            @RequestParam(required = false) String feedback) {
        return ResponseEntity.ok(submissionService.reviewSubmission(id, status, feedback));
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update submission")
    public ResponseEntity<Submission> updateSubmission(@PathVariable String id, @RequestBody Submission submission) {
        return ResponseEntity.ok(submissionService.updateSubmission(id, submission));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete submission")
    public ResponseEntity<Void> deleteSubmission(@PathVariable String id) {
        submissionService.deleteSubmission(id);
        return ResponseEntity.ok().build();
    }
}
