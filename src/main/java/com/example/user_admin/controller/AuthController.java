package com.example.user_admin.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.user_admin.dto.ApiResponse;
import com.example.user_admin.dto.LoginRequest;
import com.example.user_admin.dto.LoginResponse;
import com.example.user_admin.dto.UserDto;
import com.example.user_admin.dto.UserResponse;
import com.example.user_admin.model.User;
import com.example.user_admin.security.JwtUtil;
import com.example.user_admin.service.CustomUserDetailsService;
import com.example.user_admin.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Validated
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@Valid @RequestBody UserDto userDto) {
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
            return ResponseEntity.ok(new ApiResponse("User registered successfully", userResponse));
        } catch (Exception e) {
            return ResponseEntity.status(400).body(new ApiResponse("Registration failed: " + e.getMessage(), null));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            User user = userService.login(loginRequest.getEmail(), loginRequest.getPassword(), loginRequest.getRole());
            String token = jwtUtil.generateToken(user.getEmail(), user.getRole());
            LoginResponse loginResponse = new LoginResponse(token, user.getId());
            return ResponseEntity.ok(new ApiResponse("Login successful", loginResponse));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(new ApiResponse("Invalid credentials", null));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse> getMe() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
                UserDetails userDetails = (UserDetails) authentication.getPrincipal();
                User user = userDetailsService.getUserByEmail(userDetails.getUsername());
                
                UserResponse userResponse = new UserResponse(
                    user.getId(), 
                    user.getName(), 
                    user.getPhone(), 
                    user.getEmail(), 
                    user.getRole(), 
                    user.getDob(), 
                    user.getProfilePic()
                );
                return ResponseEntity.ok(new ApiResponse("User profile retrieved successfully", userResponse));
            }
            return ResponseEntity.status(401).body(new ApiResponse("User not authenticated", null));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(new ApiResponse("Authentication failed", null));
        }
    }
}











































