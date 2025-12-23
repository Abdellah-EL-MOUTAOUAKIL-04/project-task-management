package ma.abdellah_el_moutaouakil.backend.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDate;

@Entity  @Data @ToString(exclude = "project") @NoArgsConstructor @AllArgsConstructor @Builder
public class Task {
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    @NotBlank
    private String title;
    @NotBlank
    private String description;
    @NotBlank
    private LocalDate dueDate;
    @Builder.Default
    private boolean isCompleted = false;
    @ManyToOne(fetch = FetchType.LAZY)
    @JsonBackReference
    private Project project;
}
