package com.example.sms.controller;

import com.example.sms.model.Teacher;
import com.example.sms.services.TeacherService;

import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller // Dùng @Controller để xử lý Web MVC (trả về View/Redirect)
@RequestMapping("/teachers") // Base URL cho tất cả các hành động liên quan đến giáo viên
public class TeacherController {

    private final TeacherService service;

    // Dependency Injection qua Constructor
    public TeacherController(TeacherService service) {
        this.service = service;
    }

    // ---------------------------------------------------
    // --- 1. LIST ALL TEACHERS (/teachers) ---
    // ---------------------------------------------------
    @GetMapping
    public String listTeachers(Model model) {
        // Lấy tất cả giáo viên và thêm vào Model
        model.addAttribute("teachers", service.getAll()); 
        // Trả về tên View (giả định: src/main/resources/templates/teachers/list.html)
        return "teachers/list"; 
    }

    // ---------------------------------------------------
    // --- 2. CREATE FORM (/teachers/create) ---
    // ---------------------------------------------------
    @GetMapping("/create")
    public String createForm(Model model) {
        // Thêm một đối tượng Teacher trống vào Model
        model.addAttribute("teacher", new Teacher()); 
        // Trả về View Form (giả định: src/main/resources/templates/teachers/form.html)
        return "teachers/form"; 
    }

    // ---------------------------------------------------
    // --- 3. EDIT FORM (/teachers/edit/{id}) ---
    // ---------------------------------------------------
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        // Tìm giáo viên theo ID
        Optional<Teacher> optionalTeacher = service.getById(id);
        
        if (optionalTeacher.isPresent()) {
            // Nếu tìm thấy: Thêm đối tượng Teacher vào Model để điền dữ liệu vào form
            model.addAttribute("teacher", optionalTeacher.get()); 
            // Trả về View Form
            return "teachers/form";
        } else {
            // Nếu không tìm thấy: Chuyển hướng người dùng về trang danh sách
            return "redirect:/teachers"; 
        }
    }

    // ---------------------------------------------------
    // --- 4. SAVE/UPDATE TEACHER (Xử lý POST từ Form) ---
    // ---------------------------------------------------
    @PostMapping("/save")
    public String saveTeacher(@ModelAttribute Teacher teacher) {
        // Spring tự động binding dữ liệu form vào đối tượng 'teacher'.
        // Service sẽ xử lý cả Create (nếu ID null) và Update (nếu ID tồn tại).
        service.save(teacher);
        // Chuyển hướng người dùng về trang danh sách sau khi lưu
        return "redirect:/teachers"; 
    }

    // ---------------------------------------------------
    // --- 5. DELETE TEACHER (/teachers/delete/{id}) ---
    // ---------------------------------------------------
    @GetMapping("/delete/{id}")
    public String deleteTeacher(@PathVariable Long id) {
        service.delete(id);
        // Chuyển hướng về trang danh sách
        return "redirect:/teachers"; 
    }
}