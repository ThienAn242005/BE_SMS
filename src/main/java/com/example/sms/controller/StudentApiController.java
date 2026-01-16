package com.example.sms.controller;

import com.example.sms.dto.PasswordDTO;
import com.example.sms.dto.PerformanceSummaryDTO;
import com.example.sms.dto.StudentProfileDTO;
import com.example.sms.enums.Role;
import com.example.sms.model.Department;
import com.example.sms.model.Student;
import com.example.sms.model.User;
import com.example.sms.repository.DepartmentRepository;
import com.example.sms.repository.StudentRepository;
import com.example.sms.repository.UserRepository;
import com.example.sms.security.JwtUtil;
import com.example.sms.services.StudentPerformanceService;
import com.example.sms.services.StudentService;
import com.example.sms.mapper.StudentMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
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

    // 1. LẤY THÔNG TIN CÁ NHÂN (Cho người đang đăng nhập)
    @GetMapping("/me")
    @Transactional(readOnly = true)
    public ResponseEntity<?> getCurrentStudent(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            String username = JwtUtil.parseToken(token).getSubject();

            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));

            Student student = studentService.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Hồ sơ sinh viên không tồn tại"));

            return ResponseEntity.ok(StudentMapper.toDTO(student, user));
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Lỗi xác thực: " + e.getMessage());
        }
    }

    // 2. LẤY TẤT CẢ SINH VIÊN (Chỉ ADMIN)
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
        // 1. Lấy dữ liệu từ payload
        String phone = (String) payload.get("phone");
        String email = (String) payload.get("email");
        String fullName = (String) payload.get("fullName");
        String deptName = (String) payload.get("department");

        // 2. VALIDATE SĐT (Phải là 10 chữ số)
        if (phone == null || !phone.matches("\\d{10}")) {
            return ResponseEntity.badRequest().body(Map.of("message", "Số điện thoại không hợp lệ (phải có đúng 10 chữ số)!"));
        }

        // 3. Validate Email và Họ tên bắt buộc
        if (email == null || email.isEmpty() || fullName == null || fullName.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Email và Họ tên là bắt buộc!"));
        }

        // 4. Kiểm tra trùng lặp Email
        if (userRepository.existsByEmail(email)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Email này đã tồn tại trong hệ thống!"));
        }

        // 5. Khởi tạo đối tượng Student
        Student student = new Student();
        student.setFullName(fullName);
        student.setEmail(email);
        student.setPhone(phone);
        
        // Xử lý ngày sinh và tính tuổi
        if (payload.get("birthday") != null && !payload.get("birthday").toString().isEmpty()) {
            student.setBirthday(LocalDate.parse(payload.get("birthday").toString()));
            student.setAge(Period.between(student.getBirthday(), LocalDate.now()).getYears());
        }

        // 6. Validate và gán Department
        Department dept = departmentRepository.findByName(deptName)
                .orElseThrow(() -> new RuntimeException("Khoa '" + deptName + "' không tồn tại!"));
        student.setDepartment(dept);

        // 7. Sinh mã sinh viên tự động
        String autoCode = "SV" + String.format("%03d", studentRepository.count() + 1);
        student.setStudentCode(autoCode);

        // 8. Tạo tài khoản User tương ứng
        User newUser = new User();
        newUser.setUsername(autoCode);
        newUser.setEmail(email);
        newUser.setFullName(fullName);
        newUser.setRole(Role.ACCOUNTANT);
        newUser.setEnabled(true);
        
        // Mật khẩu mặc định theo ngày sinh hoặc 123456
        String rawPass = (student.getBirthday() != null) 
            ? student.getBirthday().format(DateTimeFormatter.ofPattern("ddMMyyyy")) 
            : "123456";
        newUser.setPassword(passwordEncoder.encode(rawPass));

        // 9. Lưu User và Student
        student.setUser(userRepository.save(newUser));
        return ResponseEntity.ok(studentRepository.save(student));

    } catch (Exception e) {
        // Trả về lỗi hệ thống nếu có (ví dụ lỗi parse ngày tháng)
        return ResponseEntity.badRequest().body(Map.of("message", "Lỗi: " + e.getMessage()));
    }
}

    // 4. XEM TÓM TẮT ĐIỂM (Validate: Chỉ xem được của mình)
    @GetMapping("/{studentId}/performance-summary")
    public ResponseEntity<?> getPerformanceSummary(@PathVariable Long studentId, Principal principal) {
        // User user = userRepository.findByUsername(principal.getName()).get();
        // Student currentStudent = studentService.findByUser(user).orElse(null);

        // if (currentStudent == null || !currentStudent.getId().equals(studentId)) {
        //     return ResponseEntity.status(403).body("Bạn không có quyền xem dữ liệu của sinh viên khác");
        // }

        return ResponseEntity.ok(performanceService.getPerformanceSummary(studentId));
    }

    // 5. ĐỔI MẬT KHẨU
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody PasswordDTO passwordDTO, Principal principal) {
        if (studentService.updatePassword(principal.getName(), passwordDTO)) {
            return ResponseEntity.ok("Đổi mật khẩu thành công!");
        }
        return ResponseEntity.badRequest().body("Mật khẩu cũ không chính xác!");
    }

    // 6. XÓA SINH VIÊN (Chỉ ADMIN)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
        studentService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Xóa sinh viên thành công"));
    }
}