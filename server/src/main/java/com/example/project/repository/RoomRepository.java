package com.example.project.repository;

import com.example.project.entity.Room;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Integer> {

    List<Room> findByActiveTrueOrderByRoomNameAsc();

    List<Room> findByAcousticsContainingIgnoreCaseOrderByRoomNameAsc(String acoustics);

    boolean existsByRoomNameIgnoreCase(String roomName);

    boolean existsByRoomNameIgnoreCaseAndIdNot(String roomName, Integer id);

    /** נעילת שורת החדר בזמן הזמנה, כדי ששתי הזמנות במקביל לא יתפסו את אותו זמן */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Room> findWithLockById(Integer id);
}
