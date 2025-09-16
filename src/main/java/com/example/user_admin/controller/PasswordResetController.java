package com.example.user_admin.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.user_admin.dto.ApiResponse;
import com.example.user_admin.dto.ForgotPasswordRequest;
import com.example.user_admin.dto.ResetPasswordRequest;
import com.example.user_admin.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class PasswordResetController {

    private final UserService userService;

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        try {
            String token = userService.forgotPassword(request.getEmail());
            return ResponseEntity.ok(new ApiResponse("Password reset link sent to email", token));
        } catch (Exception e) {
            return ResponseEntity.status(400).body(new ApiResponse("Error processing forgot password: " + e.getMessage(), null));
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse> resetPassword(@RequestBody ResetPasswordRequest request) {
        try {
            userService.resetPassword(request.getToken(), request.getNewPassword());
            return ResponseEntity.ok(new ApiResponse("Password reset successful", null));
        } catch (Exception e) {
            return ResponseEntity.status(400).body(new ApiResponse("Error resetting password: " + e.getMessage(), null));
        }
    }
}







