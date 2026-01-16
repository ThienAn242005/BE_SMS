package com.example.sms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UnpaidCourseDTO {
    private String courseName;
    private Integer credits;
    private Double fee;
}