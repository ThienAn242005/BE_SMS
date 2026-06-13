package com.example.sms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.sms.model.Enrollment;
import com.example.sms.model.Student;
import java.util.List;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    // --- 🟢 BỔ SUNG: TRUY VẤN THEO STUDENT CODE (DÙNG CHO CLIENT/REACT) ---

    // Tìm tất cả đăng ký của một sinh viên dựa trên mã sinh viên (String)
    List<Enrollment> findByStudentStudentCode(String studentCode);

    // Tìm danh sách đăng ký đã duyệt dựa trên mã sinh viên
    List<Enrollment> findByStudentStudentCodeAndApprovedTrue(String studentCode);

    
    // --- 🔵 CÁC HÀM CŨ (GIỮ NGUYÊN TUYỆT ĐỐI) ---
    
    // 1. Tìm danh sách đăng ký theo khóa học
    List<Enrollment> findByCourseId(Long courseId);
    
    // 2. Tìm danh sách sinh viên khác nhau trong một khóa học cụ thể
    @Query("SELECT DISTINCT e.student FROM Enrollment e WHERE e.course.id = :courseId")
    List<Student> findDistinctStudentsByCourseId(@Param("courseId") Long courseId);

    // 3. Tìm tất cả các lượt đăng ký của một sinh viên (dùng cho lịch học/kết quả)
    List<Enrollment> findByStudentId(Long studentId);

    // 4. Tìm các đăng ký đã được nhà trường phê duyệt của sinh viên
    List<Enrollment> findByStudentIdAndApprovedTrue(Long studentId);
    
    // 5. Đếm tổng số sinh viên hiện tại của một khóa học (kiểm tra sĩ số)
    long countByCourseId(Long courseId);
}