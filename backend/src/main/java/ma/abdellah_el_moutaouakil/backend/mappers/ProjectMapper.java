package ma.abdellah_el_moutaouakil.backend.mappers;

import ma.abdellah_el_moutaouakil.backend.dtos.request.project.ProjectRequestDTO;
import ma.abdellah_el_moutaouakil.backend.dtos.response.project.ProjectDetailsResponseDTO;
import ma.abdellah_el_moutaouakil.backend.dtos.response.project.ProjectResponseDTO;
import ma.abdellah_el_moutaouakil.backend.dtos.response.task.TaskResponseDTO;
import ma.abdellah_el_moutaouakil.backend.entities.Project;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ProjectMapper {

    @Autowired
    private ModelMapper modelMapper;

    public ProjectResponseDTO toResponseDTO(Project project) {
        return modelMapper.map(project, ProjectResponseDTO.class);
    }

    public ProjectDetailsResponseDTO toDetailsResponseDTO(Project project) {
        ProjectDetailsResponseDTO dto = modelMapper.map(project, ProjectDetailsResponseDTO.class);

        if (project.getOwner() != null) {
            dto.setOwnerUsername(project.getOwner().getUsername());
        }

        List<TaskResponseDTO> taskDTOs = project.getTasks().stream()
                .map(task -> modelMapper.map(task, TaskResponseDTO.class))
                .collect(Collectors.toList());
        dto.setTasks(taskDTOs);

        return dto;
    }

    public Project toEntity(ProjectRequestDTO requestDTO) {
        return modelMapper.map(requestDTO, Project.class);
    }

    public List<ProjectResponseDTO> toResponseDTOList(List<Project> projects) {
        return projects.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
}
