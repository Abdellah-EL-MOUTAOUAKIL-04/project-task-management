package ma.abdellah_el_moutaouakil.backend.service.impl;

import jakarta.transaction.Transactional;
import ma.abdellah_el_moutaouakil.backend.dtos.response.project.ProjectProgressResponseDTO;
import ma.abdellah_el_moutaouakil.backend.entities.Project;
import ma.abdellah_el_moutaouakil.backend.entities.Task;
import ma.abdellah_el_moutaouakil.backend.entities.User;
import ma.abdellah_el_moutaouakil.backend.exceptions.ProjectNotFoundException;
import ma.abdellah_el_moutaouakil.backend.repositories.ProjectRepository;
import ma.abdellah_el_moutaouakil.backend.repositories.UserRepository;
import ma.abdellah_el_moutaouakil.backend.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service @Transactional
public class ProjectServiceImpl implements ProjectService {
    @Autowired
    ProjectRepository projectRepository;

    @Autowired
    UserRepository userRepository;

    @Override
    public Project createProject(Project project) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        project.setOwner(owner);
        return projectRepository.save(project);
    }

    @Override
    public List<Project> getAllProjects() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        return projectRepository.findByOwner(user);
    }

    @Override
    public Project getProjectDetails(Long projectId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Project project = projectRepository.findWithTasksById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found with id: " + projectId));

        // Vérifier que le projet appartient à l'utilisateur connecté
        if (!project.getOwner().getUsername().equals(username)) {
            throw new ProjectNotFoundException("Project not found with id: " + projectId);
        }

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
