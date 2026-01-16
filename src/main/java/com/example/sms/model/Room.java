package com.example.sms.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "rooms")
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String roomName; // Ví dụ: A.101, B.202

    private int capacity;    // Sức chứa (Ví dụ: 50, 100 sinh viên)

    private String building; // Dãy nhà (Ví dụ: Dãy A, Dãy C)

    private String roomType; // Loại phòng: LÝ THUYẾT, THỰC HÀNH, HỘI TRƯỜNG
    public Room(Long id) {
        this.id = id;
    }
    @OneToMany(mappedBy = "room")
    @JsonIgnore
    private List<Course> courses; // Danh sách các lớp học phần diễn ra tại phòng này
}