package com.example.project.dto;

import com.example.project.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "יש למלא שם מלא") String fullName,
        @NotBlank(message = "יש למלא אימייל") @Email(message = "אימייל לא תקין") String email,
        @NotBlank(message = "יש למלא סיסמה") @Size(min = 6, message = "סיסמה של 6 תווים לפחות") String password,
        @NotNull(message = "יש לבחור סוג משתמש") Role role) {
}
