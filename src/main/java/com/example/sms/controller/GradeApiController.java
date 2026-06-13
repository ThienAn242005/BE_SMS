package com.example.sms.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.example.sms.dto.PerformanceSummaryDTO;
import com.example.sms.dto.SemesterGradeDTO;
import com.example.sms.model.Grade;
import com.example.sms.services.GradeService;

@RestController
@RequestMapping("/api/grades")
@PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
public class GradeApiController {

    private final GradeService gradeService;

    // Chỉ cần Inject GradeService vì logic GPA đã nằm gọn trong Service này
    public GradeApiController(GradeService gradeService) {
        this.gradeService = gradeService;
    }

    // --- CÁC HÀM GET DỮ LIỆU ---

    @GetMapping
    public ResponseEntity<List<Grade>> getGradesByStudent(@RequestParam(required = false) String studentCode) {
        if (studentCode != null && !studentCode.isEmpty()) {
            return ResponseEntity.ok(gradeService.getGradesByStudent(studentCode));
        }
        return ResponseEntity.ok(gradeService.getAll());
    }
    
    @GetMapping("/student/{studentCode}")
    public ResponseEntity<List<SemesterGradeDTO>> getGrades(@PathVariable String studentCode) {
        return ResponseEntity.ok(gradeService.getGradesGroupedBySemester(studentCode));
    }

    @GetMapping("/student/{studentCode}/summary")
    public ResponseEntity<PerformanceSummaryDTO> getPerformanceSummary(@PathVariable String studentCode) {
        return ResponseEntity.ok(gradeService.getPerformanceSummary(studentCode));
    }

    // --- CÁC HÀM CRUD (TỰ ĐỘNG CẬP NHẬT GPA QUA SERVICE) ---

    @PostMapping
    public ResponseEntity<Grade> createGrade(@RequestBody Grade grade) {
        // Khi gọi gradeService.save, nó đã tự tính Score, GPA4 và cập nhật luôn bảng Student Academic
        Grade savedGrade = gradeService.save(grade);
        return new ResponseEntity<>(savedGrade, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Grade> updateGrade(@PathVariable Long id, @RequestBody Grade gradeDetails) {
        return gradeService.getById(id).map(existingGrade -> {
            gradeDetails.setId(id);
            // Tương tự, hàm save này sẽ lo toàn bộ việc tính toán lại GPA
            Grade updatedGrade = gradeService.save(gradeDetails);
            return ResponseEntity.ok(updatedGrade);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGrade(@PathVariable Long id) {
        try {
            // Hàm delete trong GradeService cũng đã được thêm logic tính lại GPA sau khi xóa
            gradeService.delete(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    // Endpoint dự phòng cho React
    @GetMapping("/student/code/{studentCode}")
    public ResponseEntity<List<SemesterGradeDTO>> getGradesByStudentCode(@PathVariable String studentCode) {
        return ResponseEntity.ok(gradeService.getGradesGroupedBySemester(studentCode));
    }

    @GetMapping("/student/code/{studentCode}/summary")
    public ResponseEntity<PerformanceSummaryDTO> getPerformanceSummaryByStudentCode(@PathVariable String studentCode) {
        return ResponseEntity.ok(gradeService.getPerformanceSummary(studentCode));
    }
}