package com.example.sms.repository;

import com.example.sms.model.StudentEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface StudentEvaluationRepository extends JpaRepository<StudentEvaluation, Long> {
    // Tìm phiếu đánh giá của 1 sinh viên trong 1 học kỳ cụ thể
    Optional<StudentEvaluation> findByStudentIdAndSemesterId(Long studentId, Long semesterId);
    
    // Lấy danh sách phiếu của một sinh viên để hiển thị lịch sử
    List<StudentEvaluation> findByStudentId(Long studentId);

    // Trả về List để không bao giờ bị crash nếu lỡ có dữ liệu rác bị trùng
    List<StudentEvaluation> findAllByStudentIdAndSemesterId(Long studentId, Long semesterId);
    List<StudentEvaluation> findAllByStudentStudentCodeAndSemesterId(String studentCode, Long semesterId);
}
