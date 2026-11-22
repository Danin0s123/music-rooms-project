package com.example.project.config;

import com.example.project.entity.*;
import com.example.project.repository.EquipmentRepository;
import com.example.project.repository.RoomRepository;
import com.example.project.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * נתוני דוגמה: נוצרים רק כשבסיס הנתונים ריק (הפעלה ראשונה).
 * משתמשי הדוגמה מופיעים ב-README.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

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
        log.info("Empty database - creating sample data");

        userRepository.save(user("מנהל מערכת", "admin@academy.ac.il", "Admin123!", Role.ADMIN));
        userRepository.save(user("נועה כהן", "student@academy.ac.il", "Student123!", Role.STUDENT));
        userRepository.save(user("דוד לוי", "teacher@academy.ac.il", "Teacher123!", Role.TEACHER));

        Equipment piano = equipmentRepository.save(equipment("פסנתר", 6));
        Equipment drums = equipmentRepository.save(equipment("מערכת תופים", 4));
        Equipment recording = equipmentRepository.save(equipment("ציוד הקלטה", 3));
        Equipment amp = equipmentRepository.save(equipment("מגבר גיטרה", 6));

        Room r101 = room("חדר 101", 2, "יבשה");
        add(r101, piano, 1, ConditionStatus.WORKING);
        roomRepository.save(r101);

        Room r102 = room("חדר 102", 4, "מבודדת");
        add(r102, drums, 1, ConditionStatus.WORKING);
        add(r102, amp, 2, ConditionStatus.WORKING);
        roomRepository.save(r102);

        Room r201 = room("אולפן 201", 6, "אולפן הקלטות");
        add(r201, recording, 1, ConditionStatus.WORKING);
        add(r201, piano, 1, ConditionStatus.IN_REPAIR);
        roomRepository.save(r201);

        Room r202 = room("חדר 202", 10, "מהדהדת");
        add(r202, piano, 1, ConditionStatus.WORKING);
        add(r202, drums, 1, ConditionStatus.MISSING);
        roomRepository.save(r202);

        Room r103 = room("חדר 103", 3, "יבשה");
        add(r103, piano, 1, ConditionStatus.WORKING);
        add(r103, amp, 1, ConditionStatus.WORKING);
        roomRepository.save(r103);

        Room r104 = room("חדר 104", 2, "מבודדת");
        add(r104, drums, 1, ConditionStatus.WORKING);
        roomRepository.save(r104);

        Room r203 = room("אולפן 203", 5, "אולפן הקלטות");
        add(r203, recording, 1, ConditionStatus.WORKING);
        add(r203, piano, 1, ConditionStatus.WORKING);
        roomRepository.save(r203);

        Room r301 = room("חדר 301", 20, "מהדהדת");
        add(r301, piano, 1, ConditionStatus.WORKING);
        add(r301, drums, 1, ConditionStatus.WORKING);
        add(r301, amp, 2, ConditionStatus.WORKING);
        roomRepository.save(r301);

        Room r302 = room("אולפן 302", 4, "אולפן הקלטות");
        add(r302, recording, 1, ConditionStatus.WORKING);
        add(r302, amp, 1, ConditionStatus.WORKING);
        roomRepository.save(r302);
    }

    private User user(String name, String email, String password, Role role) {
        return User.builder().fullName(name).email(email).passwordHash(passwordEncoder.encode(password)).role(role)
                .build();
    }

    private Equipment equipment(String name, int quantity) {
        return Equipment.builder().equipmentName(name).quantity(quantity).build();
    }

    private Room room(String name, int capacity, String acoustics) {
        return Room.builder().roomName(name).capacity(capacity).acoustics(acoustics).active(true).build();
    }

    private void add(Room room, Equipment equipment, int quantity, ConditionStatus status) {
        room.getEquipment().add(RoomEquipment.builder()
                .room(room).equipment(equipment).quantity(quantity).conditionStatus(status).build());
    }
}
