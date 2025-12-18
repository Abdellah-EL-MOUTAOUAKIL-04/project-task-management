package ma.abdellah_el_moutaouakil.backend.service.impl;

import jakarta.transaction.Transactional;
import ma.abdellah_el_moutaouakil.backend.entities.Project;
import ma.abdellah_el_moutaouakil.backend.entities.Task;
import ma.abdellah_el_moutaouakil.backend.exceptions.TaskNotFoundException;
import ma.abdellah_el_moutaouakil.backend.repositories.TaskRepository;
import ma.abdellah_el_moutaouakil.backend.service.ProjectService;
import ma.abdellah_el_moutaouakil.backend.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service @Transactional
public class TaskServiceImpl implements TaskService {
    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private ProjectService projectService;

    @Override
    public Task createTask(Task task) {
        return taskRepository.save(task);
    }

    @Override
    public Task updateTask(Long taskId, Task taskUpdate) {
        Task existingTask = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + taskId));
        taskUpdate.setId(existingTask.getId());
        return taskRepository.save(taskUpdate);
    }

    @Override
    public Task markTaskAsCompleted(Long taskId) {
        Task task = taskRepository.findById(taskId).orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + taskId));
        task.setCompleted(true);
        return taskRepository.save(task);
    }

    @Override
    public void deleteTask(Long taskId) {
        Task task= taskRepository.findById(taskId).orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + taskId));
        taskRepository.delete(task);
    }

    @Override
    public List<Task> getAllTasksByProjectId(Long projectId) {
        Project project=projectService.getProjectDetails(projectId);
        return taskRepository.findByProjectId(projectId);
    }
}
