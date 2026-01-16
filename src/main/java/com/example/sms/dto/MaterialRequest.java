package com.example.sms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
// File: com.example.sms.dto.MaterialRequest.java
public class MaterialRequest {
    private String title;
    private String fileUrl; // URL nhận từ Cloudinary
    private String fileType;
    private Long courseId;
    
    // Getters và Setters
}
