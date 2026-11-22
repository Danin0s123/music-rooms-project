package com.example.project.service;

import com.example.project.dto.RegisterRequest;
import com.example.project.dto.UserResponse;
import com.example.project.entity.Role;
import com.example.project.entity.User;
import com.example.project.exception.BadRequestException;
import com.example.project.exception.ConflictException;
import com.example.project.exception.NotFoundException;
import com.example.project.repository.ReservationRepository;
import com.example.project.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    /** הרשמה פתוחה לסטודנטים ולמורים בלבד. מנהל מערכת נוצר על ידי מנהל קיים */
    @Transactional
    public UserResponse register(RegisterRequest req) {
        if (req.role() == Role.ADMIN) {
            throw new BadRequestException("אי אפשר להירשם כמנהל מערכת");
        }
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("כבר קיים משתמש עם האימייל הזה");
        }
        User user = User.builder()
                .fullName(req.fullName().trim())
                .email(email)
                .passwordHash(passwordEncoder.encode(req.password()))
                .role(req.role())
                .build();
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public UserResponse getByEmail(String email) {
        return UserResponse.from(findEntityByEmail(email));
    }

    @Transactional(readOnly = true)
    public User findEntityByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NotFoundException("המשתמש לא נמצא"));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAll(Role role) {
        List<User> users = role == null ? userRepository.findAll() : userRepository.findByRoleOrderByFullNameAsc(role);
        return users.stream().map(UserResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public UserResponse getById(Integer id) {
        return UserResponse.from(findEntity(id));
    }

    @Transactional
    public UserResponse changeRole(Integer id, Role role) {
        User user = findEntity(id);
        user.setRole(role);
        return UserResponse.from(user);
    }

    @Transactional
    public void delete(Integer id) {
        User user = findEntity(id);
        if (reservationRepository.existsByUserId(id)) {
            throw new ConflictException("למשתמש יש הזמנות במערכת ולכן אי אפשר למחוק אותו");
        }
        userRepository.delete(user);
    }

    private User findEntity(Integer id) {
        return userRepository.findById(id).orElseThrow(() -> new NotFoundException("משתמש " + id + " לא נמצא"));
    }
}
