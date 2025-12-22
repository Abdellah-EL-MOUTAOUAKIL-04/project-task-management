package ma.abdellah_el_moutaouakil.backend.service.impl;

import jakarta.transaction.Transactional;
import ma.abdellah_el_moutaouakil.backend.dtos.response.project.ProjectProgressResponseDTO;
import ma.abdellah_el_moutaouakil.backend.entities.Project;
import ma.abdellah_el_moutaouakil.backend.entities.Task;
import ma.abdellah_el_moutaouakil.backend.exceptions.ProjectNotFoundException;
import ma.abdellah_el_moutaouakil.backend.repositories.ProjectRepository;
import ma.abdellah_el_moutaouakil.backend.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service @Transactional
public class ProjectServiceImpl implements ProjectService {
    @Autowired
    ProjectRepository projectRepository;

    @Override
    public Project createProject(Project project) {
        return projectRepository.save(project);
    }

    @Override
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    @Override
    public Project getProjectDetails(Long projectId) {
        Project project = projectRepository.findWithTasksById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found with id: " + projectId));
        System.out.println("Project Details: " + project);
        return project;
    }

    @Override
    public ProjectProgressResponseDTO projectProgress(Long projectId) {
        Project project = getProjectDetails(projectId);
        long totalTasks = project.getTasks().size();
        long completedTasks = project.getTasks().stream().filter(Task::isCompleted).count();
        double progressPercentage = (totalTasks == 0) ? 0 : (completedTasks * 100d) / totalTasks;
        return new ProjectProgressResponseDTO(totalTasks, completedTasks, progressPercentage);
    }
}
