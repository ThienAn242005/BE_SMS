package com.example.sms.repository;

import com.example.sms.model.ActivityRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ActivityRegistrationRepository extends JpaRepository<ActivityRegistration, Long> {

    // Tìm xem sinh viên đã tham gia hoạt động nào thuộc một tiêu chí rèn luyện trong một kỳ chưa
    // Cấu trúc: Activity_CriteriaId (Truy cập thuộc tính criteria của Activity)
    List<ActivityRegistration> findByStudentIdAndActivity_CriteriaIdAndActivity_SemesterId(
        Long studentId, Long criteriaId, Long semesterId
    );

    // Kiểm tra xem sinh viên đã đăng ký hoạt động này chưa (tránh đăng ký trùng)
    Optional<ActivityRegistration> findByStudentIdAndActivityId(Long studentId, Long activityId);

    // Lấy tất cả hoạt động sinh viên đã điểm danh (ATTENDED) trong học kỳ
    List<ActivityRegistration> findByStudentIdAndActivity_SemesterIdAndStatus(
        Long studentId, Long semesterId, String status
    );
    List<ActivityRegistration> findByStudentId(Long studentId);
    long countByActivityId(Long activityId);
}