package com.example.sms.controller;

import com.example.sms.dto.PasswordDTO;
import com.example.sms.dto.StudentProfileDTO;
import com.example.sms.enums.Role;
import com.example.sms.model.*;
import com.example.sms.repository.DepartmentRepository;
import com.example.sms.repository.StudentRepository;
import com.example.sms.repository.UserRepository;
import com.example.sms.security.JwtUtil;
import com.example.sms.services.StudentPerformanceService;
import com.example.sms.services.StudentService;
import com.example.sms.mapper.StudentMapper;
import org.springframework.security.core.Authentication;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/students")
public class StudentApiController {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private DepartmentRepository departmentRepository;
    
    @Autowired
    private StudentService studentService;
    
    @Autowired
    private StudentPerformanceService performanceService;
    
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @GetMapping("/me")
    @Transactional(readOnly = true)
    public ResponseEntity<?> getCurrentStudent(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            String username = JwtUtil.parseToken(token).getSubject();

            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("Người dùng không tồn tại"));

            Student student = studentService.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Hồ sơ sinh viên không tồn tại"));

            return ResponseEntity.ok(StudentMapper.toDTO(student, user));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Lỗi xác thực: " + e.getMessage());
        }
    }
    @GetMapping("/code/{studentCode}")
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<?> getStudentByCodeForAdmin(@PathVariable String studentCode) {
    return studentRepository.findByStudentCode(studentCode)
            .map(s -> ResponseEntity.ok(StudentMapper.toDTO(s, s.getUser())))
            .orElse(ResponseEntity.notFound().build());
}
      @GetMapping("/{studentCode}/curriculum")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<?> getStudentCurriculum(@PathVariable String studentCode) {
        try {
            // Giả sử logic xử lý nhóm môn học theo học kỳ nằm trong StudentService
            // Trả về Map<String, List<SubjectDTO>>
            return ResponseEntity.ok(studentService.getCurriculumByStudentCode(studentCode));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Không thể tải chương trình học: " + e.getMessage());
        }
    }
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<StudentProfileDTO>> getAllStudents() {
        return ResponseEntity.ok(studentService.getAll().stream()
                .map(s -> StudentMapper.toDTO(s, s.getUser()))
                .collect(Collectors.toList()));
    }

    @PostMapping("/add")
    @Transactional
    public ResponseEntity<?> createStudent(@RequestBody Map<String, Object> payload) {
        try {
            String phone = (String) payload.get("phone");
            String email = (String) payload.get("email");
            String fullName = (String) payload.get("fullName");
            String deptName = (String) payload.get("department");

            if (phone == null || !phone.matches("\\d{10}")) {
                return ResponseEntity.badRequest().body(Map.of("message", "Số điện thoại 10 chữ số không hợp lệ!"));
            }

            if (email == null || email.isEmpty() || fullName == null || fullName.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Email và Họ tên là bắt buộc!"));
            }

            if (userRepository.existsByEmail(email)) {
                return ResponseEntity.badRequest().body(Map.of("message", "Email này đã tồn tại!"));
            }

            Student student = new Student();
            student.setFullName(fullName);
            
            StudentProfile profile = new StudentProfile();
            profile.setEmail(email);
            profile.setPhone(phone);
            
            if (payload.get("birthday") != null && !payload.get("birthday").toString().isEmpty()) {
                LocalDate bday = LocalDate.parse(payload.get("birthday").toString());
                profile.setBirthday(bday);
            }
            student.setProfile(profile);

            StudentAcademic academic = new StudentAcademic();
            academic.setAcademicStatus("NORMAL");
            academic.setGpa(0.0);
            academic.setDebt(false);
            student.setAcademic(academic);

            Department dept = departmentRepository.findByName(deptName)
                    .orElseThrow(() -> new RuntimeException("Khoa '" + deptName + "' không tồn tại!"));
            student.setDepartment(dept);

            String autoCode = "SV" + String.format("%03d", studentRepository.count() + 1);
            student.setStudentCode(autoCode);

            User newUser = new User();
            newUser.setUsername(autoCode);
            newUser.setEmail(email);
            newUser.setFullName(fullName);
            newUser.setRole(Role.STUDENT);
            newUser.setEnabled(true);
            
            String rawPass = (profile.getBirthday() != null) 
                ? profile.getBirthday().format(DateTimeFormatter.ofPattern("ddMMyyyy")) 
                : "123456";
            newUser.setPassword(passwordEncoder.encode(rawPass));

            student.setUser(userRepository.save(newUser));
            return ResponseEntity.ok(studentRepository.save(student));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", "Lỗi: " + e.getMessage()));
        }
    }

    @GetMapping("/{studentId}/performance-summary")
    public ResponseEntity<?> getPerformanceSummary(@PathVariable Long studentId) {
        return ResponseEntity.ok(performanceService.getPerformanceSummary(studentId));
    }

    @PostMapping("/change-password")
public ResponseEntity<?> changePassword(@RequestBody PasswordDTO passwordDTO) {

    Authentication auth =
            SecurityContextHolder.getContext().getAuthentication();

    if (auth == null || !auth.isAuthenticated()
            || auth instanceof AnonymousAuthenticationToken) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body("Bạn chưa đăng nhập");
    }

    String username = auth.getName();

    if (studentService.updatePassword(username, passwordDTO)) {
        return ResponseEntity.ok("Đổi mật khẩu thành công!");
    }

    return ResponseEntity
            .badRequest()
            .body("Mật khẩu cũ không chính xác!");
}


    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
        studentService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Xóa sinh viên thành công"));
    }
}