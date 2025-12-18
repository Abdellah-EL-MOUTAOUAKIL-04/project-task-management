package ma.abdellah_el_moutaouakil.backend.controllers;

import ma.abdellah_el_moutaouakil.backend.dtos.request.task.TaskRequestDTO;
import ma.abdellah_el_moutaouakil.backend.dtos.request.task.TaskUpdateRequestDTO;
import ma.abdellah_el_moutaouakil.backend.dtos.response.task.TaskResponseDTO;
import ma.abdellah_el_moutaouakil.backend.entities.Task;
import ma.abdellah_el_moutaouakil.backend.mappers.TaskMapper;
import ma.abdellah_el_moutaouakil.backend.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    @Autowired
    private TaskService taskService;
    @Autowired
    private TaskMapper taskMapper;

    @GetMapping("/{projectId}/project")
    public ResponseEntity<List<TaskResponseDTO>> getProjectTasks(@PathVariable Long projectId) {
        List<Task> tasks = taskService.getAllTasksByProjectId(projectId);
        List<TaskResponseDTO> taskDTOs = taskMapper.toResponseDTOList(tasks);
        return ResponseEntity.ok(taskDTOs);
    }

    @PostMapping
    public ResponseEntity<TaskResponseDTO> createTask(@Valid @RequestBody TaskRequestDTO taskRequestDTO) {
        Task task = taskMapper.toEntity(taskRequestDTO);
        Task createdTask = taskService.createTask(task);
        TaskResponseDTO responseDTO = taskMapper.toResponseDTO(createdTask);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @PatchMapping("/{taskId}")
    public ResponseEntity<TaskResponseDTO> updateTask(@PathVariable Long taskId,
                                                      @Valid @RequestBody TaskUpdateRequestDTO updateDTO) {
        Task taskUpdates = taskMapper.updateDTOToEntity(updateDTO);
        Task updatedTask = taskService.updateTask(taskId, taskUpdates);
        TaskResponseDTO responseDTO = taskMapper.toResponseDTO(updatedTask);
        return ResponseEntity.ok(responseDTO);
    }

    @PatchMapping("/{taskId}/complete")
    public ResponseEntity<TaskResponseDTO> markTaskAsCompleted(@PathVariable Long taskId) {
        Task completedTask = taskService.markTaskAsCompleted(taskId);
        TaskResponseDTO responseDTO = taskMapper.toResponseDTO(completedTask);
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long taskId) {
        taskService.deleteTask(taskId);
        return ResponseEntity.noContent().build();
    }
}
