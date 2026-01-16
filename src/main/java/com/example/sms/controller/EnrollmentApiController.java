package com.example.sms.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.sms.model.Enrollment;
import com.example.sms.services.EnrollmentService;

@RestController
@RequestMapping("/api/enrollments")
// Cho phép React (Vite) truy cập và xử lý các phương thức CRUD
@CrossOrigin(origins = "http://localhost:5173", allowedHeaders = "*")
public class EnrollmentApiController {

    private final EnrollmentService enrollmentService;

    // Sử dụng Constructor Injection để đảm bảo tính sẵn sàng của Service
    public EnrollmentApiController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    /**
     * 1. LẤY TẤT CẢ ĐĂNG KÝ
     * Trả về: List<Enrollment> -> JSON Array []
     */
    @GetMapping
    public ResponseEntity<List<Enrollment>> getAllEnrollments() {
        return ResponseEntity.ok(enrollmentService.getAll());
    }

    /**
     * 2. LẤY DANH SÁCH THEO SINH VIÊN
     * Đảm bảo React nhận được một mảng để dùng hàm .map() hoặc .forEach()
     */
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Enrollment>> getEnrollmentsByStudent(@PathVariable Long studentId) {
        List<Enrollment> enrollments = enrollmentService.getByStudentId(studentId);
        return ResponseEntity.ok(enrollments);
    }

    /**
     * 3. ĐĂNG KÝ MÔN HỌC MỚI
     */
    @PostMapping("/enroll")
    public ResponseEntity<?> enrollCourse(@RequestBody Map<String, Long> payload) {
        Long studentId = payload.get("studentId");
        Long courseId = payload.get("courseId");

        if (studentId == null || courseId == null) {
            return ResponseEntity.badRequest().body("Thiếu studentId hoặc courseId");
        }

        try {
            Enrollment saved = enrollmentService.enrollStudent(studentId, courseId);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            // Trả về lỗi Logic (Trùng lịch, đầy sĩ số...)
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 4. HỦY ĐĂNG KÝ (XÓA)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEnrollment(@PathVariable Long id) {
        try {
            enrollmentService.delete(id);
            return ResponseEntity.ok("Đã hủy đăng ký thành công");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                 .body("Lỗi: " + e.getMessage());
        }
    }

    /**
     * 5. DUYỆT ĐĂNG KÝ
     */
    @PatchMapping("/{id}/approve")
    public ResponseEntity<String> approveEnrollment(@PathVariable Long id) {
        return enrollmentService.findById(id).map(enrollment -> {
            enrollment.setApproved(true);
            enrollmentService.save(enrollment);
            return ResponseEntity.ok("Đã duyệt môn học và cập nhật học phí");
        }).orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body("Không tìm thấy ID"));
    }
}