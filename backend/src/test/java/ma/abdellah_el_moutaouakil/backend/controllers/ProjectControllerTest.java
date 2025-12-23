package ma.abdellah_el_moutaouakil.backend.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import ma.abdellah_el_moutaouakil.backend.dtos.request.project.ProjectRequestDTO;
import ma.abdellah_el_moutaouakil.backend.dtos.response.project.ProjectDetailsResponseDTO;
import ma.abdellah_el_moutaouakil.backend.dtos.response.project.ProjectProgressResponseDTO;
import ma.abdellah_el_moutaouakil.backend.dtos.response.project.ProjectResponseDTO;
import ma.abdellah_el_moutaouakil.backend.entities.Project;
import ma.abdellah_el_moutaouakil.backend.mappers.ProjectMapper;
import ma.abdellah_el_moutaouakil.backend.service.ProjectService;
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

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@WithMockUser
class ProjectControllerTest {

    @Mock
    private ProjectService projectService;

    @Mock
    private ProjectMapper projectMapper;

    @InjectMocks
    private ProjectController projectController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(projectController).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void getAllProjects_ShouldReturnListOfProjects() throws Exception {
        // Given
        Project project1 = new Project();
        project1.setId(1L);
        project1.setTitle("Project 1");

        Project project2 = new Project();
        project2.setId(2L);
        project2.setTitle("Project 2");

        List<Project> projects = Arrays.asList(project1, project2);

        ProjectResponseDTO responseDTO1 = new ProjectResponseDTO();
        responseDTO1.setId(1L);
        responseDTO1.setTitle("Project 1");

        ProjectResponseDTO responseDTO2 = new ProjectResponseDTO();
        responseDTO2.setId(2L);
        responseDTO2.setTitle("Project 2");

        List<ProjectResponseDTO> responseDTOs = Arrays.asList(responseDTO1, responseDTO2);

        when(projectService.getAllProjects()).thenReturn(projects);
        when(projectMapper.toResponseDTOList(projects)).thenReturn(responseDTOs);

        // When & Then
        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Project 1"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].title").value("Project 2"));

        verify(projectService).getAllProjects();
        verify(projectMapper).toResponseDTOList(projects);
    }

    @Test
    void createProject_ShouldReturnCreatedProject() throws Exception {
        // Given
        ProjectRequestDTO requestDTO = new ProjectRequestDTO();
        requestDTO.setTitle("New Project");
        requestDTO.setDescription("Project Description");

        Project project = new Project();
        project.setTitle("New Project");
        project.setDescription("Project Description");

        Project createdProject = new Project();
        createdProject.setId(1L);
        createdProject.setTitle("New Project");
        createdProject.setDescription("Project Description");

        ProjectResponseDTO responseDTO = new ProjectResponseDTO();
        responseDTO.setId(1L);
        responseDTO.setTitle("New Project");
        responseDTO.setDescription("Project Description");

        when(projectMapper.toEntity(any(ProjectRequestDTO.class))).thenReturn(project);
        when(projectService.createProject(any(Project.class))).thenReturn(createdProject);
        when(projectMapper.toResponseDTO(any(Project.class))).thenReturn(responseDTO);

        // When & Then
        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("New Project"))
                .andExpect(jsonPath("$.description").value("Project Description"));

        verify(projectMapper).toEntity(any(ProjectRequestDTO.class));
        verify(projectService).createProject(any(Project.class));
        verify(projectMapper).toResponseDTO(any(Project.class));
    }

    @Test
    void getProjectDetails_ShouldReturnProjectDetails() throws Exception {
        // Given
        Long projectId = 1L;
        Project project = new Project();
        project.setId(projectId);
        project.setTitle("Test Project");

        ProjectDetailsResponseDTO detailsDTO = new ProjectDetailsResponseDTO();
        detailsDTO.setId(projectId);
        detailsDTO.setTitle("Test Project");

        when(projectService.getProjectDetails(projectId)).thenReturn(project);
        when(projectMapper.toDetailsResponseDTO(project)).thenReturn(detailsDTO);

        // When & Then
        mockMvc.perform(get("/api/projects/{projectId}", projectId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(projectId))
                .andExpect(jsonPath("$.title").value("Test Project"));

        verify(projectService).getProjectDetails(projectId);
        verify(projectMapper).toDetailsResponseDTO(project);
    }

    @Test
    void getProjectProgress_ShouldReturnProjectProgress() throws Exception {
        // Given
        Long projectId = 1L;
        ProjectProgressResponseDTO progressDTO = new ProjectProgressResponseDTO();
        progressDTO.setProgressPercentage(75.0);

        when(projectService.projectProgress(projectId)).thenReturn(progressDTO);

        // When & Then
        mockMvc.perform(get("/api/projects/{projectId}/progress", projectId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.progressPercentage").value(75.0));

        verify(projectService).projectProgress(projectId);
    }

    @Test
    void createProject_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        // Given
        ProjectRequestDTO invalidRequestDTO = new ProjectRequestDTO();
        // Intentionally leaving required fields empty to trigger validation errors

        // When & Then
        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequestDTO)))
                .andExpect(status().isBadRequest());

        verify(projectService, never()).createProject(any(Project.class));
    }

}
