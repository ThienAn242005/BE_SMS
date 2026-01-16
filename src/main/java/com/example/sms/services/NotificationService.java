package com.example.sms.services;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate; // THÊM CÁI NÀY
import org.springframework.stereotype.Service;
import com.example.sms.model.Notification;
import com.example.sms.model.NotificationReadStatus;
import com.example.sms.repository.NotificationReadStatusRepository;
import com.example.sms.repository.NotificationRepository;
import jakarta.transaction.Transactional;

@Service
public class NotificationService {
    @Autowired
    private NotificationRepository repo;

    @Autowired
    private NotificationReadStatusRepository readStatusRepo;

    @Autowired
    private SimpMessagingTemplate messagingTemplate; // 1. INJECT CÁI NÀY ĐỂ ĐẨY TIN

    // --- HÀM MỚI: DÙNG ĐỂ GỬI THÔNG BÁO REAL-TIME ---
    @Transactional
    public void createAndSendNotification(Notification noti) {
        // Lưu vào DB trước để lấy ID
        Notification savedNoti = repo.save(noti);
        
        // Nếu là thông báo chung (Global)
        if (Boolean.TRUE.equals(savedNoti.getIsGlobal())) {
            messagingTemplate.convertAndSend("/topic/global", savedNoti);
        } 
        // Nếu là thông báo riêng cho 1 sinh viên (Lịch bù, học phí...)
        else if (savedNoti.getStudent() != null) {
            String destination = "/queue/notifications";
            messagingTemplate.convertAndSendToUser(
                savedNoti.getStudent().getId().toString(), 
                destination, 
                savedNoti
            );
        }
    }

    // --- CÁC HÀM CŨ CỦA ANH (GIỮ NGUYÊN) ---
    public List<Notification> getNotificationsForStudent(Long studentId) {
        List<Notification> allNotis = repo.findRelevantNotifications(studentId);
        for (Notification n : allNotis) {
            if (readStatusRepo.existsByNotificationIdAndStudentId(n.getId(), studentId)) {
                n.setIsRead(true); 
            }
        }
        return allNotis;
    }

    @Transactional
    public void markAllAsRead(Long studentId) {
        List<Notification> allNotis = repo.findRelevantNotifications(studentId);
        for (Notification n : allNotis) {
            if (!readStatusRepo.existsByNotificationIdAndStudentId(n.getId(), studentId)) {
                NotificationReadStatus status = new NotificationReadStatus();
                status.setNotificationId(n.getId());
                status.setStudentId(studentId);
                status.setReadAt(LocalDateTime.now());
                readStatusRepo.save(status);
            }
            if (Boolean.FALSE.equals(n.getIsGlobal())) {
                n.setIsRead(true);
                repo.save(n);
            }
        }
    }
}