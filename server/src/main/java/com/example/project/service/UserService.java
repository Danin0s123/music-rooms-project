package com.example.project.service;

import com.example.project.dto.RegisterRequest;
import com.example.project.dto.UserResponse;
import com.example.project.entity.Role;
import com.example.project.entity.User;
import com.example.project.repository.ReservationRepository;
import com.example.project.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final ReservationRepository reservationRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, ReservationRepository reservationRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.reservationRepository = reservationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse register(RegisterRequest req) {
        if (req.role() == Role.ADMIN) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "אי אפשר להירשם כמנהל מערכת");
        }
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "כבר קיים משתמש עם האימייל הזה");
        }
        User user = User.builder()
                .fullName(req.fullName())
                .email(email)
                .passwordHash(passwordEncoder.encode(req.password())) // הסיסמה נשמרת מוצפנת בלבד
                .role(req.role())
                .build();
        return UserResponse.from(userRepository.save(user));
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "המשתמש לא נמצא"));
    }

    public List<UserResponse> getAll() {
        return userRepository.findAll().stream().map(UserResponse::from).toList();
    }

    public UserResponse getById(Integer id) {
        return UserResponse.from(userRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "המשתמש לא נמצא")));
    }

    public void delete(Integer id) {
        getById(id);
        if (reservationRepository.existsByUserId(id)) {
            throw new ApiException(HttpStatus.CONFLICT, "למשתמש יש הזמנות ולכן אי אפשר למחוק אותו");
        }
        userRepository.deleteById(id);
    }
}
