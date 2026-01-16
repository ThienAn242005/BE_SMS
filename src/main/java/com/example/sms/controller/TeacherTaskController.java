package com.example.sms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.sms.dto.MaterialRequest;
import com.example.sms.model.Material;
import com.example.sms.repository.MaterialRepository;
import com.example.sms.services.MaterialService;

@RestController
@RequestMapping("/api/materials")
public class TeacherTaskController {

    @Autowired
    private MaterialService materialService;
    @Autowired
    private MaterialRepository materialRepository;
    @PostMapping("/upload-metadata")
    public ResponseEntity<?> saveMetadata(@RequestBody MaterialRequest request) {
        try {
            Material saved = materialService.saveMaterial(request);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Lỗi lưu thông tin file: " + e.getMessage());
        }
    }

    @GetMapping("/course/{courseId}")
    public List<Material> getByCourse(@PathVariable Long courseId) {
        return materialRepository.findByCourseId(courseId); // Cần định nghĩa trong Repo
    }
    @DeleteMapping("/{id}")
public ResponseEntity<?> deleteMaterial(@PathVariable Long id) {
    return materialRepository.findById(id).map(material -> {
        materialRepository.delete(material);
        return ResponseEntity.ok().build();
    }).orElse(ResponseEntity.notFound().build());
}
}
