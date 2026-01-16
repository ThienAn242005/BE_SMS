// TeacherService.java
package com.example.sms.services;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.sms.dto.AdvisorStudentDTO;
import com.example.sms.enums.Role;
import com.example.sms.model.Student;
import com.example.sms.model.Teacher;
import com.example.sms.model.User;
import com.example.sms.repository.StudentRepository;
import com.example.sms.repository.TeacherRepository;
import com.example.sms.repository.UserRepository;

@Service
public class TeacherService {
    private final TeacherRepository repository;
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    @Autowired private StudentRepository studentRepository;

    public TeacherService(TeacherRepository repository, UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder(); // mã hóa password
    }

    public List<Teacher> getAll() {
        return repository.findAll();
    }

    public Optional<Teacher> getById(Long id) {
        return repository.findById(id);
    }

    public Teacher save(Teacher teacher) {
        // Nếu là tạo mới (ID null) thì tạo user
        if (teacher.getId() == null) {
            User user = new User();
            user.setUsername(teacher.getTeacherCode());
            user.setFullName(teacher.getFullName()); 
            user.setEmail(teacher.getEmail());
            // Lấy ngày sinh format ddMMyyyy làm password
            if (teacher.getBirthday() != null) {
                String rawPassword = teacher.getBirthday().format(DateTimeFormatter.ofPattern("ddMMyyyy"));
                user.setPassword(passwordEncoder.encode(rawPassword)); // mã hóa
            } else {
                user.setPassword(passwordEncoder.encode("default123")); // nếu chưa có birthday
            }

            user.setRole(Role.ACCOUNTANT); // gán role
            userRepository.save(user);

            teacher.setUser(user);
        } else {
            // Nếu update, giữ nguyên user
            Optional<Teacher> existing = repository.findById(teacher.getId());
            existing.ifPresent(e -> teacher.setUser(e.getUser()));
        }

        return repository.save(teacher);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
    public List<AdvisorStudentDTO> getStudentsByClass(Long classId) {
    List<Student> students = studentRepository.findByClassId(classId);
    
    return students.stream().map(s -> {
        AdvisorStudentDTO dto = new AdvisorStudentDTO();
        dto.setId(s.getId());
        dto.setStudentCode(s.getUser().getUsername());
        dto.setFullName(s.getFullName());
        dto.setEmail(s.getUser().getEmail());
        dto.setPhone(s.getPhone());
        dto.setAcademicStatus(s.getAcademicStatus().toString());
        dto.setGpa(s.getGpa());
        
        
        return dto;
    }).collect(Collectors.toList());
}
}
