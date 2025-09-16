package com.example.user_admin.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.user_admin.dto.ApiResponse;
import com.example.user_admin.dto.UpdateUserDto;
import com.example.user_admin.dto.UserResponse;
import com.example.user_admin.model.User;
import com.example.user_admin.service.CustomUserDetailsService;
import com.example.user_admin.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Validated
public class UserController {

    private final UserService userService;
    private final CustomUserDetailsService userDetailsService;

    @PutMapping("/me")
    public ResponseEntity<ApiResponse> updateMyProfile(@Valid @RequestBody UpdateUserDto updateUserDto) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
                UserDetails userDetails = (UserDetails) authentication.getPrincipal();
                User currentUser = userDetailsService.getUserByEmail(userDetails.getUsername());
                
                User updatedUser = userService.updateUser(currentUser.getId(), updateUserDto);
                
                UserResponse userResponse = new UserResponse(
                    updatedUser.getId(), 
                    updatedUser.getName(), 
                    updatedUser.getPhone(), 
                    updatedUser.getEmail(), 
                    updatedUser.getRole(), 
                    updatedUser.getDob(), 
                    updatedUser.getProfilePic()
                );
                return ResponseEntity.ok(new ApiResponse("Profile updated successfully", userResponse));
            }
            return ResponseEntity.status(401).body(new ApiResponse("User not authenticated", null));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new ApiResponse("Error updating profile: " + e.getMessage(), null));
        }
    }

    @DeleteMapping("/me")
    public ResponseEntity<ApiResponse> deleteMyProfile() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
                UserDetails userDetails = (UserDetails) authentication.getPrincipal();
                User currentUser = userDetailsService.getUserByEmail(userDetails.getUsername());
                
                userService.deleteUser(currentUser.getId());
                
                return ResponseEntity.ok(new ApiResponse("Profile deleted successfully", null));
            }
            return ResponseEntity.status(401).body(new ApiResponse("User not authenticated", null));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new ApiResponse("Error deleting profile: " + e.getMessage(), null));
        }
    }
}
