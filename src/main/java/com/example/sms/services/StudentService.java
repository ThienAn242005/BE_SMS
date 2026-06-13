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
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.sms.dto.CurriculumResponseDTO;
import com.example.sms.dto.PasswordDTO;
import com.example.sms.dto.StudentProfileDTO;
import com.example.sms.enums.Role;
import com.example.sms.model.Grade;
import com.example.sms.model.Program;
import com.example.sms.model.ProgramSemesterConfig;
import com.example.sms.model.Schedule;
import com.example.sms.model.Student;
import com.example.sms.model.StudentAcademic;
import com.example.sms.model.StudentProfile;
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
        this.gradeRepository = gradeRepository;
    }

    public StudentProfileDTO mapToDTO(Student student) {
        StudentProfileDTO dto = new StudentProfileDTO();

        dto.setId(student.getId());
        dto.setStudentCode(student.getStudentCode());
        dto.setFullName(student.getFullName());

        StudentProfile profile = student.getProfile();
        if (profile != null) {
            dto.setEmail(profile.getEmail());
            dto.setPhone(profile.getPhone());
            if (profile.getBirthday() != null) {
                dto.setBirthday(profile.getBirthday().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            }
        }

        StudentAcademic academic = student.getAcademic();
        if (academic != null) {
            dto.setLocked(academic.isDebt());
            dto.setBalance(0.0);
        }

        if (student.getDepartment() != null) {
            departmentService.getById(student.getDepartment().getId())
                    .ifPresentOrElse(
                            department -> dto.setDepartment(department.getName()),
                            () -> dto.setDepartment("Phòng ban không tồn tại"));
        } else {
            dto.setDepartment("N/A");
        }

        return dto;
    }

    public Optional<StudentProfileDTO> getStudentDTOById(Long id) {
        return repository.findById(id).map(this::mapToDTO);
    }

    public List<StudentProfileDTO> getAllStudentsDTO() {
        return repository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<Student> getAll() {
        return repository.findAll();
    }

    public Optional<Student> getById(Long id) {
        return repository.findById(id);
    }

    public boolean updatePassword(String username, PasswordDTO passwordDTO) {
        Student student = repository.findByUser_Username(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên"));

        User userAccount = student.getUser();

        if (userAccount == null) {
            throw new RuntimeException("Sinh viên này chưa có tài khoản đăng nhập!");
        }

        if (!passwordEncoder.matches(passwordDTO.getOldPassword(), userAccount.getPassword())) {
            return false;
        }

        userAccount.setPassword(passwordEncoder.encode(passwordDTO.getNewPassword()));
        repository.save(student);
        return true;
    }

    public Student save(Student student) {
        if (student.getProfile() == null) {
            student.setProfile(new StudentProfile());
        }
        if (student.getAcademic() == null) {
            student.setAcademic(new StudentAcademic());
        }

        if (student.getUser() == null) {
            User user = new User();
            user.setUsername(student.getStudentCode());

            String plainPwd = "123456";
            if (student.getProfile().getBirthday() != null) {
                plainPwd = student.getProfile().getBirthday().format(DateTimeFormatter.ofPattern("ddMMyyyy"));
            }

            user.setPassword(passwordEncoder.encode(plainPwd));
            user.setFullName(student.getFullName());
            user.setEmail(student.getProfile().getEmail());
            user.setRole(Role.STUDENT);

            userRepository.save(user);
            student.setUser(user);
        }

        return repository.save(student);
    }

    public Student getStudentById(Long id) {
        Student student = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên ID: " + id));

        StudentAcademic academic = student.getAcademic();
        if (academic != null && academic.getGpa() != null) {
            if (academic.getGpa() < 1.0) {
                academic.setAcademicStatus("DISMISSAL");
            } else if (academic.getGpa() < 2.0) {
                academic.setAcademicStatus("WARNING");
            } else {
                academic.setAcademicStatus("NORMAL");
            }
        }
        return student;
    }
    
    public void updateGPAAndStatus(Long studentId) {
        try {
            Student student = repository.findById(studentId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên ID: " + studentId));

            List<Grade> grades = gradeRepository.findByStudentId(studentId);

            if (grades.isEmpty()) {
                return;
            }

            double totalWeightedScore = 0.0;
            int totalCredits = 0;
            int failedCredits = 0;

            for (Grade grade : grades) {
                if (grade.getCourse() != null && grade.getCourse().getSubject() != null) {
                    int credits = grade.getCourse().getSubject().getCredit();
                    double score = grade.getScore() != null ? grade.getScore() : 0.0;

                    if (score < 4.0) {
                        failedCredits += credits;
                    }

                    double grade4 = convertToSystem4(score);
                    totalWeightedScore += (grade4 * credits);
                    totalCredits += credits;
                }
            }

            if (totalCredits > 0) {
                double finalGPA = totalWeightedScore / totalCredits;
                double roundedGPA = Math.round(finalGPA * 100.0) / 100.0;

                StudentAcademic academic = student.getAcademic();
                if (academic == null) {
                    academic = new StudentAcademic();
                    student.setAcademic(academic);
                }

                academic.setGpa(roundedGPA);
                academic.setTotalCredits(totalCredits);
                academic.setFailedCredits(failedCredits);

                if (roundedGPA < 1.0 || (failedCredits > totalCredits / 2)) {
                    academic.setAcademicStatus("DISMISSAL");
                } else if (roundedGPA < 2.0) {
                    academic.setAcademicStatus("WARNING");
                } else {
                    academic.setAcademicStatus("NORMAL");
                }

                repository.save(student);
            }

        } catch (Exception e) {
            logger.error("Lỗi cập nhật GPA cho SV {}: {}", studentId, e.getMessage());
        }
    }

    private double convertToSystem4(double score) {
        if (score >= 8.5)
            return 4.0;
        if (score >= 7.0)
            return 3.0;
        if (score >= 5.5)
            return 2.0;
        if (score >= 4.0)
            return 1.0;
        return 0.0;
    }

    public Map<String, Object> getAcademicAlert(Long id) {
        Student s = getStudentById(id);
        Map<String, Object> alert = new HashMap<>();
        alert.put("status", s.getAcademic() != null ? s.getAcademic().getAcademicStatus() : "NORMAL");
        alert.put("gpa", s.getAcademic() != null ? s.getAcademic().getGpa() : 0.0);
        alert.put("fullName", s.getFullName());
        return alert;
    }

    /**
     * 🟢 BỔ SUNG: Lấy chương trình đào tạo theo Student Code (Sắp xếp theo TreeMap)
     */
    @Transactional(readOnly = true)
    public Map<String, List<CurriculumResponseDTO>> getCurriculumByStudentCode(String studentCode) {
        Student student = repository.findByStudentCode(studentCode)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên có mã: " + studentCode));
        return getCurriculumBySemester(student.getId());
    }

    public Map<String, List<CurriculumResponseDTO>> getCurriculumBySemester(Long studentId) {
        Student student = repository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên ID: " + studentId));

        Program program = student.getProgram();
        if (program == null)
            return Collections.emptyMap();

        Integer programRequiredCredits = program.getRequiredCredits();

        Map<Long, Integer> semesterConfigMap = configRepository.findByProgramId(program.getId()).stream()
                .collect(Collectors.toMap(
                        config -> config.getSemester().getId(),
                        ProgramSemesterConfig::getMinOptionalCredits,
                        (existing, replacement) -> existing));

        return program.getCurriculums().stream()
                .filter(c -> c.getSemester() != null && c.getSubject() != null)
                .collect(Collectors.groupingBy(
                        c -> c.getSemester().getName(),
                        TreeMap::new,
                        Collectors.mapping(c -> {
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
                                    minOpt,
                                    programRequiredCredits);
                        }, Collectors.toList())));
    }

    public Optional<Student> findByUser(User user) {
        return repository.findByUser(user);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public boolean hasTuitionDebt(Long studentId) {
        return repository.findById(studentId)
                .map(s -> s.getAcademic() != null && s.getAcademic().isDebt())
                .orElse(false);
    }
}