package com.linkx.backend.config;

import com.linkx.backend.security.SecurityExceptionHandler;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.session.HttpSessionEventPublisher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final SecurityExceptionHandler securityExceptionHandler;


    // Constructor Injection

    @Autowired
    public SecurityConfig(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder,
            SecurityExceptionHandler securityExceptionHandler) {

        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
        this.securityExceptionHandler = securityExceptionHandler;
    }


    // Authentication Provider

    @Bean
    public AuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }


    // Maintain Authenticated Session Information

    @Bean
    public SessionRegistry sessionRegistry() {

        return new SessionRegistryImpl();
    }


    // Publish Session Lifecycle Events

    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {

        return new HttpSessionEventPublisher();
    }


    // Security Filter Chain

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http

                // Enable CORS

                .cors(Customizer.withDefaults())


                // Enable CSRF Protection

                .csrf(Customizer.withDefaults())


                // Session Management

                .sessionManagement(session -> session

                        .sessionCreationPolicy(
                                SessionCreationPolicy.IF_REQUIRED
                        )

                        .maximumSessions(-1)

                        .sessionRegistry(sessionRegistry())

                        .expiredSessionStrategy(
                                securityExceptionHandler::handleExpiredSession
                        )
                )


                // Disable Request Caching

                .requestCache(cache -> cache.disable())


                // Configure Authentication Provider

                .authenticationProvider(authenticationProvider())


                // Public and Protected Endpoints

                .authorizeHttpRequests(auth -> auth

                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/auth/register",
                                "/api/v1/auth/login"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/auth/csrf",
                                "/r/**"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.HEAD,
                                "/r/**"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,

                                "/",
                                "/index.html",

                                "/login",
                                "/register",
                                "/dashboard",
                                "/profile",
                                "/links/{id}/analytics",

                                "/assets/**",
                                "/favicon.ico",
                                "/favicon.svg",

                                "/api/v1/health"

                        ).permitAll()

                        .anyRequest().authenticated()
                )


                // Login Configuration

                .formLogin(form -> form

                        .loginPage("/api/v1/auth/login")

                        .loginProcessingUrl("/api/v1/auth/login")

                        .usernameParameter("email")

                        .passwordParameter("password")

                        .successHandler(
                                (request, response, authentication) -> {

                                    response.setStatus(
                                            HttpServletResponse.SC_NO_CONTENT
                                    );
                                }
                        )

                        .failureHandler(securityExceptionHandler)
                )


                // Logout Configuration

                .logout(logout -> logout

                        .logoutUrl("/api/v1/auth/logout")

                        .invalidateHttpSession(true)

                        .clearAuthentication(true)

                        .deleteCookies("JSESSIONID")

                        .logoutSuccessHandler(
                                (request, response, authentication) -> {

                                    response.setStatus(
                                            HttpServletResponse.SC_NO_CONTENT
                                    );
                                }
                        )
                )


                // Security Exception Handling

                .exceptionHandling(exception -> exception

                        .authenticationEntryPoint(
                                securityExceptionHandler
                        )

                        .accessDeniedHandler(
                                securityExceptionHandler
                        )
                );

        return http.build();
    }
}