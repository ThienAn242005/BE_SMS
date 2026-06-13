package com.example.sms.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.example.sms.model.Enrollment;
import com.example.sms.services.EnrollmentService;
import com.example.sms.services.StudentService; 
import com.example.sms.services.CourseService; 

@Controller 
@RequestMapping("/enrollments")
@PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
public class EnrollmentController {

    private final EnrollmentService service;
    private final StudentService studentService;
    private final CourseService courseService;

    public EnrollmentController(EnrollmentService service, StudentService studentService, CourseService courseService) { 
        this.service = service; 
        this.studentService = studentService;
        this.courseService = courseService;
    }

    // FIX: Thêm @ResponseBody để React có thể nhận được dữ liệu JSON
    @GetMapping("/student/{studentId}")
    @ResponseBody 
    public List<Enrollment> getByStudent(@PathVariable Long studentId) {
        // Gọi hàm từ service (đảm bảo hàm này đã được viết trong EnrollmentService)
        return service.getByStudentId(studentId); 
    }

    // API phục vụ cho bảng Enrollment Management (Nếu React cần lấy toàn bộ)
    @GetMapping("/api/all")
    @ResponseBody
    public List<Enrollment> getAllApi() {
        return service.getAll();
    }

    // --- CÁC HÀM QUẢN LÝ GIAO DIỆN (THYMELEAF) GIỮ NGUYÊN ---
    @GetMapping
    public String listEnrollments(Model model) {
        model.addAttribute("enrollments", service.getAll());
        return "enrollment/list"; 
    }

    @GetMapping("/create")
    public String createEnrollmentForm(Model model) {
        model.addAttribute("enrollment", new Enrollment());
        model.addAttribute("students", studentService.getAll());
        model.addAttribute("courses", courseService.getAll());
        return "enrollment/form";
    }

    @PostMapping("/save")
    public String saveEnrollment(@ModelAttribute Enrollment enrollment, RedirectAttributes redirectAttributes) {
        service.save(enrollment); 
        redirectAttributes.addFlashAttribute("successMessage", "Enrollment saved successfully!");
        return "redirect:/enrollments"; 
    }

    @GetMapping("/delete/{id}") 
    public String deleteEnrollment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        service.delete(id);
        return "redirect:/enrollments";
    }
    // ======================================================================
    // 3. EDIT FORM
    // ======================================================================
   @GetMapping("/edit/{id}")
    public String editEnrollmentForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        // Đổi getById thành findById nếu bạn dùng JpaRepository mặc định
        Optional<Enrollment> enrollmentOpt = service.findById(id);
        
        if (enrollmentOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy bản ghi đăng ký.");
            return "redirect:/enrollments";
        }
        
        model.addAttribute("enrollment", enrollmentOpt.get());
        model.addAttribute("students", studentService.getAll());
        model.addAttribute("courses", courseService.getAll());

        return "enrollment/form"; 
    }
}