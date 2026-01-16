package com.example.sms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
@Data
@AllArgsConstructor
public class CurriculumResponseDTO {
    private Long id;
    private String subjectCode;
    private String subjectName;
    private int credit;
    private int lectureHours;
    private int practiceHours;
    private String courseType; // Lấy từ Curriculum
    private String knowledgeBlockName; // Lấy từ KnowledgeBlock
    private Integer minOptionalCredits;
    private Integer programRequiredCredits;
}
