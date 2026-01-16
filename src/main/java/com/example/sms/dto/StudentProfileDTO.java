package com.example.sms.dto;

import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class StudentProfileDTO {
    private Long id;
    private String studentCode;
    private String fullName;
    private String email;
    private String phone;
    private String avatar;
    private String birthday;
    private String department;
    // THÊM 2 TRƯỜNG NÀY VÀO ĐÂY
    private String academicStatus;
    private Double gpa;
    private String attendanceStatus; // Lưu 'PRESENT', 'ABSENT', 'LATE'
    private String attendanceNote;
}