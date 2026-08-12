package com.gamage.internship.document;

import com.gamage.internship.model.ProjectStatus;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
    @Size(min = 3, max = 120, message = "Project name must be between 3 and 120 characters")
    private String name;
    
    @NotBlank(message = "Project description is required")
    @Size(min = 10, max = 2000, message = "Project description must be between 10 and 2000 characters")
    private String description;

    @Size(max = 20, message = "A project can have at most 20 technologies")
    private List<String> technologies;

    @NotNull(message = "Project status is required")
    private ProjectStatus status;
    
    private List<String> assignedInternIds;
    
    private String createdBy;
    
    private LocalDateTime startDate;
    
    @FutureOrPresent(message = "Deadline cannot be in the past")
    @NotNull(message = "Project deadline is required")
    private LocalDateTime endDate;
    
    private boolean active;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}
