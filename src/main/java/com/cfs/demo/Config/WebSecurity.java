package com.cfs.demo.Config;

import com.cfs.demo.filter.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration // Indicate that this class contains configuration settings
@EnableWebSecurity // Enable Spring Security's web security support
public class WebSecurity {

    @Autowired
    private CustomUserDetailService customUserDetailService; // Inject custom user details service
    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter; // Inject JWT authentication filter

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
        http
                .csrf(csrf -> csrf.disable()) // Disable CSRF protection
                .cors(Customizer.withDefaults()) // Enable CORS with default settings
                .sessionManagement(sm ->
                        sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                ) // Set session management to stateless
                .authorizeHttpRequests(auth -> auth
                        // Allow CORS preflight requests
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Public endpoints: auth register and login
                        .requestMatchers(HttpMethod.POST, "/api/auth/register").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()

                        // Public static / health endpoints
                        .requestMatchers("/api/public/**").permitAll()

                        // Admin-only endpoints (if any under /api/admin/**)
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        // Protect auth user APIs: only authenticated users with USER or ADMIN roles
                        .requestMatchers(HttpMethod.GET, "/api/auth/**").hasAnyRole("USER","ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/auth/**").hasAnyRole("USER","ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/auth/**").hasAnyRole("USER","ADMIN")

                        // Any other request requires authentication
                        .anyRequest().authenticated()
                );
        http.addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
        ); // Add JWT filter before username-password authentication filter


        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception{
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }
}
