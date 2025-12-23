package ma.abdellah_el_moutaouakil.backend.service;

import ma.abdellah_el_moutaouakil.backend.dtos.response.project.ProjectProgressResponseDTO;
import ma.abdellah_el_moutaouakil.backend.entities.Project;
import ma.abdellah_el_moutaouakil.backend.entities.Task;
import ma.abdellah_el_moutaouakil.backend.entities.User;
import ma.abdellah_el_moutaouakil.backend.exceptions.ProjectNotFoundException;
import ma.abdellah_el_moutaouakil.backend.repositories.ProjectRepository;
import ma.abdellah_el_moutaouakil.backend.repositories.UserRepository;
import ma.abdellah_el_moutaouakil.backend.service.impl.ProjectServiceImpl;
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

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private ProjectServiceImpl projectService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .password("password")
                .roles(new HashSet<>(Arrays.asList("ROLE_USER")))
                .build();

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken("testuser", "password");
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
    }

    @Test
    void testCreateProject() {
        // Given
        Project project = new Project();
        project.setTitle("Test Project");
        project.setDescription("Test Description");

        Project savedProject = new Project();
        savedProject.setId(1L);
        savedProject.setTitle("Test Project");
        savedProject.setDescription("Test Description");
        savedProject.setOwner(testUser);

        when(projectRepository.save(any(Project.class))).thenReturn(savedProject);

        // When
        Project result = projectService.createProject(project);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Test Project");
        assertThat(result.getOwner()).isEqualTo(testUser);
        verify(projectRepository).save(any(Project.class));
    }

    @Test
    void testGetAllProjects() {
        // Given
        List<Project> projects = Arrays.asList(
                createProjectWithOwner(1L, "Project 1", testUser),
                createProjectWithOwner(2L, "Project 2", testUser)
        );
        when(projectRepository.findByOwner(testUser)).thenReturn(projects);

        // When
        List<Project> result = projectService.getAllProjects();

        // Then
        assertThat(result).hasSize(2);
        assertThat(result).extracting("title")
                .containsExactly("Project 1", "Project 2");
        verify(projectRepository).findByOwner(testUser);
    }

    @Test
    void testGetProjectDetails_Success() {
        // Given
        Long projectId = 1L;
        Project project = createProjectWithOwner(projectId, "Test Project", testUser);
        when(projectRepository.findWithTasksById(projectId)).thenReturn(Optional.of(project));

        // When
        Project result = projectService.getProjectDetails(projectId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(projectId);
        assertThat(result.getTitle()).isEqualTo("Test Project");
        verify(projectRepository).findWithTasksById(projectId);
    }

    @Test
    void testGetProjectDetails_NotFound() {
        // Given
        Long projectId = 999L;
        when(projectRepository.findWithTasksById(projectId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> projectService.getProjectDetails(projectId))
                .isInstanceOf(ProjectNotFoundException.class)
                .hasMessage("Project not found with id: " + projectId);
        verify(projectRepository).findWithTasksById(projectId);
    }

    @Test
    void testProjectProgress_WithNoTasks() {
        // Given
        Long projectId = 1L;
        Project project = createProjectWithOwner(projectId, "Empty Project", testUser);
        project.setTasks(Collections.emptyList());
        when(projectRepository.findWithTasksById(projectId)).thenReturn(Optional.of(project));

        // When
        ProjectProgressResponseDTO result = projectService.projectProgress(projectId);

        // Then
        assertThat(result.getTotalTasks()).isEqualTo(0);
        assertThat(result.getCompletedTasks()).isEqualTo(0);
        assertThat(result.getProgressPercentage()).isEqualTo(0.0);
    }

    @Test
    void testProjectProgress_WithMixedTasks() {
        // Given
        Long projectId = 1L;
        Project project = createProjectWithOwner(projectId, "Test Project", testUser);

        Task completedTask1 = createTask(1L, "Task 1", true);
        Task completedTask2 = createTask(2L, "Task 2", true);
        Task incompleteTask = createTask(3L, "Task 3", false);

        project.setTasks(Arrays.asList(completedTask1, completedTask2, incompleteTask));
        when(projectRepository.findWithTasksById(projectId)).thenReturn(Optional.of(project));

        // When
        ProjectProgressResponseDTO result = projectService.projectProgress(projectId);

        // Then
        assertThat(result.getTotalTasks()).isEqualTo(3);
        assertThat(result.getCompletedTasks()).isEqualTo(2);
        assertThat(result.getProgressPercentage()).isEqualTo(66.66666666666667);
    }

    @Test
    void testProjectProgress_AllTasksCompleted() {
        // Given
        Long projectId = 1L;
        Project project = createProjectWithOwner(projectId, "Completed Project", testUser);

        Task task1 = createTask(1L, "Task 1", true);
        Task task2 = createTask(2L, "Task 2", true);

        project.setTasks(Arrays.asList(task1, task2));
        when(projectRepository.findWithTasksById(projectId)).thenReturn(Optional.of(project));

        // When
        ProjectProgressResponseDTO result = projectService.projectProgress(projectId);

        // Then
        assertThat(result.getTotalTasks()).isEqualTo(2);
        assertThat(result.getCompletedTasks()).isEqualTo(2);
        assertThat(result.getProgressPercentage()).isEqualTo(100.0);
    }

    private Project createProjectWithOwner(Long id, String title, User owner) {
        Project project = new Project();
        project.setId(id);
        project.setTitle(title);
        project.setOwner(owner);
        return project;
    }

    private Project createProject(Long id, String title) {
        Project project = new Project();
        project.setId(id);
        project.setTitle(title);
        return project;
    }

    private Task createTask(Long id, String title, boolean completed) {
        Task task = new Task();
        task.setId(id);
        task.setTitle(title);
        task.setCompleted(completed);
        return task;
    }
}
