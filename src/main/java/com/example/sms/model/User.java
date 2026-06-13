package com.example.sms.model;

import com.example.sms.enums.Role;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "users") // Bảng users
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username; // dùng để login

    @Column(nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private String password; // lưu hashed password

    @Column(nullable = false)
    private String fullName; // tên đầy đủ

    @Column(nullable = false, unique = true)
    private String email;

    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    private String avatar; // link avatar (nếu muốn)

    private String address; // địa chỉ
    private boolean enabled = true;
    @OneToOne(mappedBy = "user")
    private Student student;

    @OneToOne(mappedBy = "user")
    private Accountant accountant;

    // THÊM DÒNG NÀY ĐỂ HẾT LỖI UNDEFINED TRONG AUTHCONTROLLER
    @OneToOne(mappedBy = "user")
    private Teacher teacher;

}
