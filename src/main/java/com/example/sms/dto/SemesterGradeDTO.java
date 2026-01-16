package com.example.sms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class SemesterGradeDTO {
    private String semesterName;           // Ví dụ: "Học kỳ 1"
    private List<SubjectGradeDTO> subjects; // Danh sách môn trong kỳ
    
}