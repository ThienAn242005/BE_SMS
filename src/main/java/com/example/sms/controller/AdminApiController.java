package com.example.sms.controller;

import com.example.sms.services.StudentService;
import com.example.sms.services.TeacherService;
import com.example.sms.services.ExamService;
import com.example.sms.repository.StudentRepository;
import com.example.sms.repository.TeacherRepository;
import com.example.sms.repository.ExamRepository;
import com.example.sms.repository.DepartmentRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")

public class AdminApiController {

    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final ExamRepository examRepository;
    private final DepartmentRepository departmentRepository;

    public AdminApiController(StudentRepository studentRepository,
                           TeacherRepository teacherRepository,
                           ExamRepository examRepository,
                           DepartmentRepository departmentRepository) {
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.examRepository = examRepository;
        this.departmentRepository = departmentRepository;
    }

    @GetMapping("/dashboard-stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalStudents", studentRepository.count());
        stats.put("totalTeachers", teacherRepository.count());
        stats.put("totalExams", examRepository.count());
        stats.put("totalDepartments", departmentRepository.count());

        List<Object[]> results = studentRepository.countStudentsByDepartment();
        List<Map<String, Object>> chartData = new ArrayList<>();

        for (Object[] result : results) {
            Map<String, Object> dataPoint = new HashMap<>();
            // result[0] là tên khoa lấy từ s.department.name
            dataPoint.put("name", result[0] != null ? result[0].toString() : "Chưa phân khoa");
            dataPoint.put("count", result[1]);
            chartData.add(dataPoint);
        }

        stats.put("chartData", chartData);

        return ResponseEntity.ok(stats);
    }
}