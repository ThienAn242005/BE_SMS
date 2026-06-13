package com.example.sms.model;

import java.time.LocalDate;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "teachers")
public class Teacher {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String teacherCode;
    private String fullName;
    private String email;
    private String phone;
    private String address;
    private Integer age;
    private LocalDate birthday;

    // Thay đổi từ String sang mối quan hệ ManyToOne
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "department_id")
    @JsonIgnoreProperties("teachers") // Tránh vòng lặp vô tận khi render JSON
    private Department department;

    @OneToMany(mappedBy = "teacher", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Course> courses;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    @JsonIgnoreProperties("teacher")
    private User user;
    @OneToOne(mappedBy = "advisor")
    @JsonIgnoreProperties("advisor") // Tránh vòng lặp JSON: Class -> Teacher -> Class
    private ClassRoom advisorClass;
}