// ClassRoomRepository.java
package com.example.sms.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.sms.model.ClassRoom;

public interface ClassRoomRepository extends JpaRepository<ClassRoom, Long> {
    
}
