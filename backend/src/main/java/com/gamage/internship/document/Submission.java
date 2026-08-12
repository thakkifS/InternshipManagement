package com.gamage.internship.document;

import com.gamage.internship.model.SubmissionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "submissions")
public class Submission {
    
    @Id
    private String id;
    
    private String taskId;
    
    private String internId;
    
    private String repositoryLink;
    
    private String documentLink;
    
    private String completionNotes;
    
    private SubmissionStatus status;
    
    private String feedback;
    
    private LocalDateTime submittedAt;
    
    private LocalDateTime reviewedAt;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}
