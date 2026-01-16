package com.example.sms.controller;

import com.example.sms.dto.CurriculumResponseDTO;
import com.example.sms.dto.StudentProfileDTO;
import com.example.sms.mapper.StudentMapper;
import com.example.sms.model.Course;
import com.example.sms.model.Student;
import com.example.sms.model.Subject;
import com.example.sms.model.User;
import com.example.sms.repository.UserRepository;
import com.example.sms.security.JwtUtil;
import com.example.sms.services.StudentService;

import io.jsonwebtoken.Claims;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/students")

public class StudentController {

    private final StudentService studentService;
    private final UserRepository userRepository;

    public StudentController(StudentService studentService, UserRepository userRepository) {
        this.studentService = studentService;
        this.userRepository = userRepository;
    }

    // --- LIST ALL STUDENTS ---
    @GetMapping
    public String listStudents(Model model) {
        model.addAttribute("students", studentService.getAll());
        return "students/list";
    }

 @GetMapping("/{id}/curriculum")
public ResponseEntity<Map<String, List<CurriculumResponseDTO>>> getCurriculum(@PathVariable("id") Long studentId) {
    // 1. Gọi service với studentId lấy từ URL
    Map<String, List<CurriculumResponseDTO>> curriculum = studentService.getCurriculumBySemester(studentId);
    
    // 2. Trả về dữ liệu kèm trạng thái 200 OK
    return ResponseEntity.ok(curriculum);
}
    // --- CREATE FORM ---
    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("student", new Student());
        return "students/form";
    }

    // --- SAVE STUDENT ---
    @PostMapping("/save")
    public String saveStudent(@ModelAttribute Student student) {
        studentService.save(student);
        return "redirect:/students";
    }

    // --- GET CURRENT STUDENT BY JWT ---
   

    // --- EDIT FORM ---
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Optional<Student> optionalStudent = studentService.getById(id);
        if (optionalStudent.isPresent()) {
            model.addAttribute("student", optionalStudent.get());
            return "students/form";
        } else {
            return "redirect:/students"; // hoặc trang báo lỗi
        }
    }

    // --- DELETE STUDENT ---
    @GetMapping("/delete/{id}")
    public String deleteStudent(@PathVariable Long id) {
        studentService.delete(id);
        return "redirect:/students";
    }
    @GetMapping("/{id}")
    public ResponseEntity<Student> getById(@PathVariable Long id) {
        return studentService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
