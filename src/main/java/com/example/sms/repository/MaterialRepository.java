package com.example.sms.repository;

import com.example.sms.model.Material;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MaterialRepository extends JpaRepository<Material, Long> {
    
    // Tìm tất cả giáo trình/tài liệu thuộc về một lớp học phần cụ thể
    // Giúp giảng viên và sinh viên chỉ thấy tài liệu của lớp mình
    List<Material> findByCourseId(Long courseId);

    // Tìm kiếm tài liệu theo tiêu đề (nếu bạn muốn làm thêm thanh search)
    List<Material> findByTitleContainingIgnoreCaseAndCourseId(String title, Long courseId);
}