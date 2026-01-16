package com.example.sms.controller;

import com.example.sms.dto.AdvisorStudentDTO;
import com.example.sms.dto.MaterialRequest;
import com.example.sms.dto.ScheduleResponse;
import com.example.sms.dto.StudentGradeDTO;
import com.example.sms.enums.Role;
import com.example.sms.model.Course;
import com.example.sms.model.Enrollment;
import com.example.sms.model.Grade;
import com.example.sms.model.Material;
import com.example.sms.model.Schedule;
import com.example.sms.model.Student;
import com.example.sms.model.Teacher;
import com.example.sms.model.User;
import com.example.sms.repository.CourseRepository;
import com.example.sms.repository.EnrollmentRepository;
import com.example.sms.repository.GradeRepository;
import com.example.sms.repository.MaterialRepository;
import com.example.sms.repository.StudentRepository;
import com.example.sms.repository.TeacherRepository;
import com.example.sms.repository.UserRepository;
import com.example.sms.services.CourseService;
import com.example.sms.services.MaterialService;
import com.example.sms.services.STService;
import com.example.sms.services.ScheduleService;
import com.example.sms.services.TeacherService;

import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/teachers")
public class TeacherApiController {

    @Autowired
    private TeacherRepository teacherRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private CourseService courseService; // Thêm vào đây
    @Autowired
    private CourseRepository courseRepository;
    @Autowired
    private GradeRepository gradeRepository;
    @Autowired
    private EnrollmentRepository enrollmentRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private MaterialRepository materialRepository;
    @Autowired
    private TeacherService teacherService;
    @Autowired
    private STService stService;
    @Autowired
    private ScheduleService service;

    // --- QUẢN LÝ GIẢNG VIÊN ---

