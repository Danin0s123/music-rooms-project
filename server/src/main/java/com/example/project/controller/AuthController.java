package com.example.project.controller;

import com.example.project.dto.RegisterRequest;
import com.example.project.dto.UserResponse;
import com.example.project.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /** הרשמה: 201 / 400 / 409 */
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.register(req));
    }

    /**
     * התחברות ב-HTTP Basic: אם האימייל והסיסמה בכותרת Authorization נכונים,
     * מחזירים את פרטי המשתמש והתפקיד שלו (200). אחרת 401.
     */
    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(Authentication authentication) {
        return ResponseEntity.ok(userService.getByEmail(authentication.getName()));
    }
}
