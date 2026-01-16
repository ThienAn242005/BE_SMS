package com.example.sms.dto;

import lombok.Data;

@Data
public class AttendanceRequest {
    private Long scheduleId;
    private Long studentId;
    private String status;
    private String note;
}
