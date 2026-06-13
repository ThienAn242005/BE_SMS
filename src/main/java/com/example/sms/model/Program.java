package com.example.sms.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "program")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Program {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private Integer requiredCredits;
    @Column(nullable = false)
    private Integer mandatoryCredits;

    @Column(nullable = false)
    private Integer optionalCredits; 
    @ManyToOne
    @JoinColumn(name = "department_id")
    private Department department;

    @OneToMany(mappedBy = "program")
    @JsonIgnore
    private List<Student> students = new ArrayList<>();

    // XÓA @ManyToMany cũ, THAY BẰNG:
    @OneToMany(mappedBy = "program", cascade = CascadeType.ALL)
    private List<Curriculum> curriculums = new ArrayList<>();
}