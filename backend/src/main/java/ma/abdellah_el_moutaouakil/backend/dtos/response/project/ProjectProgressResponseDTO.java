package ma.abdellah_el_moutaouakil.backend.dtos.response.project;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor
public class ProjectProgressResponseDTO {
    private Long totalTasks;
    private Long completedTasks;
    private Double progressPercentage;
}
