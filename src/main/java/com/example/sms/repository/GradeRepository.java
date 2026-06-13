package com.example.sms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query; // CẦN IMPORT NÀY
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.sms.model.Grade;

import java.util.List;
import java.util.Optional;

@Repository
public interface GradeRepository extends JpaRepository<Grade, Long> {
    @Override
    @Query("SELECT g FROM Grade g JOIN FETCH g.student s JOIN FETCH g.course c")
    List<Grade> findAll(); // Phương thức này sẽ được gọi bởi service.getAll()

    List<Grade> findByStudentId(Long studentId);

    List<Grade> findByStudentIdAndGradeLetterNot(Long studentId, String gradeLetter);
    Optional<Grade> findByEnrollment_Id(Long enrollmentId);
    @Query("SELECT g FROM Grade g WHERE g.student.studentCode = :studentCode")
    List<Grade> findByStudentCode(@Param("studentCode") String studentCode);
    boolean existsByStudentStudentCodeAndCourseId(String studentCode, Long courseId);
    

}