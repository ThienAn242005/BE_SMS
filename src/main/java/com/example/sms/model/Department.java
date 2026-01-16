package com.example.sms.model;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "departments")
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, unique=true)
    private String name;

    // THÊM JsonIgnore ở đây để khi lấy Teacher -> Department 
    // nó không cố load danh sách sinh viên của khoa đó lên gây nặng và lỗi
    @OneToMany(mappedBy = "department")
    @JsonIgnore 
    private Set<Student> students;

    @OneToMany(mappedBy = "department")
    @JsonIgnore
    private Set<Teacher> teachers;
}