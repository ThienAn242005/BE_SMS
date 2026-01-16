package com.example.sms.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.sms.dto.MaterialRequest;
import com.example.sms.model.Course;
import com.example.sms.model.Material;
import com.example.sms.repository.CourseRepository;
import com.example.sms.repository.MaterialRepository;

import jakarta.transaction.Transactional;

// File: com.example.sms.services.MaterialService.java
@Service
public class MaterialService {
    @Autowired
    private MaterialRepository materialRepository;
    @Autowired
    private CourseRepository courseRepository;

    @Transactional
    public Material saveMaterial(MaterialRequest request) {
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khóa học"));

        Material material = new Material();
        material.setTitle(request.getTitle());
        material.setFilePath(request.getFileUrl()); // Lưu URL Cloudinary vào cột filePath
        material.setFileType(request.getFileType());
        material.setCourse(course);

        return materialRepository.save(material);
    }
}
