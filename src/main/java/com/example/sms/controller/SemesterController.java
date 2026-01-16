package com.example.sms.controller;

import java.util.Optional;

import org.springframework.stereotype.Controller; // SỬA: Dùng @Controller để trả về View
import org.springframework.ui.Model; // Dùng để truyền dữ liệu sang View
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes; // Dùng cho thông báo/redirect

import com.example.sms.model.Semester;
import com.example.sms.services.SemesterService;

@Controller // Đã sửa từ @RestController
@RequestMapping("/semesters") // Đã bỏ /api
public class SemesterController {

    private final SemesterService service;

    public SemesterController(SemesterService service) { 
        this.service = service; 
    }

    // ======================================================================
    // 1. READ (LIST ALL)
    // URL: GET /semesters
    // View: src/main/resources/templates/semester/list.html
    // ======================================================================
    @GetMapping
    public String listSemesters(Model model) {
        // Truyền danh sách Semester sang View
        model.addAttribute("semesters", service.getAll());
        // Trả về tên View (sẽ được tìm trong templates/semester/list.html)
        return "semesters/list"; 
    }

    // ======================================================================
    // 2. CREATE FORM
    // URL: GET /semesters/create
    // View: src/main/resources/templates/semester/form.html
    // ======================================================================
    @GetMapping("/create")
    public String createSemesterForm(Model model) {
        model.addAttribute("semester", new Semester());
        // Trả về tên View (sẽ được tìm trong templates/semester/form.html)
        return "semesters/form";
    }

    // ======================================================================
    // 3. EDIT FORM
    // URL: GET /semesters/edit/{id}
    // View: src/main/resources/templates/semester/form.html
    // ======================================================================
    @GetMapping("/edit/{id}")
    public String editSemesterForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Semester> semesterOpt = service.getById(id);
        
        if (semesterOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Semester not found.");
            return "redirect:/semesters";
        }
        
        model.addAttribute("semester", semesterOpt.get());
        return "semesters/form"; 
    }

    // ======================================================================
    // 4. SAVE (POST/PUT - Create/Update)
    // URL: POST /semesters/save
    // ======================================================================
    @PostMapping("/save")
    public String saveSemester(@ModelAttribute Semester semester, RedirectAttributes redirectAttributes) {
        service.save(semester); 
        redirectAttributes.addFlashAttribute("successMessage", "Semester saved successfully!");
        // Chuyển hướng về trang danh sách
        return "redirect:/semesters"; 
    }

    // ======================================================================
    // 5. DELETE
    // URL: GET /semesters/delete/{id}
    // ======================================================================
    @GetMapping("/delete/{id}") 
    public String deleteSemester(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            service.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Semester deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting semester.");
        }
        return "redirect:/semesters";
    }
}