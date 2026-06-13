package com.example.sms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.sms.model.Teacher;
import java.util.Optional;

@Repository
public interface TeacherRepository extends JpaRepository<Teacher, Long> {

    // 1. Tìm giảng viên bằng mã (TeacherCode) - Trả về Optional để tránh lỗi Null
    Optional<Teacher> findByTeacherCode(String teacherCode);

    // 2. Kiểm tra xem mã giảng viên đã tồn tại chưa (Dùng cho lúc thêm mới)
    boolean existsByTeacherCode(String teacherCode);

    // 3. Tìm giảng viên bằng email
    Optional<Teacher> findByEmail(String email);
}