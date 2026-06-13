package com.example.sms.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.example.sms.model.Schedule;
import com.example.sms.services.ScheduleService;

@RestController
@RequestMapping("/api")
public class ScheduleApiController {
    
    private static final Logger logger = LoggerFactory.getLogger(ScheduleApiController.class); 
    private final ScheduleService service;

    public ScheduleApiController(ScheduleService service) { 
        this.service = service; 
    }

    @GetMapping("/schedule/students/{studentId}") 
    public ResponseEntity<List<Schedule>> getScheduleByStudent(@PathVariable Long studentId) {
        
        logger.info("API CALL: Fetching schedule for student ID: {}", studentId);
        
        List<Schedule> studentSchedule;
        try {
            studentSchedule = service.getScheduleForStudent(studentId); 
            logger.info("Service returned {} schedule entries for ID {}.", studentSchedule.size(), studentId);
            
        } catch (Exception e) {
            logger.error("Error retrieving schedule for student ID {}.", studentId, e);
            // Có thể trả về lỗi 500 nếu gặp exception
            return ResponseEntity.internalServerError().build(); 
        }

        // Trả về 200 (OK) với danh sách lịch học
        return ResponseEntity.ok(studentSchedule); 
    }
 @PostMapping("/schedule/generate")
public ResponseEntity<String> generateSchedule(
        @RequestParam Long courseId, 
        @RequestParam Long termId, 
        // Tham số Lý thuyết
        @RequestParam Long theoryRoomId, 
        @RequestParam Integer theoryDay, 
        @RequestParam Integer theoryStart,
        // Tham số Thực hành (Dùng Integer/Long thay vì int/long để chấp nhận giá trị null)
        @RequestParam(required = false) Long practiceRoomId, 
        @RequestParam(required = false) Integer practiceDay, 
        @RequestParam(required = false) Integer practiceStart) {
    
    try {
        // Gọi hàm generateFullSchedules mà chúng ta đã tối ưu trong ScheduleService
        service.generateFullSchedules(
            courseId, termId, 
            theoryRoomId, theoryDay, theoryStart, 
            practiceRoomId, practiceDay, practiceStart
        );
        return ResponseEntity.ok("Đã rải lịch thành công!");
    } catch (Exception e) {
        return ResponseEntity.badRequest().body("Lỗi: " + e.getMessage());
    }
}
@GetMapping("/student/code/{studentCode}")
public ResponseEntity<?> getScheduleByStudentCode(@PathVariable String studentCode) {
    // Gọi xuống service xử lý tìm theo mã sinh viên
    return ResponseEntity.ok(service.findByStudentCode(studentCode));
}
}