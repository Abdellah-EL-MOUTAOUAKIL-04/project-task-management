package ma.abdellah_el_moutaouakil.backend.dtos.response.project;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.abdellah_el_moutaouakil.backend.dtos.response.task.TaskResponseDTO;

import java.util.List;

@Data @AllArgsConstructor @NoArgsConstructor
public class ProjectDetailsResponseDTO {
    private Long id;
    private String title;
    private String description;
    private String ownerUsername;
    private List<TaskResponseDTO> tasks;
}
