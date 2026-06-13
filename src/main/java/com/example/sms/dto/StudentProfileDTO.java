package com.example.sms.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentProfileDTO {
    private Long id;
    private String studentCode;
    private String fullName;
    private String email;
    private String phone;
    private String avatar;
    private String birthday;
    private String department;
    private String academicStatus;
    private Double gpa;
    private String className;
    private String attendanceStatus;
    private String attendanceNote;
    private boolean isLocked;
    private String lockReason;
    @JsonProperty("isDebt")
    private boolean isDebt;
    private Double totalDebt;
    private Double balance;
    private List<String> debtSubjects;
}