package com.library.users.config;

import com.library.common.dto.CreateUserRequest;
import com.library.users.entity.UserEntity;
import com.library.users.entity.UserRole;
import com.library.users.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class UsersDataSeeder {

    @Bean
    CommandLineRunner seedUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() > 0) {
                return;
            }

            userRepository.save(UserEntity.from(new CreateUserRequest(
                    "admin",
                    "Library Admin",
                    "admin@library.local",
                    "admin123",
                    UserRole.ROLE_ADMIN.name()
            ), passwordEncoder.encode("admin123")));
            userRepository.save(UserEntity.from(new CreateUserRequest(
                    "alice",
                    "Alice Johnson",
                    "alice@library.local",
                    "password123",
                    UserRole.ROLE_USER.name()
            ), passwordEncoder.encode("password123")));
        };
    }
}
