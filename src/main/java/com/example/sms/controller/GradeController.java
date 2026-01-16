package com.example.sms.controller;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model; 
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.sms.model.Grade;
import com.example.sms.services.GradeService;
import com.example.sms.services.StudentService;
import com.example.sms.services.CourseService; 


@Controller
@RequestMapping("/grades")
public class GradeController {

    private final GradeService service;
    private final StudentService studentService; 
    private final CourseService courseService; 

    public GradeController(GradeService service, StudentService studentService, CourseService courseService) { 
        this.service = service; 
        this.studentService = studentService;
        this.courseService = courseService;
    }

    @GetMapping
    public String listGrades(Model model) {
        model.addAttribute("grades", service.getAll()); 
        return "grades/list"; 
    }

    @GetMapping("/create")
    public String createGradeForm(Model model) {
        model.addAttribute("grade", new Grade());
        model.addAttribute("students", studentService.getAll());
        model.addAttribute("courses", courseService.getAll());
        return "grades/form";
    }

    @GetMapping("/edit/{id}")
    public String editGradeForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Grade> gradeOpt = service.getById(id);
        
        if (gradeOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Grade record not found.");
            return "redirect:/grades";
        }
        
        model.addAttribute("grade", gradeOpt.get());
        model.addAttribute("students", studentService.getAll());
        model.addAttribute("courses", courseService.getAll());

        return "grades/form"; 
    }

    @PostMapping("/save")
    public String saveGrade(@ModelAttribute Grade grade, RedirectAttributes redirectAttributes) {
        service.save(grade); 
        redirectAttributes.addFlashAttribute("successMessage", "Grade saved successfully!");
        return "redirect:/grades"; 
    }

    @GetMapping("/delete/{id}") 
    public String deleteGrade(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            service.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Grade deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting grade.");
        }
        return "redirect:/grades";
    }
}