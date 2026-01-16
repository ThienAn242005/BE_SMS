package com.example.sms.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "program_semester_config", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"program_id", "semester_id"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProgramSemesterConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "program_id", nullable = false)
    private Program program;

    @ManyToOne
    @JoinColumn(name = "semester_id", nullable = false)
    private Semester semester;

    @Column(nullable = false)
    private Integer minOptionalCredits; // Ví dụ: Kỳ 6 ngành CNTT cần 4 TC tự chọn

    @Column
    private String note; // Ghi chú thêm nếu cần
}