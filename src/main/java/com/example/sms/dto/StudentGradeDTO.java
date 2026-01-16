package com.example.sms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor // <-- Cái này sẽ tạo Constructor có đủ 8 tham số cho bạn
public class StudentGradeDTO {
    // Thứ tự khai báo phải khớp với SELECT NEW trong Repository
    private Long enrollmentId;
    private Long studentId;
    private String studentCode;
    private String fullName;
    private String email;
    private String birthday;
    private Double midTerm;
    private Double finalTerm;
    private Double assignment;
    private Double score;
}