package com.example.project.repository;

import com.example.project.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Integer> {

    List<Room> findByActiveTrue();

    List<Room> findByAcousticsContaining(String acoustics);

    boolean existsByRoomName(String roomName);
}
