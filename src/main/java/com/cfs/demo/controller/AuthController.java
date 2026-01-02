package com.cfs.demo.controller;

import com.cfs.demo.dto.JwtResponseDto;
import com.cfs.demo.dto.LoginRequestDto;
import com.cfs.demo.dto.UserDto;
import com.cfs.demo.service.AuthService;
import com.cfs.demo.utils.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    // Inject AuthenticationManager and JwtUtil
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private AuthService authService;

    // Register a new user
    @PostMapping("/register")
    public ResponseEntity<UserDto> addUser(@Valid @RequestBody UserDto userDto) {
        // Implementation for adding a user
        return new ResponseEntity<>(authService.createUser(userDto), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDto loginRequest) {

        // Authenticate the user
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );

        // Generate JWT token
        String token = jwtUtil.generateToken(authentication);
        // Return the token in the response
        return ResponseEntity.ok(new JwtResponseDto(token, "Bearer"));
    }

    // Get user by ID
    @GetMapping("/{userId}")
    public ResponseEntity<UserDto> getUserById(@PathVariable Long userId) throws AccessDeniedException {
        // Implementation for getting a user by ID
        return ResponseEntity.ok(authService.getUserById(userId));
    }

    // Update user
    @PutMapping("/{userId}")
    public ResponseEntity<UserDto> updateUser(@PathVariable Long userId, @Valid @RequestBody UserDto userDto) {
        // Implementation for updating a user
        return ResponseEntity.ok(authService.updateUser(userId, userDto));
    }

    // Delete user
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long userId) {
        // Implementation for deleting a user
        authService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }
}


