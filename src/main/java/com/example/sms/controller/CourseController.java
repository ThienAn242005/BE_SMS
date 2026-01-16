package com.example.sms.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller; // ĐỔI TỪ @RestController sang @Controller
import org.springframework.ui.Model; // Dùng để truyền dữ liệu sang View
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes; // Dùng cho thông báo/redirect

import com.example.sms.model.Course;
import com.example.sms.model.Enrollment;
import com.example.sms.model.Student;
import com.example.sms.services.CourseService;
import com.example.sms.services.StudentService;
// Giả định có các Service sau:
import com.example.sms.services.TeacherService; 
import com.example.sms.services.SemesterService; 


@Controller // SỬA: Dùng @Controller để trả về View
@RequestMapping("/courses") // SỬA: Xóa /api nếu không cần
public class CourseController {

    private final CourseService courseService;
    private final StudentService studentService;
    private final TeacherService teacherService;   // BỔ SUNG
    private final SemesterService semesterService; // BỔ SUNG

    public CourseController(CourseService courseService, StudentService studentService, 
                            TeacherService teacherService, SemesterService semesterService) { 
        this.courseService = courseService; 
        this.studentService = studentService;
        this.teacherService = teacherService;
        this.semesterService = semesterService;
    }

    // ======================================================================
    // 1. READ (LIST ALL)
    // ======================================================================
   

    @GetMapping
    public String listCourses(Model model) {
        // Truyền danh sách Course sang View
        model.addAttribute("courses", courseService.getAll());
        // Trả về tên View (ví dụ: src/main/resources/templates/courses/list.html)
        return "courses/list"; 
    }

    // ======================================================================
    // 2. CREATE FORM
    // ======================================================================
    @GetMapping("/create")
    public String createCourseForm(Model model) {
        model.addAttribute("course", new Course());
        // Bổ sung danh sách giáo viên và học kỳ cho các thẻ <select> trong form
        model.addAttribute("teachers", teacherService.getAll());
        model.addAttribute("semesters", semesterService.getAll());
        // Trả về tên View (ví dụ: src/main/resources/templates/courses/form.html)
        return "courses/form";
    }

    // ======================================================================
    // 3. EDIT FORM
    // ======================================================================
    @GetMapping("/edit/{id}")
    public String editCourseForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Course> courseOpt = courseService.getById(id);
        
        if (courseOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Course not found.");
            return "redirect:/courses";
        }
        
        model.addAttribute("course", courseOpt.get());
        // Bổ sung danh sách giáo viên và học kỳ cho các thẻ <select> trong form
        model.addAttribute("teachers", teacherService.getAll());
        model.addAttribute("semesters", semesterService.getAll());

        // Trả về View sử dụng lại form.html
        return "courses/form"; 
    }

    // ======================================================================
    // 4. SAVE (POST/PUT - Create/Update)
    // ======================================================================
    @PostMapping("/save")
    public String saveCourse(@ModelAttribute Course course, RedirectAttributes redirectAttributes) {
        // Kiểm tra logic update hay create trong Service, hoặc dựa vào ID có sẵn
        courseService.save(course); 
        redirectAttributes.addFlashAttribute("successMessage", "Course saved successfully!");
        // Chuyển hướng về trang danh sách
        return "redirect:/courses"; 
    }

    // ======================================================================
    // 5. DELETE
    // ======================================================================
    @GetMapping("/delete/{id}") // Dùng GET cho đơn giản, POST là an toàn hơn
    public String deleteCourse(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            courseService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Course deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting course.");
        }
        return "redirect:/courses";
    }
    
    // ======================================================================
    // API endpoint (Giữ lại logic API nếu cần thiết, nhưng nên tách ra)
    // Nếu bạn muốn giữ lại API, nên chuyển nó sang CourseRestController riêng.
    // Tạm thời loại bỏ các API endpoint cũ để Controller tập trung vào View.
    // ======================================================================
    
    // Giữ lại endpoint đặc biệt này nếu nó cần thiết cho chức năng sinh viên.
    // NẾU BẠN TẮT BẢO MẬT JWT, BẠN PHẢI SỬ DỤNG STUDENT ID CÓ THẬT
    @GetMapping("/students/{studentId}/list")
    public String getCoursesByStudent(@PathVariable Long studentId, Model model) {
        Optional<Student> studentOpt = studentService.getById(studentId);
        
        if (studentOpt.isEmpty()) {
            model.addAttribute("errorMessage", "Student not found.");
            return "errorPage"; // Trả về trang báo lỗi
        }

        List<Course> courses = studentOpt.get().getEnrollments()
                                         .stream()
                                         .map(Enrollment::getCourse)
                                         .toList();
        
        model.addAttribute("studentName", studentOpt.get().getFullName());
        model.addAttribute("courses", courses);
        return "students/course_list"; // View hiển thị danh sách khóa học của sinh viên
    }
}