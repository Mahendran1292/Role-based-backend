package com.example.user_admin.service;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.user_admin.dto.UpdateUserDto;
import com.example.user_admin.dto.UserDto;
import com.example.user_admin.model.User;
import com.example.user_admin.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    private final List<String> allowedContentTypes = Arrays.asList(
        "image/jpeg", "image/jpg", "image/png", "image/gif", "image/bmp", "image/webp"
    );
    
    private final long maxFileSize = 5 * 1024 * 1024;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User register(User user) {
        
        validateUniqueFields(user.getEmail(), user.getPhone(), user.getProfilePic(), null);
        
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    @Override
    public User login(String email, String password, String role) {
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            if (passwordEncoder.matches(password, user.getPassword()) && user.getRole().equalsIgnoreCase(role)) {
                return user;
            }
        }
        throw new RuntimeException("Invalid credentials or role");
    }

    @Override
    public User createUser(UserDto userDto) {

        validateUniqueFields(userDto.getEmail(), userDto.getPhone(), userDto.getProfilePic(), null);
        
        User user = new User();
        user.setName(userDto.getName());
        user.setEmail(userDto.getEmail());
        user.setPhone(userDto.getPhone());
        user.setDob(userDto.getDob());
        user.setRole(userDto.getRole().toUpperCase());
        user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        user.setProfilePic(userDto.getProfilePic());
        return userRepository.save(user);
    }

    @Override
    public Optional<User> getUserById(String id) {
        return userRepository.findById(id);
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public User updateUser(String id, UpdateUserDto updateUserDto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (updateUserDto.getEmail() != null) {
            if (userRepository.existsByEmailAndIdNot(updateUserDto.getEmail(), id)) {
                throw new RuntimeException("Email already exists");
            }
            user.setEmail(updateUserDto.getEmail());
        }
        
        if (updateUserDto.getPhone() != null) {
            if (userRepository.existsByPhoneAndIdNot(updateUserDto.getPhone(), id)) {
                throw new RuntimeException("Phone number already exists");
            }
            user.setPhone(updateUserDto.getPhone());
        }
        
        if (updateUserDto.getProfilePic() != null) {
            if (userRepository.existsByProfilePicAndIdNot(updateUserDto.getProfilePic(), id)) {
                throw new RuntimeException("Profile picture already exists");
            }
            user.setProfilePic(updateUserDto.getProfilePic());
        }

        if (updateUserDto.getName() != null) {
            user.setName(updateUserDto.getName());
        }
        if (updateUserDto.getDob() != null) {
            user.setDob(updateUserDto.getDob().toString());
        }
        if (updateUserDto.getRole() != null) {
            user.setRole(updateUserDto.getRole().toUpperCase());
        }
        if (updateUserDto.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(updateUserDto.getPassword()));
        }

        return userRepository.save(user);
    }

    @Override
    public void deleteUser(String id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User not found");
        }
        userRepository.deleteById(id);
    }

    @Override
    public String forgotPassword(String email) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            throw new RuntimeException("User not found with email: " + email);
        }
        return "reset-token-" + System.currentTimeMillis();
    }

    @Override
    public void resetPassword(String token, String newPassword) {
        if (token == null || token.isEmpty()) {
            throw new RuntimeException("Invalid reset token");
        }
    }

    @Override
    public User uploadProfilePicture(String userId, MultipartFile file) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (file.isEmpty()) {
            throw new RuntimeException("File is empty");
        }

        if (file.getSize() > maxFileSize) {
            throw new RuntimeException("File size exceeds maximum limit of 5MB");
        }

        String contentType = file.getContentType();
        if (contentType == null || !allowedContentTypes.contains(contentType.toLowerCase())) {
            throw new RuntimeException("Invalid file type. Only JPEG, PNG, GIF, BMP, and WebP are allowed");
        }

        try {
            user.setProfilePicData(file.getBytes());
            user.setProfilePicContentType(contentType);
            user.setProfilePicOriginalName(file.getOriginalFilename());
    
            String fileExtension = getFileExtension(file.getOriginalFilename());
            user.setProfilePic("profile_" + userId + "_" + System.currentTimeMillis() + fileExtension);

            return userRepository.save(user);
        } catch (IOException e) {
            throw new RuntimeException("Failed to process image file: " + e.getMessage());
        }
    }

    @Override
    public byte[] getProfilePictureData(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (user.getProfilePicData() == null) {
            throw new RuntimeException("No profile picture found for user");
        }
        
        return user.getProfilePicData();
    }

    @Override
    public String getProfilePictureContentType(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return user.getProfilePicContentType() != null ? 
               user.getProfilePicContentType() : "image/jpeg";
    }

    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.lastIndexOf(".") == -1) {
            return ".jpg"; 
        }
        return fileName.substring(fileName.lastIndexOf("."));
    }

    private void validateUniqueFields(String email, String phone, String profilePic, String excludeId) {
        if (email != null) {
            if (excludeId != null) {
                if (userRepository.existsByEmailAndIdNot(email, excludeId)) {
                    throw new RuntimeException("Email already exists");
                }
            } else {
                if (userRepository.existsByEmail(email)) {
                    throw new RuntimeException("Email already exists");
                }
            }
        }
        
        if (phone != null) {
            if (excludeId != null) {
                if (userRepository.existsByPhoneAndIdNot(phone, excludeId)) {
                    throw new RuntimeException("Phone number already exists");
                }
            } else {
                if (userRepository.existsByPhone(phone)) {
                    throw new RuntimeException("Phone number already exists");
                }
            }
        }
        
        if (profilePic != null) {
            if (excludeId != null) {
                if (userRepository.existsByProfilePicAndIdNot(profilePic, excludeId)) {
                    throw new RuntimeException("Profile picture already exists");
                }
            } else {
                if (userRepository.existsByProfilePic(profilePic)) {
                    throw new RuntimeException("Profile picture already exists");
                }
            }
        }
    }
}













































