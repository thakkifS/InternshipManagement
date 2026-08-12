package com.gamage.internship.document;

import com.gamage.internship.model.ProjectStatus;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "projects")
public class Project {
    
    @Id
    private String id;
    
    @NotBlank(message = "Project name is required")
    private String name;
    
    private String description;

    private List<String> technologies;

    private ProjectStatus status;
    
    private List<String> assignedInternIds;
    
    private String createdBy;
    
    private LocalDateTime startDate;
    
    @FutureOrPresent(message = "Deadline cannot be in the past")
    private LocalDateTime endDate;
    
    private boolean active;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}
