package com.cfs.demo.controller;

import com.cfs.demo.dto.UserDto;
import com.cfs.demo.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AuthService authService;

    // Get all users
    @GetMapping("/all-users")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        // Implementation for fetching all users
        return ResponseEntity.ok(authService.getAllUsers());
    }

    // Get any user by ID
    @GetMapping("/{userId}")
    public ResponseEntity<UserDto> getUserById(@PathVariable Long userId) throws AccessDeniedException {
        return ResponseEntity.ok(authService.getUserById(userId));
    }

    // Delete any user
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long userId) {
        authService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }

    // Activate / Deactivate any user
    @PutMapping("/{userId}")
    public ResponseEntity<UserDto> updateUserStatus(@PathVariable Long userId, @RequestParam boolean active) {
        return ResponseEntity.ok(authService.updateUserStatus(userId, active));
    }
}
