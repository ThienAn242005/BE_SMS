package com.example.sms.controller;

import com.example.sms.model.Department;
import com.example.sms.repository.DepartmentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
@CrossOrigin(origins = "http://localhost:5173") // Cho phép React truy cập
public class DepartmentApiController {

    private final DepartmentRepository departmentRepository;

    public DepartmentApiController(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    // 1. Lấy tất cả các khoa
    @GetMapping("/all")
    public List<Department> getAll() {
        return departmentRepository.findAll();
    }

    // 2. Thêm khoa mới
    @PostMapping("/add")
    public Department create(@RequestBody Department department) {
        return departmentRepository.save(department);
    }

    // 3. Cập nhật thông tin khoa
    @PutMapping("/update/{id}")
    public ResponseEntity<Department> update(@PathVariable Long id, @RequestBody Department details) {
        return departmentRepository.findById(id).map(dept -> {
            dept.setName(details.getName());
            return ResponseEntity.ok(departmentRepository.save(dept));
        }).orElse(ResponseEntity.notFound().build());
    }

    // 4. Xóa khoa
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return departmentRepository.findById(id).map(dept -> {
            departmentRepository.delete(dept);
            return ResponseEntity.ok().<Void>build();
        }).orElse(ResponseEntity.notFound().build());
    }
}