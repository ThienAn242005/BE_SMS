package com.example.sms.services;

import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.sms.dto.CurriculumResponseDTO;
import com.example.sms.dto.PasswordDTO;
import com.example.sms.dto.StudentProfileDTO;
import com.example.sms.enums.Role;
import com.example.sms.model.Course;
import com.example.sms.model.Curriculum;
import com.example.sms.model.Grade;
import com.example.sms.model.Program;
import com.example.sms.model.ProgramSemesterConfig;
import com.example.sms.model.Student;
import com.example.sms.model.Subject;
import com.example.sms.model.User;
import com.example.sms.repository.GradeRepository;
import com.example.sms.repository.PSCRepository;
import com.example.sms.repository.StudentRepository;
import com.example.sms.repository.UserRepository;

@Service
public class StudentService {
    
    private final StudentRepository repository;
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final DepartmentService departmentService;
    private final PSCRepository configRepository;
    private final GradeRepository gradeRepository;
    private static final Logger logger = LoggerFactory.getLogger(StudentService.class);
    public StudentService(StudentRepository repository, UserRepository userRepository,
            BCryptPasswordEncoder passwordEncoder, DepartmentService departmentService,
            PSCRepository configRepository, GradeRepository gradeRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.departmentService = departmentService;
        this.configRepository = configRepository;
        this.gradeRepository=gradeRepository;
    }

    // ======================================================================
    // LOGIC ÁNH XẠ DTO (ĐÃ SỬA LỖI)
    // ======================================================================

