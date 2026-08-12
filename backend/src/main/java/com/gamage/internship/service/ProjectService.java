package com.gamage.internship.service;

import com.gamage.internship.document.Project;
import com.gamage.internship.model.ProjectStatus;
import com.gamage.internship.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProjectService {
    
    private final ProjectRepository projectRepository;
    
    public Project createProject(Project project) {
        project.setCreatedAt(LocalDateTime.now());
        project.setUpdatedAt(LocalDateTime.now());
        project.setActive(true);
        if (project.getStatus() == null) project.setStatus(ProjectStatus.PLANNED);
        
        return projectRepository.save(project);
    }
    
    public Optional<Project> getProjectById(String id) {
        return projectRepository.findById(id);
    }
    
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }
    
    public List<Project> getProjectsByCreator(String createdBy) {
        return projectRepository.findByCreatedBy(createdBy);
    }
    
    public List<Project> getActiveProjects() {
        return projectRepository.findByActive(true);
    }
    
    public List<Project> getProjectsByIntern(String internId) {
        return projectRepository.findByAssignedInternIdsContaining(internId);
    }
    
    public Project updateProject(String id, Project projectDetails) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        
        if (projectDetails.getName() != null) project.setName(projectDetails.getName());
        if (projectDetails.getDescription() != null) project.setDescription(projectDetails.getDescription());
        if (projectDetails.getTechnologies() != null) project.setTechnologies(projectDetails.getTechnologies());
        if (projectDetails.getStatus() != null) project.setStatus(projectDetails.getStatus());
        if (projectDetails.getAssignedInternIds() != null) project.setAssignedInternIds(projectDetails.getAssignedInternIds());
        if (projectDetails.getStartDate() != null) project.setStartDate(projectDetails.getStartDate());
        if (projectDetails.getEndDate() != null) project.setEndDate(projectDetails.getEndDate());
        
        project.setUpdatedAt(LocalDateTime.now());
        return projectRepository.save(project);
    }
    
    public Project toggleProjectActive(String id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        
        project.setActive(!project.isActive());
        project.setUpdatedAt(LocalDateTime.now());
        return projectRepository.save(project);
    }
    
    public void deleteProject(String id) {
        projectRepository.deleteById(id);
    }
}
