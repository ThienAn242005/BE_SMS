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
    private final StudentRepository studentRepository;

    public TeacherService(TeacherRepository repository, 
                          UserRepository userRepository,
                          StudentRepository studentRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    public List<Teacher> getAll() {
        return repository.findAll();
    }

    public Optional<Teacher> getById(Long id) {
        return repository.findById(id);
    }

    public Teacher save(Teacher teacher) {
        if (teacher.getId() == null) {
            User user = new User();
            user.setUsername(teacher.getTeacherCode());
            user.setFullName(teacher.getFullName()); 
            user.setEmail(teacher.getEmail());
            
            String rawPassword = (teacher.getBirthday() != null) 
                ? teacher.getBirthday().format(DateTimeFormatter.ofPattern("ddMMyyyy")) 
                : "default123";
                
            user.setPassword(passwordEncoder.encode(rawPassword));
            user.setRole(Role.TEACHER); 
            userRepository.save(user);

            teacher.setUser(user);
        } else {
            repository.findById(teacher.getId())
                      .ifPresent(existing -> teacher.setUser(existing.getUser()));
        }

        return repository.save(teacher);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public List<AdvisorStudentDTO> getStudentsByClass(Long classId) {
        List<Student> students = studentRepository.findByClassId(classId);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        
        return students.stream().map(s -> {
            AdvisorStudentDTO dto = new AdvisorStudentDTO();
            dto.setId(s.getId());
            dto.setStudentCode(s.getStudentCode());
            dto.setFullName(s.getFullName());

            if (s.getProfile() != null) {
                dto.setEmail(s.getProfile().getEmail());
                dto.setPhone(s.getProfile().getPhone());
            }

            if (s.getAcademic() != null) {
                dto.setAcademicStatus(s.getAcademic().getAcademicStatus());
                dto.setGpa(s.getAcademic().getGpa());
                dto.setDebt(s.getAcademic().isDebt());
            }
            
            return dto;
        }).collect(Collectors.toList());
    }
}