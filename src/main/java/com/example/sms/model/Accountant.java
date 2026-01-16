package com.example.sms.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "accountants")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Accountant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Liên kết với User (tài khoản đăng nhập)
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private String fullName;

    @Column(unique = true, nullable = false)
    private String employeeCode; // Mã nhân viên kế toán

    private String email;

    private String phone;

    private String department; // Phòng ban

    private LocalDateTime createdAt = LocalDateTime.now();
}
