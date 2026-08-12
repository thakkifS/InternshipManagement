package com.gamage.internship.controller;

import com.gamage.internship.document.Task;
import com.gamage.internship.model.TaskPriority;
import com.gamage.internship.model.TaskStatus;
import com.gamage.internship.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Tag(name = "Tasks", description = "Task management endpoints")
public class TaskController {
    
    private final TaskService taskService;
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create new task")
    public ResponseEntity<Task> createTask(@Valid @RequestBody Task task) {
        return ResponseEntity.ok(taskService.createTask(task));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get task by ID")
    public ResponseEntity<Task> getTaskById(@PathVariable String id) {
        return ResponseEntity.ok(taskService.getTaskById(id).orElseThrow(() -> new RuntimeException("Task not found")));
    }
    
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all tasks")
    public ResponseEntity<List<Task>> getAllTasks() {
        return ResponseEntity.ok(taskService.getAllTasks());
    }
    
    @GetMapping("/project/{projectId}")
    @Operation(summary = "Get tasks by project")
    public ResponseEntity<List<Task>> getTasksByProject(@PathVariable String projectId) {
        return ResponseEntity.ok(taskService.getTasksByProject(projectId));
    }
    
    @GetMapping("/intern/{internId}")
    @Operation(summary = "Get tasks assigned to intern")
    public ResponseEntity<List<Task>> getTasksByIntern(@PathVariable String internId) {
        return ResponseEntity.ok(taskService.getTasksByIntern(internId));
    }
    
    @GetMapping("/creator/{createdBy}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get tasks by creator")
    public ResponseEntity<List<Task>> getTasksByCreator(@PathVariable String createdBy) {
        return ResponseEntity.ok(taskService.getTasksByCreator(createdBy));
    }
    
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get tasks by status")
    public ResponseEntity<List<Task>> getTasksByStatus(@PathVariable TaskStatus status) {
        return ResponseEntity.ok(taskService.getTasksByStatus(status));
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update task")
    public ResponseEntity<Task> updateTask(@PathVariable String id, @RequestBody Task task) {
        return ResponseEntity.ok(taskService.updateTask(id, task));
    }
    
    @PatchMapping("/{id}/status")
    @Operation(summary = "Update task status")
    public ResponseEntity<Task> updateTaskStatus(@PathVariable String id, @RequestParam TaskStatus status) {
        return ResponseEntity.ok(taskService.updateTaskStatus(id, status));
    }
    
    @PatchMapping("/{id}/priority")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update task priority")
    public ResponseEntity<Task> updateTaskPriority(@PathVariable String id, @RequestParam TaskPriority priority) {
        return ResponseEntity.ok(taskService.updateTaskPriority(id, priority));
    }

    @PatchMapping("/{id}/progress")
    @Operation(summary = "Update task progress")
    public ResponseEntity<Task> updateTaskProgress(@PathVariable String id, @RequestParam int progress) {
        return ResponseEntity.ok(taskService.updateTaskProgress(id, progress));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete task")
    public ResponseEntity<Void> deleteTask(@PathVariable String id) {
        taskService.deleteTask(id);
        return ResponseEntity.ok().build();
    }
}