    /**
     * Chuyển đổi đối tượng Student gốc sang StudentProfileDTO, bao gồm cả tên phòng
     * ban.
     */
    public StudentProfileDTO mapToDTO(Student student) {
        StudentProfileDTO dto = new StudentProfileDTO();

        // 1. Sao chép dữ liệu cơ bản
        dto.setId(student.getId());
        dto.setStudentCode(student.getStudentCode());
        dto.setFullName(student.getFullName());
        dto.setEmail(student.getEmail());
        dto.setPhone(student.getPhone());

        // Định dạng ngày sinh (Birthday)
        if (student.getBirthday() != null) {
            dto.setBirthday(student.getBirthday().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        }

        // 2. Lấy Tên Phòng Ban (ĐÃ SỬA LỖI)
        if (student.getDepartment() != null) {
            // SỬA LỖI: Lấy ID từ đối tượng Department trước khi truyền vào getById(Long id)
            departmentService.getById(student.getDepartment().getId())
                    .ifPresentOrElse(
                            // Lấy tên phòng ban từ Department đã tìm thấy
                            department -> dto.setDepartment(department.getName()),
                            // Trường hợp ID có nhưng Department không tồn tại
                            () -> dto.setDepartment("Phòng ban không tồn tại"));
        } else {
            dto.setDepartment("N/A");
        }

        return dto;
    }

    /**
     * Lấy Student theo ID và chuyển đổi sang DTO
     */
    public Optional<StudentProfileDTO> getStudentDTOById(Long id) {
        // Sử dụng map() của Optional để chuyển đổi Student thành DTO nếu tồn tại
        return repository.findById(id).map(this::mapToDTO);
    }

    /**
     * Lấy tất cả Students và chuyển đổi sang DTO List
     */
    public List<StudentProfileDTO> getAllStudentsDTO() {
        return repository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // ======================================================================
    // CÁC PHƯƠNG THỨC NGHIỆP VỤ (Giữ nguyên)
    // ======================================================================

    public List<Student> getAll() {
        return repository.findAll();

    }

    public Optional<Student> getById(Long id) {
        return repository.findById(id);
    }
     // Inject Bean mã hóa mật khẩu

public boolean updatePassword(String username, PasswordDTO passwordDTO) {
    System.out.println(">>> Đang tìm sinh viên với danh tính: " + username);
    // 1. Tìm Student thông qua email
    Student student = repository.findByUser_Username(username)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên"));

    // 2. Lấy đối tượng User liên kết với Student này
    // Giả sử trong Student.java bạn có: @OneToOne private User user;
    com.example.sms.model.User userAccount = student.getUser();

    if (userAccount == null) {
        throw new RuntimeException("Sinh viên này chưa có tài khoản đăng nhập!");
    }

    // 3. Kiểm tra mật khẩu cũ từ tài khoản User
    if (!passwordEncoder.matches(passwordDTO.getOldPassword(), userAccount.getPassword())) {
        return false; 
    }

    // 4. Mã hóa và set mật khẩu vào tài khoản User
    userAccount.setPassword(passwordEncoder.encode(passwordDTO.getNewPassword()));
    
    // 5. Lưu lại Student (Cascade sẽ tự lưu User nếu bạn cấu hình)
    // Hoặc lưu trực tiếp thông qua userRepository nếu cần
    repository.save(student); 
    return true;
}

    public Student save(Student student) {
        if (student.getUser() == null) {
            // Tạo User tự động
            User user = new User();
            user.setUsername(student.getStudentCode());

            // Password từ birthday: ddMMyyyy
            String plainPwd = "123456"; // default
            if (student.getBirthday() != null) {
                plainPwd = student.getBirthday().format(DateTimeFormatter.ofPattern("ddMMyyyy"));
            }

            // Encode password trước khi lưu
            user.setPassword(passwordEncoder.encode(plainPwd));

            user.setFullName(student.getFullName());
            user.setEmail(student.getEmail());
            user.setRole(Role.ACCOUNTANT);

            userRepository.save(user); // Lưu User trước
            student.setUser(user); // Liên kết với Student
        }

        return repository.save(student);
    }
    public Student getStudentById(Long id) {
        Student student = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên ID: " + id));
        
        // Logic tự động cập nhật trạng thái nếu GPA quá thấp (Ví dụ)
        if (student.getGpa() != null) {
            if (student.getGpa() < 1.0) {
                student.setAcademicStatus("DISMISSAL");
            } else if (student.getGpa() < 2.0) {
                student.setAcademicStatus("WARNING");
            } else {
                student.setAcademicStatus("NORMAL");
            }
        }
        return student;
    }
  
    public void updateGPAAndStatus(Long studentId) {
        logger.info("========== BẮT ĐẦU CẬP NHẬT GPA CHO SV ID: {} ==========", studentId);
        
        try {
            Student student = repository.findById(studentId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên ID: " + studentId));

            // 1. Lấy tất cả điểm số của sinh viên
            List<Grade> grades = gradeRepository.findByStudentId(studentId);
            
            if (grades.isEmpty()) {
                logger.warn(">>> Sinh viên {} chưa có đầu điểm nào. Bỏ qua tính toán.", student.getFullName());
                return;
            }

            double totalWeightedScore = 0.0;
            int totalCredits = 0;

            for (Grade grade : grades) {
                // Kiểm tra null an toàn trước khi đi sâu vào Subject
                if (grade.getCourse() != null && grade.getCourse().getSubject() != null) {
                    // LƯU Ý: Chỗ này dùng .getCredits() (có s) cho đúng với DB của bạn
                    int credits = grade.getCourse().getSubject().getCredit(); 
                    double score = grade.getScore() != null ? grade.getScore() : 0.0;

                    double grade4 = convertToSystem4(score);
                    
                    totalWeightedScore += (grade4 * credits);
                    totalCredits += credits;
                    
                    logger.debug("Môn: {} | Tín chỉ: {} | Điểm: {} -> Hệ 4: {}", 
                        grade.getCourse().getSubject().getSubjectName(), credits, score, grade4);
                } else {
                    logger.error(">>> Phát hiện điểm ID {} bị thiếu thông tin Course/Subject!", grade.getId());
                }
            }

            if (totalCredits > 0) {
                double finalGPA = totalWeightedScore / totalCredits;
                double roundedGPA = Math.round(finalGPA * 100.0) / 100.0;
                
                student.setGpa(roundedGPA);
                
                // 2. Xét trạng thái học vụ
                String oldStatus = student.getAcademicStatus();
                if (roundedGPA < 1.0) {
                    student.setAcademicStatus("DISMISSAL");
                } else if (roundedGPA < 2.0) {
                    student.setAcademicStatus("WARNING");
                } else {
                    student.setAcademicStatus("NORMAL");
                }

                repository.save(student);
                
                logger.info(">>> HOÀN TẤT: SV: {} | GPA cũ: ? | GPA mới: {} | Trạng thái: {} -> {}", 
                    student.getFullName(), roundedGPA, oldStatus, student.getAcademicStatus());
            }

        } catch (Exception e) {
            logger.error("!!! LỖI NGHIÊM TRỌNG khi cập nhật GPA cho SV {}: {}", studentId, e.getMessage());
            e.printStackTrace();
        }
        logger.info("===============================================================");
    }

    private double convertToSystem4(double score) {
        if (score >= 8.5) return 4.0;
        if (score >= 7.0) return 3.0;
        if (score >= 5.5) return 2.0;
        if (score >= 4.0) return 1.0;
        return 0.0;
    }
    // API lấy riêng trạng thái cảnh báo để hiển thị Alert nhanh
    public Map<String, Object> getAcademicAlert(Long id) {
        Student s = getStudentById(id);
        Map<String, Object> alert = new HashMap<>();
        alert.put("status", s.getAcademicStatus());
        alert.put("gpa", s.getGpa());
        alert.put("fullName", s.getFullName());
        return alert;
    }

public Map<String, List<CurriculumResponseDTO>> getCurriculumBySemester(Long studentId) {
    // 1. Tìm sinh viên và lấy Program
    Student student = repository.findById(studentId)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên ID: " + studentId));

    Program program = student.getProgram();
    if (program == null) return Collections.emptyMap();

    // Lấy Required Credits của ngành (ví dụ: 135)
    Integer programRequiredCredits = program.getRequiredCredits();

    // 2. Lấy Map cấu hình định mức tự chọn theo từng kỳ
    Map<Long, Integer> semesterConfigMap = configRepository.findByProgramId(program.getId()).stream()
            .collect(Collectors.toMap(
                config -> config.getSemester().getId(),
                ProgramSemesterConfig::getMinOptionalCredits,
                (existing, replacement) -> existing
            ));

    // 3. Xử lý Stream và mapping sang DTO
    return program.getCurriculums().stream()
            .filter(c -> c.getSemester() != null && c.getSubject() != null)
            .collect(Collectors.groupingBy(
                c -> c.getSemester().getName(),
                TreeMap::new,
                Collectors.mapping(c -> {
                    // Định mức tự chọn của kỳ này
                    Integer minOpt = semesterConfigMap.getOrDefault(c.getSemester().getId(), 0);
                    
                    return new CurriculumResponseDTO(
                        c.getSubject().getId(),
                        c.getSubject().getSubjectCode(),
                        c.getSubject().getSubjectName(),
                        c.getSubject().getCredit(),
                        c.getSubject().getTheoryPeriods(),
                        c.getSubject().getPracticePeriods(),
                        c.getCourseType(),
                        c.getKnowledgeBlock() != null ? c.getKnowledgeBlock().getName() : "N/A",
                        minOpt,                // Tín chỉ tự chọn tối thiểu của kỳ
                        programRequiredCredits // Tổng tín chỉ yêu cầu của cả ngành
                    );
                }, Collectors.toList())
            ));
}

    public Optional<Student> findByUser(User user) {
        return repository.findByUser(user);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}