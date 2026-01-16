package com.example.sms.repository;

import com.example.sms.model.NotificationReadStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationReadStatusRepository extends JpaRepository<NotificationReadStatus, Long> {
    // Kiểm tra xem tổ hợp (sinh viên + thông báo) này đã tồn tại chưa
    boolean existsByNotificationIdAndStudentId(Long notificationId, Long studentId);
}