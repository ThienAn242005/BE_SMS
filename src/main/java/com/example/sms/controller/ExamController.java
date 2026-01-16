package com.example.sms.controller;

import com.example.sms.model.Exam;
import com.example.sms.services.ExamService;
import com.example.sms.services.CourseService;
import com.example.sms.services.TeacherService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;


import java.util.Optional;

@Controller
@RequestMapping("/exams")
public class ExamController {

    private final ExamService examService;
    private final CourseService courseService;
    private final TeacherService teacherService;

    public ExamController(ExamService examService, CourseService courseService, TeacherService teacherService) {
        this.examService = examService;
        this.courseService = courseService;
        this.teacherService = teacherService;
    }

    // ----------------------------
    // 1. LIST ALL EXAMS
    // ----------------------------
    @GetMapping
    public String listExams(Model model) {
        model.addAttribute("exams", examService.getAll());
        return "exams/list"; // templates/exams/list.html
    }

    // ----------------------------
    // 2. CREATE FORM
    // ----------------------------
    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("exam", new Exam());
        model.addAttribute("courses", courseService.getAll());
        model.addAttribute("teachers", teacherService.getAll());
        return "exams/form"; // templates/exams/form.html
    }

    // ----------------------------
    // 3. EDIT FORM
    // ----------------------------
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Optional<Exam> optionalExam = examService.getById(id);
        if (optionalExam.isPresent()) {
            model.addAttribute("exam", optionalExam.get());
            model.addAttribute("courses", courseService.getAll());
            model.addAttribute("teachers", teacherService.getAll());
            return "exams/form";
        } else {
            return "redirect:/exams";
        }
    }

    // ----------------------------
    // 4. SAVE/UPDATE EXAM
    // ----------------------------
    @PostMapping("/save")
    public String saveExam(@ModelAttribute Exam exam) {
        examService.save(exam);
        return "redirect:/exams";
    }

    // ----------------------------
    // 5. DELETE EXAM
    // ----------------------------
    @GetMapping("/delete/{id}")
    public String deleteExam(@PathVariable Long id) {
        examService.delete(id);
        return "redirect:/exams";
    }
}
