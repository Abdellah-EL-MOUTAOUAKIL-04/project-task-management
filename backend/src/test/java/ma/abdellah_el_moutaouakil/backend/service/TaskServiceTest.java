package ma.abdellah_el_moutaouakil.backend.service;

import ma.abdellah_el_moutaouakil.backend.entities.Project;
import ma.abdellah_el_moutaouakil.backend.entities.Task;
import ma.abdellah_el_moutaouakil.backend.entities.User;
import ma.abdellah_el_moutaouakil.backend.exceptions.ProjectNotFoundException;
import ma.abdellah_el_moutaouakil.backend.exceptions.TaskNotFoundException;
import ma.abdellah_el_moutaouakil.backend.repositories.ProjectRepository;
import ma.abdellah_el_moutaouakil.backend.repositories.TaskRepository;
import ma.abdellah_el_moutaouakil.backend.service.impl.TaskServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private ProjectService projectService;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private TaskServiceImpl taskService;

    private User testUser;
    private Project testProject;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .password("password")
                .roles(new HashSet<>(Arrays.asList("ROLE_USER")))
                .build();

        testProject = createProjectWithOwner(1L, "Test Project", testUser);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken("testuser", "password");
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    void testCreateTask_Success() {
        // Given
        Task task = createTask(null, "New Task", "Task description", false);
        task.setProject(testProject);

        Task savedTask = createTask(1L, "New Task", "Task description", false);
        savedTask.setProject(testProject);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));
        when(taskRepository.save(any(Task.class))).thenReturn(savedTask);

        // When
        Task result = taskService.createTask(task);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("New Task");
        verify(projectRepository).findById(1L);
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void testCreateTask_ProjectNotFound() {
        // Given
        Project project = createProject(999L, "Non-existent Project");
        Task task = createTask(null, "New Task", "Task description", false);
        task.setProject(project);

        when(projectRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> taskService.createTask(task))
                .isInstanceOf(ProjectNotFoundException.class)
                .hasMessage("Project not found with id: 999");
        verify(projectRepository).findById(999L);
        verify(taskRepository, never()).save(any());
    }

    @Test
    void testUpdateTask_Success() {
        // Given
        Long taskId = 1L;
        Task existingTask = createTask(taskId, "Old Title", "Old description", false);
        existingTask.setProject(testProject);

        Task taskUpdate = createTask(null, "Updated Title", "Updated description", false);
        Task savedTask = createTask(taskId, "Updated Title", "Updated description", false);
        savedTask.setProject(testProject);

        when(taskRepository.findById(taskId)).thenReturn(Optional.of(existingTask));
        when(taskRepository.save(any(Task.class))).thenReturn(savedTask);

        // When
        Task result = taskService.updateTask(taskId, taskUpdate);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(taskId);
        assertThat(result.getTitle()).isEqualTo("Updated Title");
        assertThat(result.getDescription()).isEqualTo("Updated description");
        verify(taskRepository).findById(taskId);
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void testUpdateTask_TaskNotFound() {
        // Given
        Long taskId = 999L;
        Task taskUpdate = createTask(null, "Updated Title", "Updated description", false);

        when(taskRepository.findById(taskId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> taskService.updateTask(taskId, taskUpdate))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessage("Task not found with id: 999");
        verify(taskRepository).findById(taskId);
        verify(taskRepository, never()).save(any());
    }

    @Test
    void testMarkTaskAsCompleted_Success() {
        // Given
        Long taskId = 1L;
        Task task = createTask(taskId, "Test Task", "Task description", false);
        task.setProject(testProject);
        Task completedTask = createTask(taskId, "Test Task", "Task description", true);
        completedTask.setProject(testProject);

        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        when(taskRepository.save(task)).thenReturn(completedTask);

        // When
        Task result = taskService.markTaskAsCompleted(taskId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.isCompleted()).isTrue();
        verify(taskRepository).findById(taskId);
        verify(taskRepository).save(task);
    }

    @Test
    void testMarkTaskAsCompleted_TaskNotFound() {
        // Given
        Long taskId = 999L;
        when(taskRepository.findById(taskId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> taskService.markTaskAsCompleted(taskId))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessage("Task not found with id: 999");
        verify(taskRepository).findById(taskId);
        verify(taskRepository, never()).save(any());
    }

    @Test
    void testDeleteTask_Success() {
        // Given
        Long taskId = 1L;
        Task task = createTask(taskId, "Test Task", "Task description", false);
        task.setProject(testProject);

        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));

        // When
        taskService.deleteTask(taskId);

        // Then
        verify(taskRepository).findById(taskId);
        verify(taskRepository).delete(task);
    }

    @Test
    void testDeleteTask_TaskNotFound() {
        // Given
        Long taskId = 999L;
        when(taskRepository.findById(taskId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> taskService.deleteTask(taskId))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessage("Task not found with id: 999");
        verify(taskRepository).findById(taskId);
        verify(taskRepository, never()).delete(any());
    }

    @Test
    void testGetAllTasksByProjectId() {
        // Given
        Long projectId = 1L;
        Project project = createProject(projectId, "Test Project");
        List<Task> tasks = Arrays.asList(
                createTask(1L, "Task 1", "Description 1", false),
                createTask(2L, "Task 2", "Description 2", true)
        );

        when(projectService.getProjectDetails(projectId)).thenReturn(project);
        when(taskRepository.findByProjectId(projectId)).thenReturn(tasks);

        // When
        List<Task> result = taskService.getAllTasksByProjectId(projectId);

        // Then
        assertThat(result).hasSize(2);
        assertThat(result).extracting("title")
                .containsExactly("Task 1", "Task 2");
        verify(projectService).getProjectDetails(projectId);
        verify(taskRepository).findByProjectId(projectId);
    }

    private Project createProject(Long id, String title) {
        Project project = new Project();
        project.setId(id);
        project.setTitle(title);
        project.setDescription("Test description");
        return project;
    }

    private Project createProjectWithOwner(Long id, String title, User owner) {
        Project project = new Project();
        project.setId(id);
        project.setTitle(title);
        project.setDescription("Test description");
        project.setOwner(owner);
        return project;
    }

    private Task createTask(Long id, String title, String description, boolean completed) {
        Task task = new Task();
        task.setId(id);
        task.setTitle(title);
        task.setDescription(description);
        task.setDueDate(LocalDate.now().plusDays(7));
        task.setCompleted(completed);
        return task;
    }
}
