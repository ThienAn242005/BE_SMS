package com.example.sms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TrainingGradeDTO {
    private String semesterName;
    private int credit;
    private double score; // Điểm hệ 10
}