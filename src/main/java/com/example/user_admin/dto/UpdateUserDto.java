package com.example.user_admin.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserDto {
    
    @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z\\s]+$", message = "Name can only contain letters and spaces")
    private String name;

    @Pattern(regexp = "^[+]?[1-9]\\d{1,14}$", message = "Phone number must be valid (10-15 digits, optional + prefix)")
    private String phone;

    @Email(message = "Email must be valid")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;

    private LocalDate dob; 

    @Pattern(regexp = "^(USER|ADMIN)$", message = "Role must be either USER or ADMIN")
    private String role;

    @Size(min = 8, max = 128, message = "Password must be between 8 and 128 characters")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$", 
             message = "Password must contain at least 1 lowercase, 1 uppercase, 1 digit, and 1 special character")
    private String password;

    @Size(min = 5, max = 255, message = "Profile picture URL must be between 5 and 255 characters")
    @Pattern(regexp = "^.+\\.(jpg|jpeg|png|gif|bmp|webp)$", message = "Profile picture must be a valid image file (jpg, jpeg, png, gif, bmp, webp)")
    private String profilePic;
}









