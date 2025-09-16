package com.example.user_admin.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.user_admin.dto.ApiResponse;
import com.example.user_admin.model.User;
import com.example.user_admin.service.CustomUserDetailsService;
import com.example.user_admin.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/profile-picture")
@RequiredArgsConstructor
public class ProfilePictureController {

    private final UserService userService;
    private final CustomUserDetailsService userDetailsService;

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse> uploadMyProfilePicture(@RequestParam("file") MultipartFile file) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
                UserDetails userDetails = (UserDetails) authentication.getPrincipal();
                User currentUser = userDetailsService.getUserByEmail(userDetails.getUsername());
                
                userService.uploadProfilePicture(currentUser.getId(), file);
                return ResponseEntity.ok(new ApiResponse("Profile picture uploaded successfully", null));
            }
            return ResponseEntity.status(401).body(new ApiResponse("User not authenticated", null));
        } catch (Exception e) {
            return ResponseEntity.status(400).body(new ApiResponse("Failed to upload profile picture: " + e.getMessage(), null));
        }
    }

    @PostMapping("/upload/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> uploadUserProfilePicture(@PathVariable String userId, 
                                                                @RequestParam("file") MultipartFile file) {
        try {
            userService.uploadProfilePicture(userId, file);
            return ResponseEntity.ok(new ApiResponse("Profile picture uploaded successfully", null));
        } catch (Exception e) {
            return ResponseEntity.status(400).body(new ApiResponse("Failed to upload profile picture: " + e.getMessage(), null));
        }
    }

    @GetMapping("/view")
    public ResponseEntity<byte[]> viewMyProfilePicture() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
                UserDetails userDetails = (UserDetails) authentication.getPrincipal();
                User currentUser = userDetailsService.getUserByEmail(userDetails.getUsername());
                
                byte[] imageData = userService.getProfilePictureData(currentUser.getId());
                String contentType = userService.getProfilePictureContentType(currentUser.getId());
                
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.parseMediaType(contentType));
                headers.setContentLength(imageData.length);
                
                return ResponseEntity.ok()
                        .headers(headers)
                        .body(imageData);
            }
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @GetMapping("/view/{userId}")
    public ResponseEntity<byte[]> viewUserProfilePicture(@PathVariable String userId) {
        try {
            byte[] imageData = userService.getProfilePictureData(userId);
            String contentType = userService.getProfilePictureContentType(userId);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(contentType));
            headers.setContentLength(imageData.length);
            headers.setCacheControl("max-age=3600");
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(imageData);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}
