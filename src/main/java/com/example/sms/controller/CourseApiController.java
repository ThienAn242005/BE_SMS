package com.example.sms.controller;

import com.example.sms.model.Course;
import com.example.sms.model.Enrollment;
import com.example.sms.model.Student;
import com.example.sms.model.Subject;
import com.example.sms.services.CourseService;
import com.example.sms.services.EnrollmentService;
import com.example.sms.services.StudentService;
import com.example.sms.services.SubjectService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/courses")
@PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
public class CourseApiController {

    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final StudentService studentService;
    @Autowired private SubjectService subjectService;
    public CourseApiController(CourseService courseService, EnrollmentService enrollmentService, StudentService studentService) {
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
        this.studentService = studentService;
    }

    // 1. Lấy tất cả danh sách môn học
    @GetMapping
    public ResponseEntity<List<Course>> getAllCourses() {
        List<Course> courses = courseService.getAll();
        return courses.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(courses);
    }
     @GetMapping("/teacher/code/{teacherCode}")
public ResponseEntity<List<Course>> getCoursesByTeacherCode(@PathVariable String teacherCode) {
    return ResponseEntity.ok(courseService.getCoursesByTeacherCode(teacherCode));
}
    // 2. Hàm POST để đăng ký học phần
    // Nhận JSON: { "studentId": 10, "courseId": 1 }
    @PostMapping("/enroll")
    public ResponseEntity<?> enrollCourse(@RequestBody Map<String, Long> payload) {
        Long studentId = payload.get("studentId");
        Long courseId = payload.get("courseId");

        try {   
            // Kiểm tra xem môn học và sinh viên có tồn tại không
            Course course = courseService.getById(courseId).orElseThrow(() -> new Exception("Môn học không tồn tại"));
            Student student = studentService.getById(studentId).orElseThrow(() -> new Exception("Sinh viên không tồn tại"));

            // Tạo bản ghi Enrollment mới
            Enrollment enrollment = new Enrollment();
            enrollment.setStudent(student);
            enrollment.setCourse(course);
            enrollment.setRegistrationDate(LocalDate.now());
            enrollment.setApproved(false); // Mặc định chờ duyệt để chuẩn HCMUS

            Enrollment saved = enrollmentService.save(enrollment);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    // Thêm @ResponseBody và @DeleteMapping để React gọi được
@DeleteMapping("/enroll/{id}")
@ResponseBody
public ResponseEntity<?> deleteEnrollmentForReact(@PathVariable Long id) {
    return enrollmentService.findById(id).map(enrollment -> {
        // KIỂM TRA LOGIC: Chỉ cho hủy nếu CHƯA phê duyệt
        if (enrollment.isApproved()) {
            return ResponseEntity.badRequest().body("Môn học đã được phê duyệt, không thể tự hủy!");
        }
        enrollmentService.delete(id);
        return ResponseEntity.ok().build();
    }).orElse(ResponseEntity.notFound().build());
}
// Trong CourseApiController.java

@PostMapping
public Course create(@RequestBody Course course) {
    return courseService.save(course);
}
@PutMapping("/{id}")
public ResponseEntity<Course> updateCourse(@PathVariable Long id, @RequestBody Course details) {
    return courseService.getById(id).map(course -> {
        course.setSectionCode(details.getSectionCode());
        course.setMaxCapacity(details.getMaxCapacity());
        course.setStartDate(details.getStartDate());
        course.setEndDate(details.getEndDate());
        
        // Cập nhật các mối quan hệ (FK)
        course.setSubject(details.getSubject());
        course.setSemester(details.getSemester());
        course.setTeacher(details.getTeacher());
        
        return ResponseEntity.ok(courseService.save(course));
    }).orElse(ResponseEntity.notFound().build());
}
@GetMapping("/all")
// Sửa List<Student> thành List<Subject> ở đây
public ResponseEntity<List<Subject>> getAllSubjects() {
    // Đảm bảo subjectService.getAll() cũng trả về List<Subject>
    List<Subject> subjects = subjectService.getAll(); 
    return ResponseEntity.ok(subjects);
}

@DeleteMapping("/{id}")
public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
    courseService.delete(id);
    return ResponseEntity.ok().build();
}
}