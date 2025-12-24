package ma.abdellah_el_moutaouakil.backend.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Profile;

@TestConfiguration
@Profile("test")
public class TestConfig {
    // Configuration commune pour les tests
}

