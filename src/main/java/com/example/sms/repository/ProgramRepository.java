package com.example.sms.repository;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.sms.model.Program;

import java.util.List;

public interface ProgramRepository extends JpaRepository <Program, Long> {
    // Truy vấn để tìm chương trình theo ID khoa
    List<Program> findByDepartmentId(Long departmentId);
}