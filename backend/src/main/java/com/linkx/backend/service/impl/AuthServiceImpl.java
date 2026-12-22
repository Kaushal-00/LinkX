package com.linkx.backend.service.impl;

import com.linkx.backend.dto.request.RegisterRequest;
import com.linkx.backend.dto.request.UpdateProfileRequest;
import com.linkx.backend.dto.request.ChangePasswordRequest;
import com.linkx.backend.dto.response.UserResponse;
import com.linkx.backend.entity.User;
import com.linkx.backend.exception.AccountAlreadyExistsException;
import com.linkx.backend.exception.InvalidPasswordException;
import com.linkx.backend.repository.IUserRepository;
import com.linkx.backend.service.IAuthService;

import org.hibernate.exception.ConstraintViolationException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class AuthServiceImpl implements IAuthService {

    private final IUserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final SessionRegistry sessionRegistry;


    // Constructor Injection

    @Autowired
    public AuthServiceImpl(
            IUserRepository userRepository,
            PasswordEncoder passwordEncoder,
            SessionRegistry sessionRegistry) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.sessionRegistry = sessionRegistry;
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


    // Get Currently Authenticated User

    @Override
    public UserResponse getCurrentUser() {

        User user = getAuthenticatedUser();

        return mapToResponse(user);
    }


    // Check Username Availability

    @Override
    public boolean isUsernameAvailable(String username) {

        User user = getAuthenticatedUser();

        String normalizedUsername =
                username.toLowerCase(Locale.ROOT);

        if (user.getUsername().equals(normalizedUsername)) {

            return true;
        }

        return !userRepository.existsByUsername(normalizedUsername);
    }


    // Update User Profile

    @Override
    public UserResponse updateProfile(UpdateProfileRequest request) {

        User user = getAuthenticatedUser();

        String name = request.name().trim();

        String username =
                request.username().toLowerCase(Locale.ROOT);


        // Check Whether Username Has Changed

        if (!user.getUsername().equals(username)) {

            if (userRepository.existsByUsername(username)) {

                throw new AccountAlreadyExistsException();
            }
        }


        // Update Profile Information

        user.setName(name);

        user.setUsername(username);


        // Save Updated User

        try {

            User updatedUser =
                    userRepository.saveAndFlush(user);

            return mapToResponse(updatedUser);

        } catch (DataIntegrityViolationException e) {

            if (isDuplicateAccount(e)) {

                throw new AccountAlreadyExistsException();
            }

            throw e;
        }
    }


    // Change Password

    @Override
    public void changePassword(ChangePasswordRequest request) {

        User user = getAuthenticatedUser();


        // Verify Current Password

        boolean validPassword = passwordEncoder.matches(
                request.currentPassword(),
                user.getPasswordHash()
        );

        if (!validPassword) {

            throw new InvalidPasswordException(
                    "Current password is incorrect"
            );
        }


        // Prevent Reusing Current Password

        if (request.currentPassword().equals(request.newPassword())) {

            throw new InvalidPasswordException(
                    "New password must be different from current password"
            );
        }


        // Hash New Password

        String newPasswordHash =
                passwordEncoder.encode(request.newPassword());


        // Update Password in Database

        user.setPasswordHash(newPasswordHash);

        userRepository.saveAndFlush(user);


        // Expire Existing Authenticated Sessions

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        List<SessionInformation> sessions =
                sessionRegistry.getAllSessions(
                        authentication.getPrincipal(),
                        false
                );

        for (SessionInformation session : sessions) {

            session.expireNow();
        }
    }


    // Retrieve Authenticated User Entity

    @Override
    public User getAuthenticatedUser() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication instanceof AnonymousAuthenticationToken) {

            throw new AuthenticationCredentialsNotFoundException(
                    "Authentication required"
            );
        }

        String email = authentication.getName();

        Optional<User> result =
                userRepository.findByEmail(email);

        if (result.isEmpty()) {

            throw new AuthenticationCredentialsNotFoundException(
                    "Authentication required"
            );
        }

        User user = result.get();

        if (!user.isActive()) {

            throw new AuthenticationCredentialsNotFoundException(
                    "Authentication required"
            );
        }

        return user;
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