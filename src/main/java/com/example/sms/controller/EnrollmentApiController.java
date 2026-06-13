package com.example.sms.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.example.sms.model.Enrollment;
import com.example.sms.services.EnrollmentService;

@RestController
@RequestMapping("/api/enrollments")
@PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
@CrossOrigin(origins = "http://localhost:5173", allowedHeaders = "*")
public class EnrollmentApiController {

    private final EnrollmentService enrollmentService;

    public EnrollmentApiController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    /**
     * 1. LẤY TẤT CẢ ĐĂNG KÝ
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Enrollment>> getAllEnrollments() {
        return ResponseEntity.ok(enrollmentService.getAll());
    }

    /**
     * 🟢 ĐÃ SỬA: Khớp với React gọi /api/enrollments/student/{studentCode}
     */
    @GetMapping("/student/{studentCode}")
    public ResponseEntity<List<Enrollment>> getEnrollmentsByStudentCode(@PathVariable String studentCode) {
        // Sử dụng logic tìm theo String code để tránh lỗi 403/mismatched path
        List<Enrollment> enrollments = enrollmentService.getByStudentCode(studentCode);
        return ResponseEntity.ok(enrollments);
    }

    /**
     * 🟢 ĐÃ SỬA: Khớp với React gọi POST /api/enrollments/enroll
     */
    @PostMapping("/enroll")
    public ResponseEntity<?> enrollCourseByCode(@RequestBody Map<String, Object> payload) {
        try {
            String studentCode = (String) payload.get("studentCode");
            Object courseIdObj = payload.get("courseId");

            if (studentCode == null || courseIdObj == null) {
                return ResponseEntity.badRequest().body(Map.of("message", "Thiếu studentCode hoặc courseId"));
            }

            Long courseId = Long.valueOf(courseIdObj.toString());
            Enrollment saved = enrollmentService.enrollStudentByCode(studentCode, courseId);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    /**
     * 2. GIỮ LẠI (Nếu cần dùng ID số cho nội bộ)
     */
    @GetMapping("/id/{studentId}")
    public ResponseEntity<List<Enrollment>> getEnrollmentsByStudent(@PathVariable Long studentId) {
        List<Enrollment> enrollments = enrollmentService.getByStudentId(studentId);
        return ResponseEntity.ok(enrollments);
    }

    /**
     * 4. HỦY ĐĂNG KÝ (XÓA)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEnrollment(@PathVariable Long id) {
        try {
            enrollmentService.delete(id);
            return ResponseEntity.ok(Map.of("message", "Đã hủy đăng ký thành công"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                 .body(Map.of("message", "Lỗi: " + e.getMessage()));
        }
    }

    /**
     * 5. DUYỆT ĐĂNG KÝ
     */
    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> approveEnrollment(@PathVariable Long id) {
        return enrollmentService.findById(id).map(enrollment -> {
            enrollment.setApproved(true);
            enrollmentService.save(enrollment);
            return ResponseEntity.ok(Map.of("message", "Đã duyệt môn học và cập nhật học phí"));
        }).orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Không tìm thấy ID")));
    }
}