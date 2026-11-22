package com.example.project.dto;

import com.example.project.entity.Role;
import jakarta.validation.constraints.NotNull;

public record RoleUpdateRequest(@NotNull(message = "יש לבחור תפקיד") Role role) {
}
