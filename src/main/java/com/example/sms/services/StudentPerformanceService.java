package com.example.sms.services;

import com.example.sms.dto.PerformanceSummaryDTO;
import com.example.sms.model.Grade;
import com.example.sms.model.Student;
import com.example.sms.repository.GradeRepository;
import com.example.sms.repository.StudentRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentPerformanceService {

    @Autowired
    private GradeRepository gradeRepository;
    
    @Autowired
    private StudentRepository studentRepository;

    /**
     * Tính tổng tín chỉ đã đạt được của sinh viên.
     * CẬP NHẬT: Lấy credit từ Subject thông qua Course.
     */
    private int calculateAccumulatedCredits(Long studentId) {
        // Lấy các bản ghi không phải điểm F (Trượt)
        List<Grade> passedGrades = gradeRepository.findByStudentIdAndGradeLetterNot(studentId, "F"); 
        
        return passedGrades.stream()
            .mapToInt(grade -> {
                // KIỂM TRA NULL 3 LỚP: Grade -> Course -> Subject
                if (grade.getCourse() != null && grade.getCourse().getSubject() != null) {
                    return grade.getCourse().getSubject().getCredit();
                }
                return 0;
            })
            .sum();
    }
    
    /**
     * Tính GPA Tích lũy thực tế dựa trên trọng số tín chỉ.
     * Công thức: sum(score * credit) / sum(credit)
     */
    private double calculateCumulativeGpa(List<Grade> studentGrades) {
        double totalWeightedScore = 0;
        int totalCredits = 0;

        for (Grade g : studentGrades) {
            if (g.getGpa4() != null && g.getCourse() != null && g.getCourse().getSubject() != null) {
                int credits = g.getCourse().getSubject().getCredit();
                totalWeightedScore += g.getGpa4() * credits;
                totalCredits += credits;
            }
        }

        if (totalCredits == 0) return 0.0;
        double gpa = totalWeightedScore / totalCredits;
        return Math.round(gpa * 100.0) / 100.0; // Làm tròn 2 chữ số thập phân
    }

    /**
     * Lấy tóm tắt hiệu suất học tập.
     */
    public PerformanceSummaryDTO getPerformanceSummary(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found with ID: " + studentId));

        int requiredCredits = 0;
        if (student.getProgram() != null) {
            requiredCredits = student.getProgram().getRequiredCredits();
        }

        int accumulated = calculateAccumulatedCredits(studentId);
        
        List<Grade> allGrades = gradeRepository.findByStudentId(studentId);
        double cumulativeGpa = calculateCumulativeGpa(allGrades); 

        PerformanceSummaryDTO summary = new PerformanceSummaryDTO();
        summary.setStudentId(studentId);
        summary.setRequiredCredits(requiredCredits);
        summary.setAccumulatedCredits(accumulated);
        // Đảm bảo số tín chỉ còn lại không âm
        summary.setRemainingCredits(Math.max(0, requiredCredits - accumulated));
        summary.setGpaCumulative(cumulativeGpa); 
        
        return summary;
    }
}