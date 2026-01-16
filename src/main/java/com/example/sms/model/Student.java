package com.example.sms.model;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import jakarta.persistence.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "students", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "studentCode" }),
        @UniqueConstraint(columnNames = { "email" }),
        @UniqueConstraint(columnNames = { "phone" })
})
@ToString(exclude = "classRoom")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String studentCode; // duy nhất

    private String status;

    @Column(nullable = false)
    private String fullName; // có thể trùng

    @Column(nullable = false, unique = true)
    private String email; // duy nhất

    @Column(unique = true)
    private String phone; // duy nhất
    private boolean isDebt;
    private String address; // có thể trùng
    private Integer age; // có thể trùng
    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate birthday; // có thể trùng
    private Double gpa;
    @Column(name = "academic_status")
private String academicStatus; // "NORMAL", "WARNING", "DISMISSAL"
    @ManyToOne
    @JoinColumn(name = "classroom_id")
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties("students")
    private ClassRoom classRoom;
    @ManyToOne
    @JoinColumn(name = "program_id") 
    @JsonIgnore
    private Program program;
    @ManyToOne(fetch = FetchType.EAGER) 
    @JoinColumn(name = "department_id")
    
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties("students") 
    private Department department;

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Enrollment> enrollments;

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Payment> payments;

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL)
    @JsonIgnore 
    private List<Grade> grades;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties("student")
    private User user;
}
