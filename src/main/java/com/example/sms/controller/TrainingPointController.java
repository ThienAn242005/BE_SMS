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

    @Autowired 
    private TrainingPointService tpService;
    
    @Autowired 
    private EvaluationDetailRepository detailRepository;

    // F5 trang web gọi cái này: Dùng studentCode thay vì studentId
    @GetMapping("/init/{studentCode}/{semesterId}")
    public ResponseEntity<StudentEvaluation> init(
            @PathVariable String studentCode, 
            @PathVariable Long semesterId) {
        // Gọi hàm Service đã update nhận String studentCode
        return ResponseEntity.ok(tpService.getOrInitEvaluation(studentCode, semesterId));
    }

    // Nhấn nút "Lưu" hoặc "Nộp" gọi cái này: Mới thực sự INSERT/UPDATE DB
    @PostMapping("/save/{studentCode}/{semesterId}")
    public ResponseEntity<StudentEvaluation> save(
            @PathVariable String studentCode, 
            @PathVariable Long semesterId, 
            @RequestBody List<EvaluationDetail> details) {
        // Gọi hàm Service đã update nhận String studentCode
        return ResponseEntity.ok(tpService.saveEvaluation(studentCode, semesterId, details));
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
        // StudentEvaluation eval = tpService.syncSystemPoints(id); 
        // Hàm này gọi lại processAutoPoints cho từng dòng
        return ResponseEntity.ok(tpService.syncSystemPoints(id));
    }
}