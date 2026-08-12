package com.gamage.internship.document;

import com.gamage.internship.model.TaskPriority;
import com.gamage.internship.model.TaskStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.FutureOrPresent;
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
@Document(collection = "tasks")
public class Task {
    
    @Id
    private String id;
    
    @NotBlank(message = "Project is required")
    private String projectId;
    
    @NotBlank(message = "Assigned intern is required")
    private String assignedInternId;
    
    @NotBlank(message = "Task title is required")
    @Size(min = 3, max = 150, message = "Task title must be between 3 and 150 characters")
    private String title;
    
    @NotBlank(message = "Task description is required")
    @Size(min = 10, max = 3000, message = "Task description must be between 10 and 3000 characters")
    private String description;
    
    private TaskStatus status;
    
    @NotNull(message = "Task priority is required")
    private TaskPriority priority;

    @Min(value = 0, message = "Progress cannot be below 0")
    @Max(value = 100, message = "Progress cannot exceed 100")
    private int progress;
    
    @NotNull(message = "Task deadline is required")
    @FutureOrPresent(message = "Task deadline cannot be in the past")
    private LocalDateTime deadline;
    
    private String createdBy;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}
