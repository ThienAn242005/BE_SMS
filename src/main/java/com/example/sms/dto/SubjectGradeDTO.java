package com.example.sms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SubjectGradeDTO {
    private String name;    // Tên môn học
    private int credit;     // Số tín chỉ
    private double grade;   // Điểm số
}