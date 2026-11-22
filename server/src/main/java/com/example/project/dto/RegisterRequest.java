package com.example.project.dto;

import com.example.project.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "שם מלא הוא שדה חובה")
        @Size(max = 100, message = "שם מלא עד 100 תווים")
        String fullName,

        @NotBlank(message = "אימייל הוא שדה חובה")
        @Email(message = "כתובת אימייל לא תקינה")
        @Size(max = 150, message = "אימייל עד 150 תווים")
        String email,

        @NotBlank(message = "סיסמה היא שדה חובה")
        @Size(min = 6, max = 72, message = "סיסמה באורך 6 עד 72 תווים")
        String password,

        @NotNull(message = "יש לבחור סוג משתמש")
        Role role
) {
}
