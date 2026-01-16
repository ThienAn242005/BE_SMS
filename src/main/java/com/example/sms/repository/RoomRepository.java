package com.example.sms.repository;

import com.example.sms.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    // Nếu bro muốn tìm phòng theo tên sau này:
    // Optional<Room> findByRoomName(String roomName);
}