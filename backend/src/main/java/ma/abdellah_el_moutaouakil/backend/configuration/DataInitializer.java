package ma.abdellah_el_moutaouakil.backend.configuration;

import ma.abdellah_el_moutaouakil.backend.entities.User;
import ma.abdellah_el_moutaouakil.backend.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Set;

@Configuration
public class DataInitializer {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            if (!userRepository.existsByUsername("admin")) {
                Set<String> adminRoles = new HashSet<>();
                adminRoles.add("ROLE_ADMIN");
                adminRoles.add("ROLE_USER");

                User admin = User.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("admin123"))
                        .roles(adminRoles)
                        .build();

                userRepository.save(admin);
                System.out.println("Admin user created: username=admin, password=admin123");
            }

            if (!userRepository.existsByUsername("user")) {
                Set<String> userRoles = new HashSet<>();
                userRoles.add("ROLE_USER");

                User user = User.builder()
                        .username("user")
                        .password(passwordEncoder.encode("user123"))
                        .roles(userRoles)
                        .build();

                userRepository.save(user);
                System.out.println("Regular user created: username=user, password=user123");
            }
        };
    }
}

