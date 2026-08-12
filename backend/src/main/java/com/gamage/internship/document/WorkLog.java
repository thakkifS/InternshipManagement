package com.gamage.internship.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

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
    
    private String internId;
    
    private String taskId;
    
    private LocalDate date;
    
    private String description;

    private String completedWork;

    private String currentWork;

    private String challenges;
    
    private int hoursWorked;

    private String nextDayPlan;

    private String supervisorFeedback;

    private boolean reviewed;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}
