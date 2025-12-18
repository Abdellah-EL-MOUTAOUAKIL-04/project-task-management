package ma.abdellah_el_moutaouakil.backend.controllers;

import ma.abdellah_el_moutaouakil.backend.dtos.request.project.ProjectRequestDTO;
import ma.abdellah_el_moutaouakil.backend.dtos.response.project.ProjectDetailsResponseDTO;
import ma.abdellah_el_moutaouakil.backend.dtos.response.project.ProjectProgressResponseDTO;
import ma.abdellah_el_moutaouakil.backend.dtos.response.project.ProjectResponseDTO;
import ma.abdellah_el_moutaouakil.backend.entities.Project;
import ma.abdellah_el_moutaouakil.backend.mappers.ProjectMapper;
import ma.abdellah_el_moutaouakil.backend.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping(path = "/api/projects")
public class ProjectController {
    @Autowired
    private ProjectService projectService;
    @Autowired
    private ProjectMapper projectMapper;

    @GetMapping
    public ResponseEntity<List<ProjectResponseDTO>> getAllProjects() {
        List<Project> projects = projectService.getAllProjects();
        List<ProjectResponseDTO> projectDTOs = projectMapper.toResponseDTOList(projects);
        return ResponseEntity.ok(projectDTOs);
    }

    @PostMapping
    public ResponseEntity<ProjectResponseDTO> createProject(@Valid @RequestBody ProjectRequestDTO requestDTO) {
        Project project = projectMapper.toEntity(requestDTO);
        Project createdProject = projectService.createProject(project);
        ProjectResponseDTO responseDTO = projectMapper.toResponseDTO(createdProject);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectDetailsResponseDTO> getProjectDetails(@PathVariable Long projectId) {
        Project project = projectService.getProjectDetails(projectId);
        ProjectDetailsResponseDTO responseDTO = projectMapper.toDetailsResponseDTO(project);
        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping("/{projectId}/progress")
    public ResponseEntity<ProjectProgressResponseDTO> getProjectProgress(@PathVariable Long projectId) {
        ProjectProgressResponseDTO progressDTO = projectService.projectProgress(projectId);
        return ResponseEntity.ok(progressDTO);
    }
}
