package com.example.sms.controller;

import com.example.sms.model.EvaluationDetail;
import com.example.sms.model.StudentEvaluation;
import com.example.sms.repository.EvaluationDetailRepository;
import com.example.sms.services.TrainingPointService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/training-points")
@CrossOrigin(origins = "http://localhost:5173")
public class TrainingPointController {
    @Autowired private TrainingPointService tpService;
    @Autowired private EvaluationDetailRepository detailRepository;

    // F5 trang web gọi cái này: KHÔNG tạo bản ghi mới trong DB
    @GetMapping("/init/{studentId}/{semesterId}")
    public ResponseEntity<StudentEvaluation> init(@PathVariable Long studentId, @PathVariable Long semesterId) {
        return ResponseEntity.ok(tpService.getOrInitEvaluation(studentId, semesterId));
    }

    // Nhấn nút "Lưu" hoặc "Nộp" gọi cái này: Mới thực sự INSERT/UPDATE DB
    @PostMapping("/save/{studentId}/{semesterId}")
    public ResponseEntity<StudentEvaluation> save(@PathVariable Long studentId, 
                                                @PathVariable Long semesterId, 
                                                @RequestBody List<EvaluationDetail> details) {
        return ResponseEntity.ok(tpService.saveEvaluation(studentId, semesterId, details));
    }
    @GetMapping("/details/{evaluationId}")
public ResponseEntity<List<EvaluationDetail>> getDetails(@PathVariable Long evaluationId) {
    // 1. Gọi repository để lấy danh sách chi tiết
    List<EvaluationDetail> details = detailRepository.findByEvaluationId(evaluationId);
    
    // 2. Nếu không tìm thấy, trả về danh sách trống thay vì báo lỗi
    if (details == null) {
        return ResponseEntity.ok(List.of());
    }
    
    // 3. Trả về dữ liệu cho React
    return ResponseEntity.ok(details);
}
@PostMapping("/sync/{id}")
public ResponseEntity<?> syncPoints(@PathVariable Long id) {
    StudentEvaluation eval = tpService.syncSystemPoints(id); // Hàm này gọi lại processAutoPoints cho từng dòng
    return ResponseEntity.ok(eval);
}
}
