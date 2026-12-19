
package com.codewalnut.auth_service.config;

import com.codewalnut.auth_service.model.Role;
import com.codewalnut.auth_service.model.User;
import com.codewalnut.auth_service.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initializeUsers(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {
            createUser(
                userRepository,
                passwordEncoder,
                "viewer",
                "ViewerDemo123!",
                Role.VIEWER
            );

            createUser(
                userRepository,
                passwordEncoder,
                "admin",
                "AdminDemo123!",
                Role.ADMIN
            );
        };
    }

    private void createUser(
            UserRepository repository,
            PasswordEncoder encoder,
            String username,
            String password,
            Role role) {

        if (repository.existsById(username)) {
            return;
        }

        User user = new User(
            username,
            encoder.encode(password),
            role
        );

        repository.save(user);
    }
}
