package com.example.user_admin.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    
    @NotNull(message = "Name is required")
    @NotBlank(message = "Name cannot be empty")
    @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z\\s]+$", message = "Name can only contain letters and spaces")
    private String name;

    @NotNull(message = "Phone number is required")
    @NotBlank(message = "Phone number cannot be empty")
    @Pattern(regexp = "^[+]?[1-9]\\d{1,14}$", message = "Phone number must be valid (10-15 digits, optional + prefix)")
    private String phone;

    @NotNull(message = "Email is required")
    @NotBlank(message = "Email cannot be empty")
    @Email(message = "Email must be valid")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;

    @NotNull(message = "Date of birth is required")
    @NotBlank(message = "Date of birth cannot be empty")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Date of birth must be in YYYY-MM-DD format")
    private String dob;

    @NotNull(message = "Role is required")
    @NotBlank(message = "Role cannot be empty")
    @Pattern(regexp = "^(USER|ADMIN)$", message = "Role must be either USER or ADMIN")
    private String role;

    @NotNull(message = "Password is required")
    @NotBlank(message = "Password cannot be empty")
    @Size(min = 8, max = 128, message = "Password must be between 8 and 128 characters")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$", 
             message = "Password must contain at least 1 lowercase, 1 uppercase, 1 digit, and 1 special character")
    private String password;

    @NotNull(message = "Profile picture is required")
    @NotBlank(message = "Profile picture cannot be empty")
    @Size(min = 5, max = 255, message = "Profile picture URL must be between 5 and 255 characters")
    @Pattern(regexp = "^.+\\.(jpg|jpeg|png|gif|bmp|webp)$", message = "Profile picture must be a valid image file (jpg, jpeg, png, gif, bmp, webp)")
    private String profilePic;
}











