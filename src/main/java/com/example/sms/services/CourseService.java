// CourseService.java
package com.example.sms.services;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.sms.model.Course;
import com.example.sms.model.Enrollment;
import com.example.sms.model.Student;
import com.example.sms.repository.CourseRepository;
import com.example.sms.repository.EnrollmentRepository;

@Service
public class CourseService {
    @Autowired
    private EnrollmentRepository enrollmentRepository;
    private final CourseRepository repo;
    public CourseService(CourseRepository repo) { this.repo = repo; }
    public List<Course> getAll() { return repo.findAll(); }
    public Optional<Course> getById(Long id) { return repo.findById(id); }
    public Course save(Course c) { return repo.save(c); }
    public void delete(Long id) { repo.deleteById(id); }
    public List<Course> getCoursesByTeacherCode(String code) {
        // Gọi phương thức bạn đã định nghĩa trong Repository
        return repo.getCoursesByTeacherCode(code);
    }   
    public List<Student> getStudentsInCourse(Long courseId) {
    // Repository đã trả về List<Student>, nên chỉ cần return thẳng
    return enrollmentRepository.findDistinctStudentsByCourseId(courseId);
}
}
