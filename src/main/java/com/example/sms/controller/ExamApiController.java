package com.example.sms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.sms.model.Exam;
import com.example.sms.services.ExamService;

@RestController
@RequestMapping("/api/exams")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class ExamApiController {
    @Autowired
    private ExamService service;

    @GetMapping("/all")
    public List<Exam> getAll() {
        return service.getAll();
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Exam>> getStudentExams(@PathVariable Long studentId) {
        List<Exam> exams = service.getExamsByStudent(studentId);
        if (exams.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(exams);
    }

 @PostMapping("/add")
    public ResponseEntity<?> create(@RequestBody Exam exam) {
        try {
            return ResponseEntity.ok(service.save(exam));
        } catch (RuntimeException e) {
            // Trả về lỗi nghiệp vụ (ví dụ: không phải tuần cuối)
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Lỗi hệ thống: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Exam details) {
        try {
            return service.getById(id).map(exam -> {
                exam.setExamDate(details.getExamDate());
                exam.setStartTime(details.getStartTime());
                exam.setShift(details.getShift());
                exam.setExamType(details.getExamType());
                exam.setCourse(details.getCourse());
                exam.setTeacher(details.getTeacher());
                exam.setRoom(details.getRoom());
                exam.setAcademicTerm(details.getAcademicTerm()); // Đảm bảo có term
                return ResponseEntity.ok(service.save(exam));
            }).orElse(ResponseEntity.notFound().build());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok().build();
    }
}
