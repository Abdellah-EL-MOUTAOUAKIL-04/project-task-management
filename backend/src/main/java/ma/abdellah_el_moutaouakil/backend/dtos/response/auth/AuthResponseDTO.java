package ma.abdellah_el_moutaouakil.backend.dtos.response.auth;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponseDTO {
    private String accessToken;
    private String tokenType = "Bearer";
    private String username;

    public AuthResponseDTO(String accessToken, String username) {
        this.accessToken = accessToken;
        this.username = username;
    }
}

