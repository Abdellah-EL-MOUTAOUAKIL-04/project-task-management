package ma.abdellah_el_moutaouakil.backend.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import ma.abdellah_el_moutaouakil.backend.dtos.request.task.TaskRequestDTO;
import ma.abdellah_el_moutaouakil.backend.dtos.request.task.TaskUpdateRequestDTO;
import ma.abdellah_el_moutaouakil.backend.dtos.response.task.TaskResponseDTO;
import ma.abdellah_el_moutaouakil.backend.entities.Task;
import ma.abdellah_el_moutaouakil.backend.mappers.TaskMapper;
import ma.abdellah_el_moutaouakil.backend.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@WithMockUser
class TaskControllerTest {

    @Mock
    private TaskService taskService;

    @Mock
    private TaskMapper taskMapper;

    @InjectMocks
    private TaskController taskController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(taskController).build();
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    @Test
    void getProjectTasks_ShouldReturnListOfTasks() throws Exception {
        // Given
        Long projectId = 1L;
        Task task1 = new Task();
        task1.setId(1L);
        task1.setTitle("Task 1");

        Task task2 = new Task();
        task2.setId(2L);
        task2.setTitle("Task 2");

        List<Task> tasks = Arrays.asList(task1, task2);

        TaskResponseDTO responseDTO1 = new TaskResponseDTO();
        responseDTO1.setId(1L);
        responseDTO1.setTitle("Task 1");

        TaskResponseDTO responseDTO2 = new TaskResponseDTO();
        responseDTO2.setId(2L);
        responseDTO2.setTitle("Task 2");

        List<TaskResponseDTO> responseDTOs = Arrays.asList(responseDTO1, responseDTO2);

        when(taskService.getAllTasksByProjectId(projectId)).thenReturn(tasks);
        when(taskMapper.toResponseDTOList(tasks)).thenReturn(responseDTOs);

        // When & Then
        mockMvc.perform(get("/api/tasks/{projectId}/project", projectId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Task 1"));

        verify(taskService).getAllTasksByProjectId(projectId);
        verify(taskMapper).toResponseDTOList(tasks);
    }

    @Test
    void createTask_ShouldReturnCreatedTask() throws Exception {
        // Given
        TaskRequestDTO requestDTO = new TaskRequestDTO();
        requestDTO.setTitle("New Task");
        requestDTO.setDescription("Task Description");
        requestDTO.setDueDate(LocalDate.now().plusDays(7));
        requestDTO.setProjectId(1L); // Ajout du projectId requis

        Task task = new Task();
        task.setTitle("New Task");
        task.setDescription("Task Description");

        Task createdTask = new Task();
        createdTask.setId(1L);
        createdTask.setTitle("New Task");
        createdTask.setDescription("Task Description");

        TaskResponseDTO responseDTO = new TaskResponseDTO();
        responseDTO.setId(1L);
        responseDTO.setTitle("New Task");
        responseDTO.setDescription("Task Description");

        when(taskMapper.toEntity(any(TaskRequestDTO.class))).thenReturn(task);
        when(taskService.createTask(any(Task.class))).thenReturn(createdTask);
        when(taskMapper.toResponseDTO(any(Task.class))).thenReturn(responseDTO);

        // When & Then
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("New Task"));

        verify(taskMapper).toEntity(any(TaskRequestDTO.class));
        verify(taskService).createTask(any(Task.class));
        verify(taskMapper).toResponseDTO(any(Task.class));
    }

    @Test
    void updateTask_ShouldReturnUpdatedTask() throws Exception {
        // Given
        Long taskId = 1L;
        TaskUpdateRequestDTO updateDTO = new TaskUpdateRequestDTO();
        updateDTO.setTitle("Updated Task");

        Task taskUpdates = new Task();
        taskUpdates.setTitle("Updated Task");

        Task updatedTask = new Task();
        updatedTask.setId(taskId);
        updatedTask.setTitle("Updated Task");

        TaskResponseDTO responseDTO = new TaskResponseDTO();
        responseDTO.setId(taskId);
        responseDTO.setTitle("Updated Task");

        when(taskMapper.updateDTOToEntity(any(TaskUpdateRequestDTO.class))).thenReturn(taskUpdates);
        when(taskService.updateTask(eq(taskId), any(Task.class))).thenReturn(updatedTask);
        when(taskMapper.toResponseDTO(any(Task.class))).thenReturn(responseDTO);

        // When & Then
        mockMvc.perform(put("/api/tasks/{taskId}", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(taskId))
                .andExpect(jsonPath("$.title").value("Updated Task"));

        verify(taskMapper).updateDTOToEntity(any(TaskUpdateRequestDTO.class));
        verify(taskService).updateTask(eq(taskId), any(Task.class));
        verify(taskMapper).toResponseDTO(any(Task.class));
    }

    @Test
    void markTaskAsCompleted_ShouldReturnCompletedTask() throws Exception {
        // Given
        Long taskId = 1L;
        Task completedTask = new Task();
        completedTask.setId(taskId);
        completedTask.setCompleted(true);

        TaskResponseDTO responseDTO = new TaskResponseDTO();
        responseDTO.setId(taskId);
        responseDTO.setCompleted(true);

        when(taskService.markTaskAsCompleted(taskId)).thenReturn(completedTask);
        when(taskMapper.toResponseDTO(any(Task.class))).thenReturn(responseDTO);

        // When & Then
        mockMvc.perform(patch("/api/tasks/{taskId}/complete", taskId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(taskId))
                .andExpect(jsonPath("$.completed").value(true));

        verify(taskService).markTaskAsCompleted(taskId);
        verify(taskMapper).toResponseDTO(any(Task.class));
    }

    @Test
    void deleteTask_ShouldReturnNoContent() throws Exception {
        // Given
        Long taskId = 1L;
        doNothing().when(taskService).deleteTask(taskId);

        // When & Then
        mockMvc.perform(delete("/api/tasks/{taskId}", taskId))
                .andExpect(status().isNoContent());

        verify(taskService).deleteTask(taskId);
    }
}
