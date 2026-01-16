package com.example.sms.controller;

import java.time.DayOfWeek; // Cần import DayOfWeek để truyền vào form
import java.util.Optional;
import org.springframework.stereotype.Controller; // ĐỔI SANG @Controller
import org.springframework.ui.Model; 
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.sms.model.Schedule;
import com.example.sms.model.Course; 
import com.example.sms.model.Teacher; 
import com.example.sms.services.ScheduleService;
// Giả định có các Service sau:
import com.example.sms.services.CourseService; 
import com.example.sms.services.TeacherService; 


@Controller
@RequestMapping("/schedules") // Controller riêng biệt cho View
public class ScheduleViewController {

    private final ScheduleService service;
    private final CourseService courseService;   
    private final TeacherService teacherService;   

    // Constructor Injection
    public ScheduleViewController(ScheduleService service, CourseService courseService, TeacherService teacherService) { 
        this.service = service; 
        this.courseService = courseService;
        this.teacherService = teacherService;
    }

    // ======================================================================
    // 1. READ (LIST ALL)
    // URL: GET /schedules
    // View: src/main/resources/templates/schedule/list.html
    // ======================================================================
    @GetMapping
    public String listSchedules(Model model) {
        model.addAttribute("schedules", service.getAll()); 
        return "schedules/list"; 
    }

    // ======================================================================
    // 2. CREATE FORM
    // URL: GET /schedules/create
    // View: src/main/resources/templates/schedule/form.html
    // ======================================================================
    @GetMapping("/create")
    public String createScheduleForm(Model model) {
        model.addAttribute("schedule", new Schedule());
        
        // BỔ SUNG: Truyền các danh sách cho Form Select Box
        model.addAttribute("courses", courseService.getAll());
        model.addAttribute("teachers", teacherService.getAll());
        // Truyền các giá trị Enum DayOfWeek
        model.addAttribute("days", DayOfWeek.values()); 
        
        return "schedules/form";
    }

    // ======================================================================
    // 3. EDIT FORM
    // URL: GET /schedules/edit/{id}
    // View: src/main/resources/templates/schedule/form.html
    // ======================================================================
    @GetMapping("/edit/{id}")
    public String editScheduleForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Schedule> scheduleOpt = service.getById(id);
        
        if (scheduleOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Schedule not found.");
            return "redirect:/schedules";
        }
        
        model.addAttribute("schedule", scheduleOpt.get());
        
        // BỔ SUNG: Truyền các danh sách cho Form Select Box
        model.addAttribute("courses", courseService.getAll());
        model.addAttribute("teachers", teacherService.getAll());
        model.addAttribute("days", DayOfWeek.values()); 

        return "schedules/form"; 
    }

    // ======================================================================
    // 4. SAVE (POST/PUT - Create/Update)
    // URL: POST /schedules/save
    // ======================================================================
    @PostMapping("/save")
    public String saveSchedule(@ModelAttribute Schedule schedule, RedirectAttributes redirectAttributes) {
        service.save(schedule); 
        redirectAttributes.addFlashAttribute("successMessage", "Schedule saved successfully!");
        return "redirect:/schedules"; 
    }

    // ======================================================================
    // 5. DELETE
    // URL: GET /schedules/delete/{id}
    // ======================================================================
    @GetMapping("/delete/{id}") 
    public String deleteSchedule(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            service.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Schedule deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting schedule.");
        }
        return "redirect:/schedules";
    }
}