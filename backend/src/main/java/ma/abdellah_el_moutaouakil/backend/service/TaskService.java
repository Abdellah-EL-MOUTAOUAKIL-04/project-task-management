package ma.abdellah_el_moutaouakil.backend.service;

import ma.abdellah_el_moutaouakil.backend.entities.Task;

import java.util.List;

public interface TaskService {
    Task createTask(Task task);
    Task updateTask(Long taskId, Task task);
    Task markTaskAsCompleted(Long taskId);
    void deleteTask(Long taskId);
    List<Task> getAllTasksByProjectId(Long projectId);
}
