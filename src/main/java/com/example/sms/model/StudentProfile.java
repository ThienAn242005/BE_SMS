package com.example.sms.model;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "student_profiles")
public class StudentProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // THÔNG TIN LIÊN HỆ
    private String email;
    private String phone;
    private String address;
    private String citizenId;

    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate birthday;

    // THÔNG TIN NGÂN HÀNG
    private String bankName;
    private String bankAccountNum;
    private String bankAccountHolder;

    // THÔNG TIN GIA ĐÌNH
    private String fatherName;
    private String fatherJob;
    private Integer fatherBirthYear;
    private String motherName;
    private String motherJob;
    private Integer motherBirthYear;
    private String emergencyPhone;
}