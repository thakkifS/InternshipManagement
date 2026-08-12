package com.gamage.internship.controller;

import com.gamage.internship.document.WorkLog;
import com.gamage.internship.service.WorkLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/work-logs")
@RequiredArgsConstructor
@Tag(name = "Work Logs", description = "Work log management endpoints")
public class WorkLogController {
    
    private final WorkLogService workLogService;
    
    @PostMapping
    @Operation(summary = "Create new work log")
    public ResponseEntity<WorkLog> createWorkLog(@Valid @RequestBody WorkLog workLog) {
        return ResponseEntity.ok(workLogService.createWorkLog(workLog));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get work log by ID")
    public ResponseEntity<WorkLog> getWorkLogById(@PathVariable String id) {
        return ResponseEntity.ok(workLogService.getWorkLogById(id).orElseThrow(() -> new RuntimeException("Work log not found")));
    }
    
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all work logs")
    public ResponseEntity<List<WorkLog>> getAllWorkLogs() {
        return ResponseEntity.ok(workLogService.getAllWorkLogs());
    }
    
    @GetMapping("/intern/{internId}")
    @Operation(summary = "Get work logs by intern")
    public ResponseEntity<List<WorkLog>> getWorkLogsByIntern(@PathVariable String internId) {
        return ResponseEntity.ok(workLogService.getWorkLogsByIntern(internId));
    }
    
    @GetMapping("/intern/{internId}/date/{date}")
    @Operation(summary = "Get work logs by intern and date")
    public ResponseEntity<List<WorkLog>> getWorkLogsByInternAndDate(
            @PathVariable String internId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(workLogService.getWorkLogsByInternAndDate(internId, date));
    }
    
    @GetMapping("/task/{taskId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get work logs by task")
    public ResponseEntity<List<WorkLog>> getWorkLogsByTask(@PathVariable String taskId) {
        return ResponseEntity.ok(workLogService.getWorkLogsByTask(taskId));
    }
    
    @GetMapping("/range")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get work logs by date range")
    public ResponseEntity<List<WorkLog>> getWorkLogsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(workLogService.getWorkLogsByDateRange(startDate, endDate));
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update work log")
    public ResponseEntity<WorkLog> updateWorkLog(@PathVariable String id, @RequestBody WorkLog workLog) {
        return ResponseEntity.ok(workLogService.updateWorkLog(id, workLog));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete work log")
    public ResponseEntity<Void> deleteWorkLog(@PathVariable String id) {
        workLogService.deleteWorkLog(id);
        return ResponseEntity.ok().build();
    }
}