    @GetMapping("/all")
    public List<Teacher> getAllTeachers() {
        return teacherRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Teacher> getTeacherById(@PathVariable Long id) {
        return teacherRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{teacherId}/dashboard-stats")
    public ResponseEntity<?> getDashboardStats(@PathVariable Long teacherId) {
        // 1. Kiểm tra giảng viên tồn tại
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy GV"));

        // 2. Lấy số liệu tổng quát
        Long totalClasses = courseRepository.countByTeacherId(teacherId);
        Integer totalStudents = courseRepository.sumStudentsByTeacherId(teacherId);
        if (totalStudents == null)
            totalStudents = 0;

        // 3. Chuẩn bị dữ liệu biểu đồ và lịch dạy
        List<Course> courses = courseRepository.findByTeacherId(teacherId);

        // Map dữ liệu cho biểu đồ (Lấy mã lớp và sĩ số hiện tại)
        List<java.util.Map<String, Object>> chartData = courses.stream().map(c -> {
            java.util.Map<String, Object> item = new java.util.HashMap<>();
            item.put("courseCode", c.getSectionCode()); // Ví dụ: CSC10001_L01
            item.put("enrolled", c.getCurrentEnrolled());
            return item;
        }).collect(java.util.stream.Collectors.toList());

        // Gom tất cả vào một Object để trả về
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("totalClasses", totalClasses);
        response.put("totalStudents", totalStudents);
        response.put("chartData", chartData);
        response.put("upcomingClasses", courses); // Trả về list để hiện lịch dạy

        return ResponseEntity.ok(response);
    }

    @PostMapping("/grading/save-multiple")
    @Transactional
    public ResponseEntity<?> saveMultipleGrades(@RequestBody List<Map<String, Object>> gradeData) {
        for (Map<String, Object> item : gradeData) {
            Object enIdObj = item.get("enrollmentId");
            if (enIdObj == null)
                continue;

            Long enId = Long.valueOf(enIdObj.toString());
            Grade grade = gradeRepository.findByEnrollment_Id(enId).orElse(new Grade());

            if (grade.getEnrollment() == null) {
                Enrollment en = enrollmentRepository.findById(enId)
                        .orElseThrow(() -> new RuntimeException("Không tìm thấy đăng ký id: " + enId));
                grade.setEnrollment(en);
                grade.setStudent(en.getStudent());
                grade.setCourse(en.getCourse());
            }

            // Nhận điểm từ Frontend
            grade.setMidTerm(parseDouble(item.get("midTerm")));
            grade.setFinalTerm(parseDouble(item.get("finalTerm")));
            grade.setAssignment(parseDouble(item.get("assignment")));

            // Tính toán (Giữ nguyên logic của bạn)
            double total = (grade.getAssignment() * 0.2) + (grade.getMidTerm() * 0.3) + (grade.getFinalTerm() * 0.5);
            grade.setScore(Math.round(total * 10.0) / 10.0);
            grade.setGradeLetter(calculateGradeLetter(grade.getScore()));

            gradeRepository.save(grade);
        }
        return ResponseEntity.ok("Đã lưu bảng điểm thành công");
    }

    // Hàm hỗ trợ parse double an toàn
    private Double parseDouble(Object obj) {
        return (obj == null || obj.toString().isEmpty()) ? 0.0 : Double.valueOf(obj.toString());
    }

    private String calculateGradeLetter(Double s) {
        if (s >= 8.5)
            return "A";
        if (s >= 7.0)
            return "B";
        if (s >= 5.5)
            return "C";
        if (s >= 4.0)
            return "D";
        return "F";
    }

    @PostMapping("/add")
    @Transactional
    public Teacher createTeacher(@RequestBody Teacher teacher) {
        // 1. Tự động tăng mã GV (Ví dụ: GV001, GV002)
        long count = teacherRepository.count() + 1;
        String autoCode = "GV" + String.format("%03d", count);
        teacher.setTeacherCode(autoCode);

        // 2. Tự động tính tuổi
        if (teacher.getBirthday() != null) {
            teacher.setAge(Period.between(teacher.getBirthday(), LocalDate.now()).getYears());
        }

        // 3. Tạo tài khoản User để đăng nhập
        User newUser = new User();
        newUser.setUsername(autoCode); // Username là mã GV (Ví dụ: GV001)
        newUser.setEmail(teacher.getEmail());
        newUser.setFullName(teacher.getFullName());
        newUser.setRole(Role.ACCOUNTANT);
        newUser.setEnabled(true);

        // Pass mặc định là ngày sinh ddMMyyyy
        String rawPassword = (teacher.getBirthday() != null)
                ? teacher.getBirthday().format(DateTimeFormatter.ofPattern("ddMMyyyy"))
                : "123456";
        newUser.setPassword(passwordEncoder.encode(rawPassword));

        User savedUser = userRepository.save(newUser);
        teacher.setUser(savedUser);

        return teacherRepository.save(teacher);
    }

    // --- QUẢN LÝ LỚP HỌC (DÀNH CHO GIÁO VIÊN) ---

    @GetMapping("/course/{courseId}/students")
    public ResponseEntity<List<StudentGradeDTO>> getCourseStudents(@PathVariable Long courseId) {
        // Gọi phương thức Repository đã tạo ở trên
        List<StudentGradeDTO> students = studentRepository.findStudentsByCourseId(courseId);
        return ResponseEntity.ok(students);
    }

    @PutMapping("/update/{id}")
    @Transactional
    public ResponseEntity<Teacher> updateTeacher(@PathVariable Long id, @RequestBody Teacher details) {
        return teacherRepository.findById(id).map(teacher -> {
            teacher.setFullName(details.getFullName());
            teacher.setEmail(details.getEmail());
            teacher.setPhone(details.getPhone());
            teacher.setAddress(details.getAddress());
            teacher.setBirthday(details.getBirthday());
            teacher.setDepartment(details.getDepartment());

            if (details.getBirthday() != null) {
                teacher.setAge(Period.between(details.getBirthday(), LocalDate.now()).getYears());
            }
            return ResponseEntity.ok(teacherRepository.save(teacher));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/delete/{id}")
    @Transactional
    public ResponseEntity<Void> deleteTeacher(@PathVariable Long id) {
        return teacherRepository.findById(id).map(teacher -> {
            teacherRepository.delete(teacher);
            return ResponseEntity.ok().<Void>build();
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/schedule/{teacherId}")
    public ResponseEntity<List<ScheduleResponse>> getSchedule(@PathVariable Long teacherId) {
        List<ScheduleResponse> schedule = stService.getTeacherSchedule(teacherId);
        return ResponseEntity.ok(schedule);
    }

    @GetMapping("/advisor/class/{classId}")
    public ResponseEntity<List<AdvisorStudentDTO>> getAdvisorClass(@PathVariable Long classId) {
        return ResponseEntity.ok(teacherService.getStudentsByClass(classId));
    }

    @GetMapping("/available-slots/{scheduleId}")
    public ResponseEntity<List<Map<String, Object>>> getAvailableSlots(@PathVariable Long scheduleId) {
        return ResponseEntity.ok(service.findAvailableSlots(scheduleId));
    }

    @PostMapping("/postpone-reschedule")
    public ResponseEntity<?> handleTeacherReschedule(
            @RequestParam Long scheduleId,
            @RequestParam String newDate, // Định dạng: YYYY-MM-DD
            @RequestParam Integer newStartP,
            @RequestParam Long newRoomId) {

        try {
            java.time.LocalDate date = java.time.LocalDate.parse(newDate);

            // Gọi hàm xử lý hoãn buổi cũ và tạo buổi bù mới
            Schedule newSchedule = service.postponeAndFindReplacement(scheduleId, date, newStartP, newRoomId);

            return ResponseEntity.ok(newSchedule);
        } catch (Exception e) {
            // Trả về lỗi nếu trùng lịch, trùng phòng hoặc rơi vào tuần 15
            return ResponseEntity.badRequest().body("Không thể bù tiết: " + e.getMessage());
        }
    }

}