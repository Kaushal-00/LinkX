package com.linkx.backend.security;

import com.linkx.backend.entity.User;
import com.linkx.backend.repository.IUserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final IUserRepository userRepository;


    // Constructor Injection

    @Autowired
    public CustomUserDetailsService(
            IUserRepository userRepository) {

        this.userRepository = userRepository;
    }


    // Load User for Authentication

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        // Normalize Email

        String normalizedEmail =
                email.toLowerCase(Locale.ROOT);


        // Find User in Database

        Optional<User> result =
                userRepository.findByEmail(normalizedEmail);


        // Check Whether User Exists

        if (result.isEmpty()) {

            throw new UsernameNotFoundException(
                    "User not found"
            );
        }

        User user = result.get();


        // Convert User Entity into Spring Security UserDetails

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .roles("USER")
                .disabled(!user.isActive())
                .build();
    }
}