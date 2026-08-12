package com.gamage.internship.service;

import com.gamage.internship.document.Task;
import com.gamage.internship.model.TaskPriority;
import com.gamage.internship.model.TaskStatus;
import com.gamage.internship.repository.TaskRepository;
import com.gamage.internship.repository.ProjectRepository;
import com.gamage.internship.repository.UserRepository;
import com.gamage.internship.model.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TaskService {
    
    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    
    public Task createTask(Task task) {
        validateAssignment(task.getProjectId(), task.getAssignedInternId());
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
        if (task.getStatus() == null) {
            task.setStatus(TaskStatus.TODO);
        }
        if (task.getPriority() == null) {
            task.setPriority(TaskPriority.MEDIUM);
        }
        
        return taskRepository.save(task);
    }
    
    public Optional<Task> getTaskById(String id) {
        return taskRepository.findById(id);
    }
    
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }
    
    public List<Task> getTasksByProject(String projectId) {
        return taskRepository.findByProjectId(projectId);
    }
    
    public List<Task> getTasksByIntern(String internId) {
        return taskRepository.findByAssignedInternId(internId);
    }
    
    public List<Task> getTasksByCreator(String createdBy) {
        return taskRepository.findByCreatedBy(createdBy);
    }
    
    public List<Task> getTasksByStatus(TaskStatus status) {
        return taskRepository.findByStatus(status);
    }
    
    public Task updateTask(String id, Task taskDetails) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        String projectId = taskDetails.getProjectId() != null ? taskDetails.getProjectId() : task.getProjectId();
        String internId = taskDetails.getAssignedInternId() != null ? taskDetails.getAssignedInternId() : task.getAssignedInternId();
        validateAssignment(projectId, internId);
        
        if (taskDetails.getTitle() != null) task.setTitle(taskDetails.getTitle());
        if (taskDetails.getDescription() != null) task.setDescription(taskDetails.getDescription());
        if (taskDetails.getStatus() != null) task.setStatus(taskDetails.getStatus());
        if (taskDetails.getPriority() != null) task.setPriority(taskDetails.getPriority());
        task.setProgress(taskDetails.getProgress());
        if (taskDetails.getDeadline() != null) task.setDeadline(taskDetails.getDeadline());
        if (taskDetails.getAssignedInternId() != null) task.setAssignedInternId(taskDetails.getAssignedInternId());
        if (taskDetails.getProjectId() != null) task.setProjectId(taskDetails.getProjectId());
        
        task.setUpdatedAt(LocalDateTime.now());
        return taskRepository.save(task);
    }
    
    public Task updateTaskStatus(String id, TaskStatus status) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        
        task.setStatus(status);
        task.setUpdatedAt(LocalDateTime.now());
        return taskRepository.save(task);
    }
    
    public Task updateTaskPriority(String id, TaskPriority priority) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        
        task.setPriority(priority);
        task.setUpdatedAt(LocalDateTime.now());
        return taskRepository.save(task);
    }

    public Task updateTaskProgress(String id, int progress) {
        if (progress < 0 || progress > 100) throw new IllegalArgumentException("Progress must be between 0 and 100");
        Task task = taskRepository.findById(id).orElseThrow(() -> new RuntimeException("Task not found"));
        task.setProgress(progress);
        if (task.getStatus() == TaskStatus.TODO && progress > 0) task.setStatus(TaskStatus.IN_PROGRESS);
        task.setUpdatedAt(LocalDateTime.now());
        return taskRepository.save(task);
    }
    
    public void deleteTask(String id) {
        taskRepository.deleteById(id);
    }

    private void validateAssignment(String projectId, String internId) {
        var project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Selected project does not exist"));
        var intern = userRepository.findById(internId)
                .orElseThrow(() -> new IllegalArgumentException("Selected intern does not exist"));
        if (intern.getRole() != Role.INTERN || !intern.isActive()) {
            throw new IllegalArgumentException("Tasks can only be assigned to active interns");
        }
        if (project.getAssignedInternIds() == null || !project.getAssignedInternIds().contains(internId)) {
            throw new IllegalArgumentException("The selected intern must be assigned to the project first");
        }
    }
}
