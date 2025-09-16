package com.example.user_admin.controller;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.user_admin.dto.ApiResponse;
import com.example.user_admin.dto.UpdateUserDto;
import com.example.user_admin.dto.UserDto;
import com.example.user_admin.dto.UserResponse;
import com.example.user_admin.model.User;
import com.example.user_admin.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Validated
public class AdminController {

    private final UserService userService;

    @PostMapping("/users")
    public ResponseEntity<ApiResponse> createUser(@Valid @RequestBody UserDto userDto) {
        try {
            User user = userService.createUser(userDto);
            UserResponse userResponse = new UserResponse(
                user.getId(), 
                user.getName(), 
                user.getPhone(), 
                user.getEmail(), 
                user.getRole(), 
                user.getDob(), 
                user.getProfilePic()
            );
            return ResponseEntity.ok(new ApiResponse("User created successfully", userResponse));
        } catch (Exception e) {
            return ResponseEntity.status(400).body(new ApiResponse("Error creating user: " + e.getMessage(), null));
        }
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse> getAllUsers() {
        try {
            List<User> users = userService.getAllUsers();
            List<UserResponse> userResponses = users.stream()
                .map(user -> new UserResponse(
                    user.getId(), 
                    user.getName(), 
                    user.getPhone(), 
                    user.getEmail(), 
                    user.getRole(), 
                    user.getDob(), 
                    user.getProfilePic()
                ))
                .collect(Collectors.toList());
            return ResponseEntity.ok(new ApiResponse("Users retrieved successfully", userResponses));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new ApiResponse("Error retrieving users: " + e.getMessage(), null));
        }
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<ApiResponse> getUserById(@PathVariable String id) {
        try {
            Optional<User> userOpt = userService.getUserById(id);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                UserResponse userResponse = new UserResponse(
                    user.getId(), 
                    user.getName(), 
                    user.getPhone(), 
                    user.getEmail(), 
                    user.getRole(), 
                    user.getDob(), 
                    user.getProfilePic()
                );
                return ResponseEntity.ok(new ApiResponse("User retrieved successfully", userResponse));
            } else {
                return ResponseEntity.status(404).body(new ApiResponse("User not found", null));
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new ApiResponse("Error retrieving user: " + e.getMessage(), null));
        }
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<ApiResponse> updateUser(@PathVariable String id,
                                                  @Valid @RequestBody UpdateUserDto updateUserDto) {
        try {
            User updatedUser = userService.updateUser(id, updateUserDto);
            UserResponse userResponse = new UserResponse(
                updatedUser.getId(), 
                updatedUser.getName(), 
                updatedUser.getPhone(), 
                updatedUser.getEmail(), 
                updatedUser.getRole(), 
                updatedUser.getDob(), 
                updatedUser.getProfilePic()
            );
            return ResponseEntity.ok(new ApiResponse("User updated successfully", userResponse));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(new ApiResponse("User not found", null));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new ApiResponse("Error updating user: " + e.getMessage(), null));
        }
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse> deleteUser(@PathVariable String id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok(new ApiResponse("User deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new ApiResponse("Error deleting user: " + e.getMessage(), null));
        }
    }
}











