package com.example.sms.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.example.sms.model.Department;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
    
    // Tải Department cùng với Students VÀ Teachers.
    // Dùng DISTINCT để tránh kết quả bị trùng lặp do JOIN.
    @Query("SELECT DISTINCT d FROM Department d LEFT JOIN FETCH d.students LEFT JOIN FETCH d.teachers")
    List<Department> findAllWithCounts();
    Optional<Department> findByName(String name);
}