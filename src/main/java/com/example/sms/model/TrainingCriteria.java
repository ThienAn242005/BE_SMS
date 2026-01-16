package com.example.sms.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Data
@Entity
@Table(name = "training_criteria")
public class TrainingCriteria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String section; // Ví dụ: "I", "I.1", "II"
    
    @Column(columnDefinition = "TEXT")
    private String content; // Nội dung tiêu chí (ví dụ: "Điểm học tập...")

    private Integer minPoint; // Điểm tối thiểu (thường là 0)
    private Integer maxPoint; // Điểm tối đa (ví dụ: 20)

    @ManyToOne
    @JoinColumn(name = "parent_id")
    @JsonIgnore
    private TrainingCriteria parent; // Để phân cấp mục lớn/mục con

    @OneToMany(mappedBy = "parent")
    @JsonIgnore
    private List<TrainingCriteria> children; // Danh sách các tiêu chí con
}