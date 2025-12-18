package ma.abdellah_el_moutaouakil.backend.dtos.response.error;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data @AllArgsConstructor
public class ValidationErrorResponseDTO {
    private int status;
    private String message;
    private Map<String, String> errors;
    private LocalDateTime timestamp;
}