package com.example.sms.controller;

import java.util.Optional;
import org.springframework.stereotype.Controller; 
import org.springframework.ui.Model; 
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.transaction.annotation.Transactional;

import com.example.sms.model.Department;
import com.example.sms.services.DepartmentService;

@Controller
@RequestMapping("/departments")
public class DepartmentController {

    private final DepartmentService service;

    public DepartmentController(DepartmentService service) { 
        this.service = service; 
    }

    @Transactional(readOnly = true) 
    @GetMapping
    public String listDepartments(Model model) {
        model.addAttribute("departments", service.getAll()); 
        return "departments/list"; 
    }

    @GetMapping("/create")
    public String createDepartmentForm(Model model) {
        model.addAttribute("department", new Department());
        return "departments/form";
    }

    @GetMapping("/edit/{id}")
    public String editDepartmentForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Department> departmentOpt = service.getById(id);
        
        if (departmentOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Department not found.");
            return "redirect:/departments";
        }
        
        model.addAttribute("department", departmentOpt.get());
        return "departments/form"; 
    }

    @PostMapping("/save")
    public String saveDepartment(@ModelAttribute Department department, RedirectAttributes redirectAttributes) {
        try {
            service.save(department); 
            redirectAttributes.addFlashAttribute("successMessage", "Department saved successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error saving department: Name must be unique.");
            return "redirect:/departments/create"; // Nếu lỗi, chuyển hướng về trang tạo mới (hoặc chỉnh sửa)
        }
       
        return "redirect:/departments"; 
    }

    @GetMapping("/delete/{id}") 
    public String deleteDepartment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            service.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Department deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cannot delete department because it still has associated Students or Teachers.");
        }
        return "redirect:/departments";
    }
}