package com.example.user_admin.service;

import java.util.List;
import java.util.Optional;

import org.springframework.web.multipart.MultipartFile;

import com.example.user_admin.dto.UpdateUserDto;
import com.example.user_admin.dto.UserDto;
import com.example.user_admin.model.User;

public interface UserService {

    User register(User user);

    User login(String email, String password, String role);

    User createUser(UserDto userDto);
    Optional<User> getUserById(String id);
    List<User> getAllUsers();
    User updateUser(String id, UpdateUserDto updateUserDto);
    void deleteUser(String id);

    String forgotPassword(String email);
    void resetPassword(String token, String newPassword);

    User uploadProfilePicture(String userId, MultipartFile file);
    byte[] getProfilePictureData(String userId);
    String getProfilePictureContentType(String userId);
}



























