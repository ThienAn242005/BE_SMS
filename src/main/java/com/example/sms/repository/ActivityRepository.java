package com.example.sms.repository;

import com.example.sms.model.Activity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {
    // Lấy danh sách hoạt động theo học kỳ
    List<Activity> findBySemesterId(Long semesterId);
    
    // Lấy danh sách hoạt động theo trạng thái (VD: UPCOMING để đăng ký)
    List<Activity> findByStatus(String status);
    
    // Tìm các hoạt động thuộc về một mục tiêu chí cụ thể (VD: Mục IV.1)
    List<Activity> findByCriteriaId(Long criteriaId);
}