package com.gamage.internship.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "work_logs")
public class WorkLog {
    
    @Id
    private String id;
    
    @NotBlank(message = "Intern is required")
    private String internId;
    
    private String taskId;
    
    @NotNull(message = "Work log date is required")
    @PastOrPresent(message = "Work log date cannot be in the future")
    private LocalDate date;
    
    private String description;

    @NotBlank(message = "Completed work is required")
    @Size(max = 2000, message = "Completed work cannot exceed 2000 characters")
    private String completedWork;

    private String currentWork;

    private String challenges;
    
    @Min(value = 1, message = "Hours worked must be at least 1")
    @Max(value = 24, message = "Hours worked cannot exceed 24")
    private int hoursWorked;

    @NotBlank(message = "Next day plan is required")
    @Size(max = 2000, message = "Next day plan cannot exceed 2000 characters")
    private String nextDayPlan;

    private String supervisorFeedback;

    private boolean reviewed;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}
