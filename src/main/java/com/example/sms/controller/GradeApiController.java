package com.example.sms.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.sms.dto.PerformanceSummaryDTO;
import com.example.sms.dto.SemesterGradeDTO;
import com.example.sms.model.Grade;
import com.example.sms.services.GradeService;

@RestController
@RequestMapping("/api/grades")

public class GradeApiController {

    private final GradeService gradeService;

    public GradeApiController(GradeService gradeService) {
        this.gradeService = gradeService;
    }

   @GetMapping
public ResponseEntity<List<Grade>> getGradesByStudent(@RequestParam(required = false) Long studentId) {
    if (studentId != null) {
        // Nếu có studentId, chỉ lấy điểm của sinh viên đó
        return ResponseEntity.ok(gradeService.getGradesByStudent(studentId));
    }
    // Nếu không có studentId (Admin), mới lấy tất cả
    return ResponseEntity.ok(gradeService.getAll());
}

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<SemesterGradeDTO>> getGrades(@PathVariable Long studentId) {
        return ResponseEntity.ok(gradeService.getGradesGroupedBySemester(studentId));
    }

    @GetMapping("/student/{studentId}/summary")
    public ResponseEntity<PerformanceSummaryDTO> getPerformanceSummary(@PathVariable Long studentId) {
        return ResponseEntity.ok(gradeService.getPerformanceSummary(studentId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Grade> getGradeById(@PathVariable Long id) {
        return gradeService.getById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Grade> createGrade(@RequestBody Grade grade) {
        return new ResponseEntity<>(gradeService.save(grade), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Grade> updateGrade(@PathVariable Long id, @RequestBody Grade gradeDetails) {
        if (gradeService.getById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        gradeDetails.setId(id);
        return ResponseEntity.ok(gradeService.save(gradeDetails));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGrade(@PathVariable Long id) {
        try {
            gradeService.delete(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}