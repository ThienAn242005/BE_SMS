package com.example.sms.repository;

import java.util.Optional;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.sms.dto.StudentGradeDTO;
import com.example.sms.model.Student;
import com.example.sms.model.User;

public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByUser(User user);

    Optional<Student> findByUser_Username(String username);

    @Query("SELECT s.department.name, COUNT(s) FROM Student s GROUP BY s.department.name")
    List<Object[]> countStudentsByDepartment();

    @Query("SELECT new com.example.sms.dto.StudentGradeDTO(" +
           "e.id, s.id, s.studentCode, s.fullName, s.user.email, " +
           "CAST(s.profile.birthday AS string), " + 
           "g.midTerm, g.finalTerm, g.assignment, g.score) " + 
           "FROM Enrollment e " +
           "JOIN e.student s " +
           "LEFT JOIN Grade g ON g.enrollment.id = e.id " +
           "WHERE e.course.id = :courseId")
    List<StudentGradeDTO> findStudentsByCourseId(@Param("courseId") Long courseId);

    @Query("SELECT e.student FROM Enrollment e WHERE e.course.id = :courseId")
    List<Student> findByCourseId(@Param("courseId") Long courseId);

    @Query("SELECT s FROM Student s WHERE s.classRoom.id = :classId") 
    List<Student> findByClassId(@Param("classId") Long classId);
    
    List<Student> findByClassRoom_Id(Long classId);
    Optional<Student> findByStudentCode(String studentCode);
}