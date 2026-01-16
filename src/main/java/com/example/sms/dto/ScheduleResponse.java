package com.example.sms.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleResponse {
    private Long id;
    private String subject;      // Tên môn học
    private String code;         // Mã lớp học phần (Section Code)
    private String dayOfWeek;    // MONDAY, TUESDAY...
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    private String date;         // QUAN TRỌNG: Định dạng YYYY-MM-DD
    private String startTime;    // HH:mm
    private String endTime;      // HH:mm
    private Integer startPeriod; // Tiết bắt đầu (để React biết nằm ca nào)
    private Integer endPeriod;   // Tiết kết thúc
    private String room;         // Tên phòng học
    private String teacher;      // Tên giảng viên
    private String status;       // ACTIVE, POSTPONED, RESCHEDULED (Để làm mờ card)
    private String sessionType;  // THEORY, PRACTICE, EXAM (Để tô màu xanh/xám)
    private Long courseId;       // Để truyền sang trang RescheduleFinder
}
