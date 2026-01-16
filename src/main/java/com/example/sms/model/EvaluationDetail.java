package com.example.sms.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "evaluation_details")
public class EvaluationDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "evaluation_id")
    @JsonIgnore
    private StudentEvaluation evaluation; // Thuộc phiếu đánh giá nào

    @ManyToOne
    @JoinColumn(name = "criteria_id")
    private TrainingCriteria criteria; // Thuộc tiêu chí nào trong bộ khung

    // Các cột điểm tương ứng với yêu cầu của bạn
    private Integer studentPoint = 0;  // Sinh viên tự chấm
    private Integer advisorPoint = 0;  // CVHT xác nhận
    private Integer deptPoint = 0;     // Khoa/Trường xác nhận

    @Column(columnDefinition = "TEXT")
    private String studentNote; // Sinh viên viết vắn tắt nhận xét
    
    @Column(columnDefinition = "TEXT")
    private String advisorNote; // Nhận xét của CVHT
}