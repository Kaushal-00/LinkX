package com.linkx.backend.service.impl;

import com.linkx.backend.dto.request.RegisterRequest;
import com.linkx.backend.dto.response.UserResponse;
import com.linkx.backend.entity.User;
import com.linkx.backend.exception.AccountAlreadyExistsException;
import com.linkx.backend.repository.IUserRepository;
import com.linkx.backend.service.IAuthService;

import org.hibernate.exception.ConstraintViolationException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AuthServiceImpl implements IAuthService {

    private final IUserRepository userRepository;

    private final PasswordEncoder passwordEncoder;


    // Constructor Injection

    @Autowired
    public AuthServiceImpl(
            IUserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }


    // Register New User

    @Override
    public UserResponse register(RegisterRequest request) {

        // Normalize Input

        String name = request.name().trim();

        String username =
                request.username().toLowerCase(Locale.ROOT);

        String email =
                request.email().toLowerCase(Locale.ROOT);


        // Check Username Uniqueness

        if (userRepository.existsByUsername(username)) {

            throw new AccountAlreadyExistsException();
        }


        // Check Email Uniqueness

        if (userRepository.existsByEmail(email)) {

            throw new AccountAlreadyExistsException();
        }


        // Hash Password

        String passwordHash =
                passwordEncoder.encode(request.password());


        // Create User Entity

        User user = new User(
                name,
                username,
                email,
                passwordHash
        );


        // Save User

        try {

            User savedUser =
                    userRepository.saveAndFlush(user);

            return mapToResponse(savedUser);

        } catch (DataIntegrityViolationException e) {

            if (isDuplicateAccount(e)) {

                throw new AccountAlreadyExistsException();
            }

            throw e;
        }
    }


    // Convert Entity to Response DTO

    private UserResponse mapToResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getUsername(),
                user.getEmail(),
                user.isActive(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }


    // Check Username or Email Constraint Violation

    private boolean isDuplicateAccount(
            DataIntegrityViolationException exception) {

        Throwable cause = exception;

        while (cause != null) {

            if (cause instanceof ConstraintViolationException violation) {

                String constraint = violation.getConstraintName();

                if (constraint == null) {
                    return false;
                }

                constraint =
                        constraint.toLowerCase(Locale.ROOT);

                return constraint.equals("uk_users_username")
                        || constraint.endsWith(".uk_users_username")
                        || constraint.equals("uk_users_email")
                        || constraint.endsWith(".uk_users_email");
            }

            cause = cause.getCause();
        }

        return false;
    }
}