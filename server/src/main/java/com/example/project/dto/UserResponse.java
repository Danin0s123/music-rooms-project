package com.example.project.dto;

import com.example.project.entity.Role;
import com.example.project.entity.User;

public record UserResponse(Integer id, String fullName, String email, Role role) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRole());
    }
}
