package com.example.sms.controller;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.sms.dto.AttendanceRequest;
import com.example.sms.dto.StudentProfileDTO;
import com.example.sms.services.AttendanceService;

@RestController
@RequestMapping("/api/teacher/attendance")
public class AttendanceController {

    @Autowired private AttendanceService attendanceService;

    // Lấy danh sách sinh viên của một lớp để điểm danh
   @GetMapping("/schedule/{scheduleId}")
    public ResponseEntity<List<StudentProfileDTO>> getStudentsBySchedule(@PathVariable Long scheduleId) {
        // Trong Service mình đã viết hàm getStudentsInCourse nhận vào scheduleId rồi
        return ResponseEntity.ok(attendanceService.getStudentsInCourse(scheduleId));
    }

    // Lưu danh sách điểm danh
    @PostMapping("/save")
    public ResponseEntity<String> saveAttendance(@RequestBody List<AttendanceRequest> requests) {
        attendanceService.saveAll(requests);
        return ResponseEntity.ok("Điểm danh thành công!");
    }
}

