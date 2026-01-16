package com.example.sms.repository;

import java.util.Optional;
import java.util.List; // Thêm import này

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query; // Thêm import này
import org.springframework.data.repository.query.Param;

import com.example.sms.dto.StudentGradeDTO;
import com.example.sms.model.Student;
import com.example.sms.model.User;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUser(User user);
 @Query("SELECT s.department.name, COUNT(s) FROM Student s GROUP BY s.department.name")
    List<Object[]> countStudentsByDepartment();
// Trong StudentRepository.java
@Query("SELECT new com.example.sms.dto.StudentGradeDTO(" +
       "e.id, s.id, s.studentCode, s.fullName, s.user.email, "+"CAST(s.birthday AS string), " + // Thêm s.user.email vào đây
       "g.midTerm, g.finalTerm, g.assignment, g.score) " + 
       "FROM Enrollment e " +
       "JOIN e.student s " +
       "LEFT JOIN Grade g ON g.enrollment.id = e.id " +
       "WHERE e.course.id = :courseId")
List<StudentGradeDTO> findStudentsByCourseId(@Param("courseId") Long courseId);
Optional<Student> findByUser_Username(String username);
@Query("SELECT e.student FROM Enrollment e WHERE e.course.id = :courseId")
    List<Student> findByCourseId(@Param("courseId") Long courseId);
    // Tìm sinh viên dựa trên ID của lớp chủ nhiệm
@Query("SELECT s FROM Student s WHERE s.classRoom.id = :classId") 
List<Student> findByClassId(@Param("classId") Long classId);
}