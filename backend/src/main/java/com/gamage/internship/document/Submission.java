package com.gamage.internship.document;

import com.gamage.internship.model.SubmissionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "submissions")
public class Submission {
    
    @Id
    private String id;
    
    @NotBlank(message = "Task is required")
    private String taskId;
    
    @NotBlank(message = "Intern is required")
    private String internId;
    
    @NotBlank(message = "Repository URL is required")
    @Pattern(regexp = "^https?://.+", message = "Repository URL must start with http:// or https://")
    private String repositoryLink;
    
    @Pattern(regexp = "^$|^https?://.+", message = "Document URL must start with http:// or https://")
    private String documentLink;
    
    @NotBlank(message = "Completion notes are required")
    @Size(min = 10, max = 2000, message = "Completion notes must be between 10 and 2000 characters")
    private String completionNotes;
    
    private SubmissionStatus status;
    
    private String feedback;
    
    private LocalDateTime submittedAt;
    
    private LocalDateTime reviewedAt;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}
