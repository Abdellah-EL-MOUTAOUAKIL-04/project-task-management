package ma.abdellah_el_moutaouakil.backend.service;

import ma.abdellah_el_moutaouakil.backend.dtos.response.project.ProjectProgressResponseDTO;
import ma.abdellah_el_moutaouakil.backend.entities.Project;

import java.util.List;

public interface ProjectService {
    Project createProject(Project project);
    List<Project> getAllProjects();
    Project getProjectDetails(Long projectId);
    ProjectProgressResponseDTO projectProgress(Long projectId);
}
