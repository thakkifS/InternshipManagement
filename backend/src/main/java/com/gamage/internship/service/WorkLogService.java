package com.gamage.internship.service;

import com.gamage.internship.document.WorkLog;
import com.gamage.internship.repository.WorkLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WorkLogService {
    
    private final WorkLogRepository workLogRepository;
    
    public WorkLog createWorkLog(WorkLog workLog) {
        workLog.setCreatedAt(LocalDateTime.now());
        workLog.setUpdatedAt(LocalDateTime.now());
        
        return workLogRepository.save(workLog);
    }
    
    public Optional<WorkLog> getWorkLogById(String id) {
        return workLogRepository.findById(id);
    }
    
    public List<WorkLog> getAllWorkLogs() {
        return workLogRepository.findAll();
    }
    
    public List<WorkLog> getWorkLogsByIntern(String internId) {
        return workLogRepository.findByInternId(internId);
    }
    
    public List<WorkLog> getWorkLogsByInternAndDate(String internId, LocalDate date) {
        return workLogRepository.findByInternIdAndDate(internId, date);
    }
    
    public List<WorkLog> getWorkLogsByTask(String taskId) {
        return workLogRepository.findByTaskId(taskId);
    }
    
    public List<WorkLog> getWorkLogsByDateRange(LocalDate startDate, LocalDate endDate) {
        return workLogRepository.findByDateBetween(startDate, endDate);
    }
    
    public WorkLog updateWorkLog(String id, WorkLog workLogDetails) {
        WorkLog workLog = workLogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Work log not found"));
        
        if (workLogDetails.getDescription() != null) workLog.setDescription(workLogDetails.getDescription());
        if (workLogDetails.getCompletedWork() != null) workLog.setCompletedWork(workLogDetails.getCompletedWork());
        if (workLogDetails.getCurrentWork() != null) workLog.setCurrentWork(workLogDetails.getCurrentWork());
        if (workLogDetails.getChallenges() != null) workLog.setChallenges(workLogDetails.getChallenges());
        if (workLogDetails.getNextDayPlan() != null) workLog.setNextDayPlan(workLogDetails.getNextDayPlan());
        if (workLogDetails.getSupervisorFeedback() != null) {
            workLog.setSupervisorFeedback(workLogDetails.getSupervisorFeedback());
            workLog.setReviewed(true);
        }
        if (workLogDetails.getHoursWorked() > 0) workLog.setHoursWorked(workLogDetails.getHoursWorked());
        if (workLogDetails.getDate() != null) workLog.setDate(workLogDetails.getDate());
        
        workLog.setUpdatedAt(LocalDateTime.now());
        return workLogRepository.save(workLog);
    }
    
    public void deleteWorkLog(String id) {
        workLogRepository.deleteById(id);
    }
}
