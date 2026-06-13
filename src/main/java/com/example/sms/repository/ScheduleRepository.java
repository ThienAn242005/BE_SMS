package com.example.sms.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.example.sms.model.Schedule;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

       @Query("SELECT DISTINCT s FROM Schedule s " +
                     "JOIN FETCH s.course c " +
                     "JOIN FETCH s.teacher t " +
                     "JOIN Enrollment e ON c.id = e.course.id " +
                     "WHERE e.student.id = :studentId")
       List<Schedule> findScheduleWithDetailsByStudentId(@Param("studentId") Long studentId);

       List<Schedule> findByTeacherId(Long teacherId);

       // 1. Check xung đột cơ bản (Phòng, Giảng viên, hoặc chính lớp đó bị trùng ca)
       @Query("SELECT COUNT(s) FROM Schedule s " +
                     "WHERE s.date = :date " +
                     "AND s.status != 'POSTPONED' " +
                     "AND ((s.startPeriod <= :endP AND s.endPeriod >= :startP)) " +
                     "AND (s.room.id = :roomId OR s.teacher.id = :teacherId OR s.course.id = :courseId)")
       long countConflicts(@Param("date") LocalDate date,
                     @Param("startP") Integer startP,
                     @Param("endP") Integer endP,
                     @Param("roomId") Long roomId,
                     @Param("teacherId") Long teacherId,
                     @Param("courseId") Long courseId);

       // 2. Check xung đột SINH VIÊN (MỚI):
       // Tìm xem có buổi học nào khác mà sinh viên trong lớp này đang phải tham gia
       // không
       @Query("SELECT COUNT(s) FROM Schedule s " +
                     "JOIN s.course c " +
                     "JOIN c.enrollments e " +
                     "WHERE s.date = :date " +
                     "AND s.status != 'POSTPONED' " +
                     "AND ((s.startPeriod <= :endP AND s.endPeriod >= :startP)) " +
                     "AND e.student.id IN (SELECT en.student.id FROM Enrollment en WHERE en.course.id = :targetCourseId)")
       long countStudentConflicts(@Param("date") LocalDate date,
                     @Param("startP") Integer startP,
                     @Param("endP") Integer endP,
                     @Param("targetCourseId") Long targetCourseId);
        @Query("SELECT s FROM Schedule s " +
           "JOIN s.course c " +
           "JOIN c.enrollments e " +
           "JOIN e.student st " +
           "WHERE st.studentCode = :studentCode")
    List<Schedule> findScheduleByStudentCode(@Param("studentCode") String studentCode);
}