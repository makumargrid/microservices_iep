package com.library.users.service;

import com.library.common.dto.CreateUserRequest;
import com.library.common.dto.UserDto;
import com.library.users.entity.UserEntity;
import com.library.users.entity.UserRole;
import com.library.users.exception.UserNotFoundException;
import com.library.users.exception.UserValidationException;
import com.library.users.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserDto createUser(CreateUserRequest request) {
        validate(request);
        if (userRepository.findByUsername(request.username()).isPresent()) {
            throw new UserValidationException("Username already exists");
        }
        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new UserValidationException("Email already exists");
        }

        UserEntity entity = UserEntity.from(request, passwordEncoder.encode(request.password()));
        return toDto(userRepository.save(entity));
    }

    public UserDto updateUser(Long id, CreateUserRequest request) {
        validate(request);
        UserEntity entity = getEntity(id);
        entity.setUsername(request.username().trim());
        entity.setFullName(request.fullName().trim());
        entity.setEmail(request.email().trim());
        entity.setPasswordHash(passwordEncoder.encode(request.password()));
        entity.setRole(UserRole.fromValue(request.role()));
        return toDto(userRepository.save(entity));
    }

    public void deleteUser(Long id) {
        userRepository.delete(getEntity(id));
    }

    public UserDto getUser(Long id) {
        return toDto(getEntity(id));
    }

    public UserDto getUserByUsername(String username) {
        return toDto(userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException(username)));
    }

    public Page<UserDto> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::toDto);
    }

    public Page<UserDto> searchUsers(String query, Pageable pageable) {
        if (query == null || query.isBlank()) {
            return getAllUsers(pageable);
        }
        return userRepository
                .findByUsernameContainingIgnoreCaseOrFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(query, query, query, pageable)
                .map(this::toDto);
    }

    private UserEntity getEntity(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    }

    private void validate(CreateUserRequest request) {
        if (request == null) {
            throw new UserValidationException("User request cannot be null");
        }
        if (request.username() == null || request.username().isBlank()) {
            throw new UserValidationException("Username is required");
        }
        if (request.fullName() == null || request.fullName().isBlank()) {
            throw new UserValidationException("Full name is required");
        }
        if (request.email() == null || !request.email().contains("@")) {
            throw new UserValidationException("Valid email is required");
        }
        if (request.password() == null || request.password().isBlank()) {
            throw new UserValidationException("Password is required");
        }
    }

    private UserDto toDto(UserEntity entity) {
        return new UserDto(
                entity.getId(),
                entity.getUsername(),
                entity.getFullName(),
                entity.getEmail(),
                entity.getRole().name()
        );
    }
}
