package com.example.project.config;

import com.example.project.entity.*;
import com.example.project.repository.EquipmentRepository;
import com.example.project.repository.RoomRepository;
import com.example.project.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// משתמשי דוגמה, חדרים וציוד. נוצרים רק כשבסיס הנתונים ריק
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final EquipmentRepository equipmentRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, RoomRepository roomRepository,
                           EquipmentRepository equipmentRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roomRepository = roomRepository;
        this.equipmentRepository = equipmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        addUser("מנהל מערכת", "admin@academy.ac.il", "Admin123!", Role.ADMIN);
        addUser("נועה כהן", "student@academy.ac.il", "Student123!", Role.STUDENT);
        addUser("דוד לוי", "teacher@academy.ac.il", "Teacher123!", Role.TEACHER);

        Equipment piano = equipmentRepository.save(new Equipment(null, "פסנתר", 6));
        Equipment drums = equipmentRepository.save(new Equipment(null, "מערכת תופים", 4));
        Equipment recording = equipmentRepository.save(new Equipment(null, "ציוד הקלטה", 3));
        Equipment amp = equipmentRepository.save(new Equipment(null, "מגבר גיטרה", 6));

        addRoom("חדר 101", 2, "יבשה", piano);
        addRoom("חדר 102", 4, "מבודדת", drums, amp);
        addRoom("חדר 103", 3, "יבשה", piano, amp);
        addRoom("אולפן 201", 6, "אולפן הקלטות", recording, piano);
        addRoom("אולפן 202", 4, "אולפן הקלטות", recording, amp);
        addRoom("חדר 301", 20, "מהדהדת", piano, drums);
    }

    private void addUser(String name, String email, String password, Role role) {
        userRepository.save(User.builder().fullName(name).email(email)
                .passwordHash(passwordEncoder.encode(password)).role(role).build());
    }

    private void addRoom(String name, int capacity, String acoustics, Equipment... items) {
        Room room = Room.builder().roomName(name).capacity(capacity).acoustics(acoustics).active(true).build();
        for (Equipment e : items) {
            room.getEquipment().add(RoomEquipment.builder().room(room).equipment(e)
                    .quantity(1).conditionStatus(ConditionStatus.WORKING).build());
        }
        roomRepository.save(room);
    }
}
