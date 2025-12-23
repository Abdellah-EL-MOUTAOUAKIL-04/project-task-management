package ma.abdellah_el_moutaouakil.backend.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@ActiveProfiles("test")
class SecurityConfigTest {

    @Autowired(required = false)
    private PasswordEncoder passwordEncoder;

    @Autowired(required = false)
    private JwtEncoder jwtEncoder;

    @Autowired(required = false)
    private JwtDecoder jwtDecoder;

    @Test
    void testSecurityBeansAreConfigured() {
        assertNotNull(passwordEncoder, "PasswordEncoder should be configured");
        assertNotNull(jwtEncoder, "JwtEncoder should be configured");
        assertNotNull(jwtDecoder, "JwtDecoder should be configured");
    }
}

