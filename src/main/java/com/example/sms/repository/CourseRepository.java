package com.example.sms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.sms.model.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByTeacherTeacherCode(String teacherCode);
@Query("SELECT c FROM Course c JOIN FETCH c.subject WHERE c.teacher.teacherCode = :code")
    List<Course> getCoursesByTeacherCode(@Param("code") String code);
    Long countByTeacherId(Long teacherId);

    // Tính tổng số sinh viên giảng viên đang quản lý (Sum currentEnrolled)
    @Query("SELECT SUM(c.currentEnrolled) FROM Course c WHERE c.teacher.id = :teacherId")
    Integer sumStudentsByTeacherId(@Param("teacherId") Long teacherId);

    // Lấy danh sách lớp kèm tên môn học để vẽ biểu đồ và hiện lịch dạy
    List<Course> findByTeacherId(Long teacherId);
}

