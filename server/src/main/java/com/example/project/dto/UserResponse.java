package com.example.project.dto;

import com.example.project.entity.Role;
import com.example.project.entity.User;

public record UserResponse(Integer id, String fullName, String email, Role role) {

    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getFullName(), u.getEmail(), u.getRole());
    }
}
