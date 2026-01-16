package com.example.sms.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.sms.model.Exam;

public interface ExamRepository extends JpaRepository<Exam, Long> {

    // Lấy lịch thi của 1 môn cụ thể (Bạn đã có)
    List<Exam> findByCourseId(Long courseId);

    // Lấy TẤT CẢ lịch thi của một sinh viên dựa trên các lớp học phần đã đăng ký
    @Query("SELECT e FROM Exam e " +
            "JOIN e.course c " +
            "JOIN Enrollment en ON c.id = en.course.id " +
            "WHERE en.student.id = :studentId")
    List<Exam> findExamsByStudentId(@Param("studentId") Long studentId);

    @Query("SELECT e.examDate FROM Exam e WHERE e.course.id = :courseId")
    Optional<LocalDate> findExamDateByCourseId(@Param("courseId") Long courseId);

}
