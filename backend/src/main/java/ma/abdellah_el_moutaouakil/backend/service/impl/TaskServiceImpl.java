package ma.abdellah_el_moutaouakil.backend.service.impl;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import ma.abdellah_el_moutaouakil.backend.entities.Project;
import ma.abdellah_el_moutaouakil.backend.entities.Task;
import ma.abdellah_el_moutaouakil.backend.exceptions.ProjectNotFoundException;
import ma.abdellah_el_moutaouakil.backend.exceptions.TaskNotFoundException;
import ma.abdellah_el_moutaouakil.backend.repositories.ProjectRepository;
import ma.abdellah_el_moutaouakil.backend.repositories.TaskRepository;
import ma.abdellah_el_moutaouakil.backend.service.ProjectService;
import ma.abdellah_el_moutaouakil.backend.service.TaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service @Transactional @Slf4j
public class TaskServiceImpl implements TaskService {
    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private ProjectService projectService;
    @Autowired
    private ProjectRepository projectRepository;

    private static final Logger logger = LoggerFactory.getLogger(TaskServiceImpl.class);

    @Override
    public Task createTask(Task task) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Project project = projectRepository.findById(task.getProject().getId())
                .orElseThrow(() -> new ProjectNotFoundException("Project not found with id: " + task.getProject().getId()));

        // Vérifier que le projet appartient à l'utilisateur connecté
        if (!project.getOwner().getUsername().equals(username)) {
            throw new ProjectNotFoundException("Project not found with id: " + task.getProject().getId());
        }

        task.setProject(project);
        return taskRepository.save(task);
    }

    @Override
    public Task updateTask(Long taskId, Task taskUpdate) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Task existingTask = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + taskId));

        // Vérifier que la tâche appartient à un projet de l'utilisateur connecté
        if (!existingTask.getProject().getOwner().getUsername().equals(username)) {
            throw new TaskNotFoundException("Task not found with id: " + taskId);
        }

        taskUpdate.setId(existingTask.getId());
        taskUpdate.setProject(existingTask.getProject());
        return taskRepository.save(taskUpdate);
    }

    @Override
    public Task markTaskAsCompleted(Long taskId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + taskId));

        // Vérifier que la tâche appartient à un projet de l'utilisateur connecté
        if (!task.getProject().getOwner().getUsername().equals(username)) {
            throw new TaskNotFoundException("Task not found with id: " + taskId);
        }

        task.setCompleted(true);
        return taskRepository.save(task);
    }

    @Override
    public void deleteTask(Long taskId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + taskId));

        // Vérifier que la tâche appartient à un projet de l'utilisateur connecté
        if (!task.getProject().getOwner().getUsername().equals(username)) {
            throw new TaskNotFoundException("Task not found with id: " + taskId);
        }

        taskRepository.delete(task);
    }

    @Override
    public List<Task> getAllTasksByProjectId(Long projectId) {
        // getProjectDetails vérifie déjà l'ownership
        Project project = projectService.getProjectDetails(projectId);
        return taskRepository.findByProjectId(projectId);
    }
}
