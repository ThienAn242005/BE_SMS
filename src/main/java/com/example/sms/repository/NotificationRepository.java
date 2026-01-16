package com.example.sms.repository;

import com.example.sms.dto.NotificationDTO;
import com.example.sms.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // 1. Lấy tất cả thông báo liên quan (Chung + Riêng) để hiển thị lên List
    @Query("SELECT n FROM Notification n WHERE n.isGlobal = true OR (n.student.id = :studentId) ORDER BY n.createdAt DESC")
    List<Notification> findRelevantNotifications(@Param("studentId") Long studentId);

    // Tìm các thông báo CHƯA ĐỌC (Nghĩa là chưa có ID trong bảng
    // notification_read_status của SV này)
    @Query("SELECT n FROM Notification n WHERE (n.isGlobal = true OR n.student.id = :studentId) " +
            "AND n.id NOT IN (SELECT rs.notificationId FROM NotificationReadStatus rs WHERE rs.studentId = :studentId)")
    List<Notification> findUnreadRelevantNotifications(@Param("studentId") Long studentId);

    List<Notification> findAllByOrderByIdDesc();

    List<Notification> findByStudentId(Long studentId);

    // Tìm các thông báo chưa đọc của một sinh viên
    List<Notification> findByStudentIdAndIsReadFalse(Long studentId);
}