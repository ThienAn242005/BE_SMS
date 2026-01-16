package com.example.sms.repository;

import com.example.sms.model.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    // 1. Tìm tất cả bản ghi điểm danh của một buổi học
    List<Attendance> findByScheduleId(Long scheduleId);

    // 2. Tìm tất cả bản ghi điểm danh của một sinh viên
    List<Attendance> findByStudentId(Long studentId);

    // 3. Kiểm tra xem sinh viên đã được điểm danh trong buổi đó chưa để tránh lưu đè
    Optional<Attendance> findByScheduleIdAndStudentId(Long scheduleId, Long studentId);

    // 4. Lấy danh sách điểm danh theo ngày cụ thể
    List<Attendance> findByAttendanceDate(LocalDate date);

    // 5. Thống kê số buổi vắng của một sinh viên trong một lớp học phần (Nâng cao)
    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.student.id = :studentId " +
           "AND a.status = 'ABSENT' AND a.schedule.course.id = :courseId")
    long countAbsenceByStudentAndCourse(@Param("studentId") Long studentId, 
                                       @Param("courseId") Long courseId);
}