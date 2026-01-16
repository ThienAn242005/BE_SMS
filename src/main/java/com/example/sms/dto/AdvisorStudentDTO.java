package com.example.sms.dto;

import lombok.Data;

@Data
public class AdvisorStudentDTO {
    private Long id;
    private String studentCode;
    private String fullName;
    private String email;
    private String phone;
    private Double gpa;
    private String academicStatus;
    private boolean isDebt; // Trạng thái nợ học phí
}
