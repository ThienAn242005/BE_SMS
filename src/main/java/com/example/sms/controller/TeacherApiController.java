package com.example.sms.controller;

import com.example.sms.dto.AdvisorStudentDTO;
import com.example.sms.dto.ScheduleResponse;
import com.example.sms.dto.StudentGradeDTO;
import com.example.sms.enums.Role;
import com.example.sms.model.*;
import com.example.sms.repository.*;
import com.example.sms.services.*;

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
import java.util.stream.Collectors;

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
    private CourseService courseService;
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
    @Autowired
    private ClassRoomRepository classRoomRepository; // Thêm dòng này vào

    // --- QUẢN LÝ GIẢNG VIÊN ---

    @GetMapping("/all")
    public List<Teacher> getAllTeachers() {
        return teacherRepository.findAll();
    }

    // CHUYỂN SANG TEACHER CODE
    @GetMapping("/{teacherCode}")
    public ResponseEntity<Teacher> getTeacherById(@PathVariable String teacherCode) {
        return teacherRepository.findByTeacherCode(teacherCode)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // CHUYỂN SANG TEACHER CODE
    @GetMapping("/{teacherCode}/dashboard-stats")
    public ResponseEntity<?> getDashboardStats(@PathVariable String teacherCode) {
        // 1. Kiểm tra giảng viên tồn tại bằng Code
        Teacher teacher = teacherRepository.findByTeacherCode(teacherCode)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy GV với mã: " + teacherCode));

        Long teacherId = teacher.getId();

        // 2. Lấy số liệu tổng quát
        Long totalClasses = courseRepository.countByTeacherId(teacherId);
        Integer totalStudents = courseRepository.sumStudentsByTeacherId(teacherId);
        if (totalStudents == null)
            totalStudents = 0;

        // 3. Chuẩn bị dữ liệu biểu đồ và lịch dạy
        List<Course> courses = courseRepository.findByTeacherId(teacherId);

        // Map dữ liệu cho biểu đồ
        List<java.util.Map<String, Object>> chartData = courses.stream().map(c -> {
            java.util.Map<String, Object> item = new java.util.HashMap<>();
            item.put("courseCode", c.getSectionCode());
            item.put("enrolled", c.getCurrentEnrolled());
            return item;
        }).collect(Collectors.toList());

        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("totalClasses", totalClasses);
        response.put("totalStudents", totalStudents);
        response.put("chartData", chartData);
        response.put("upcomingClasses", courses);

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

            grade.setMidTerm(parseDouble(item.get("midTerm")));
            grade.setFinalTerm(parseDouble(item.get("finalTerm")));
            grade.setAssignment(parseDouble(item.get("assignment")));

            double total = (grade.getAssignment() * 0.2) + (grade.getMidTerm() * 0.3) + (grade.getFinalTerm() * 0.5);
            grade.setScore(Math.round(total * 10.0) / 10.0);
            grade.setGradeLetter(calculateGradeLetter(grade.getScore()));

            gradeRepository.save(grade);
        }
        return ResponseEntity.ok("Đã lưu bảng điểm thành công");
    }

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
        long count = teacherRepository.count() + 1;
        String autoCode = "GV" + String.format("%03d", count);
        teacher.setTeacherCode(autoCode);

        if (teacher.getBirthday() != null) {
            teacher.setAge(Period.between(teacher.getBirthday(), LocalDate.now()).getYears());
        }

        User newUser = new User();
        newUser.setUsername(autoCode);
        newUser.setEmail(teacher.getEmail());
        newUser.setFullName(teacher.getFullName());
        newUser.setRole(Role.ACCOUNTANT);
        newUser.setEnabled(true);

        String rawPassword = (teacher.getBirthday() != null)
                ? teacher.getBirthday().format(DateTimeFormatter.ofPattern("ddMMyyyy"))
                : "123456";
        newUser.setPassword(passwordEncoder.encode(rawPassword));

        User savedUser = userRepository.save(newUser);
        teacher.setUser(savedUser);

        return teacherRepository.save(teacher);
    }

    @GetMapping("/course/{courseId}/students")
    public ResponseEntity<List<StudentGradeDTO>> getCourseStudents(@PathVariable Long courseId) {
        List<StudentGradeDTO> students = studentRepository.findStudentsByCourseId(courseId);
        return ResponseEntity.ok(students);
    }

    // CHUYỂN SANG TEACHER CODE
    @PutMapping("/update/{teacherCode}")
    @Transactional
    public ResponseEntity<Teacher> updateTeacher(@PathVariable String teacherCode, @RequestBody Teacher details) {
        return teacherRepository.findByTeacherCode(teacherCode).map(teacher -> {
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

    // CHUYỂN SANG TEACHER CODE
    @DeleteMapping("/delete/{teacherCode}")
    @Transactional
    public ResponseEntity<Void> deleteTeacher(@PathVariable String teacherCode) {
        return teacherRepository.findByTeacherCode(teacherCode).map(teacher -> {
            teacherRepository.delete(teacher);
            return ResponseEntity.ok().<Void>build();
        }).orElse(ResponseEntity.notFound().build());
    }

    // CHUYỂN SANG TEACHER CODE
    @GetMapping("/schedule/{teacherCode}")
    public ResponseEntity<List<ScheduleResponse>> getSchedule(@PathVariable String teacherCode) {
        Teacher teacher = teacherRepository.findByTeacherCode(teacherCode)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy GV"));

        List<ScheduleResponse> schedule = stService.getTeacherSchedule(teacher.getId());
        return ResponseEntity.ok(schedule);
    }

    @GetMapping("/advisor/class/{classId}")
    public ResponseEntity<List<AdvisorStudentDTO>> getAdvisorClass(@PathVariable Long classId) {
        return ResponseEntity.ok(teacherService.getStudentsByClass(classId));
    }

    @GetMapping("/{teacherCode}/advisor-class")
    public ResponseEntity<?> getAdvisorClassByTeacher(@PathVariable String teacherCode) {
        Teacher teacher = teacherRepository.findByTeacherCode(teacherCode)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy GV"));

        // Giả sử trong Model Teacher bạn có quan hệ với ClassRoom (ví dụ: chủ nhiệm lớp
        // nào)
        // Hoặc bạn tìm trong bảng ClassRoom nơi advisor_id = teacher.id
        ClassRoom classRoom = classRoomRepository.findByAdvisorId(teacher.getId())
                .orElseThrow(() -> new RuntimeException("Giảng viên không chủ nhiệm lớp nào"));

        return ResponseEntity.ok(classRoom);
    }

    @GetMapping("/available-slots/{scheduleId}")
    public ResponseEntity<List<Map<String, Object>>> getAvailableSlots(@PathVariable Long scheduleId) {
        return ResponseEntity.ok(service.findAvailableSlots(scheduleId));
    }

    @PostMapping("/postpone-reschedule")
    public ResponseEntity<?> handleTeacherReschedule(
            @RequestParam Long scheduleId,
            @RequestParam String newDate,
            @RequestParam Integer newStartP,
            @RequestParam Long newRoomId) {

        try {
            java.time.LocalDate date = java.time.LocalDate.parse(newDate);
            Schedule newSchedule = service.postponeAndFindReplacement(scheduleId, date, newStartP, newRoomId);
            return ResponseEntity.ok(newSchedule);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Không thể bù tiết: " + e.getMessage());
        }
    }
}