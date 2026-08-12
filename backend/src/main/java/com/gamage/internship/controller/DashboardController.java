package com.gamage.internship.controller;

import com.gamage.internship.document.Submission;
import com.gamage.internship.document.Task;
import com.gamage.internship.model.Role;
import com.gamage.internship.model.SubmissionStatus;
import com.gamage.internship.model.TaskStatus;
import com.gamage.internship.repository.ProjectRepository;
import com.gamage.internship.repository.SubmissionRepository;
import com.gamage.internship.repository.TaskRepository;
import com.gamage.internship.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class DashboardController {
    private final UserRepository users;
    private final ProjectRepository projects;
    private final TaskRepository tasks;
    private final SubmissionRepository submissions;

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        List<Task> allTasks = tasks.findAll();
        Map<String, Long> result = new LinkedHashMap<>();
        result.put("activeInterns", (long) users.findByRoleAndActive(Role.INTERN, true).size());
        result.put("activeProjects", (long) projects.findByActive(true).size());
        result.put("pendingTasks", allTasks.stream().filter(t -> t.getStatus() != TaskStatus.COMPLETED).count());
        result.put("completedTasks", allTasks.stream().filter(t -> t.getStatus() == TaskStatus.COMPLETED).count());
        result.put("overdueTasks", allTasks.stream().filter(t -> t.getDeadline() != null && t.getDeadline().isBefore(LocalDateTime.now()) && t.getStatus() != TaskStatus.COMPLETED).count());
        result.put("pendingSubmissions", (long) submissions.findByStatus(SubmissionStatus.PENDING).size());
        return result;
    }

    @GetMapping("/recent-activity")
    public List<Map<String, Object>> recentActivity() {
        return submissions.findAll().stream()
                .sorted(Comparator.comparing(Submission::getUpdatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(6)
                .map(s -> Map.<String, Object>of(
                        "message", "Submission " + s.getStatus().name().toLowerCase().replace('_', ' '),
                        "taskId", s.getTaskId(),
                        "internId", s.getInternId(),
                        "time", s.getUpdatedAt() == null ? "" : s.getUpdatedAt().toString()))
                .toList();
    }
}
