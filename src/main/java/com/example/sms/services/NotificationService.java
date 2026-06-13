package com.example.sms.services;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import com.example.sms.model.Notification;
import com.example.sms.model.NotificationReadStatus;
import com.example.sms.model.Student;
import com.example.sms.model.Teacher;
import com.example.sms.repository.NotificationReadStatusRepository;
import com.example.sms.repository.NotificationRepository;
import com.example.sms.repository.StudentRepository; // Thêm Repo này
import com.example.sms.repository.TeacherRepository; // Thêm Repo này
import jakarta.transaction.Transactional;

@Service
public class NotificationService {
    @Autowired
    private NotificationRepository repo;

    @Autowired
    private NotificationReadStatusRepository readStatusRepo;

    @Autowired
    private StudentRepository studentRepo; // Inject để tìm ID từ code

    @Autowired
    private TeacherRepository teacherRepo; // Inject để tìm ID từ code

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Transactional
    public void createAndSendNotification(Notification noti) {
        Notification savedNoti = repo.save(noti);
        
        if (Boolean.TRUE.equals(savedNoti.getIsGlobal())) {
            messagingTemplate.convertAndSend("/topic/global", savedNoti);
        } 
        else if (savedNoti.getStudent() != null) {
            String destination = "/queue/notifications";
            messagingTemplate.convertAndSendToUser(
                savedNoti.getStudent().getId().toString(), 
                destination, 
                savedNoti
            );
        }
    }

    // --- SỬA LẠI: Nhận String (studentCode/teacherCode) thay vì Long ---
    public List<Notification> getNotificationsForStudent(String identifier) {
        Long targetId = findIdByIdentifier(identifier);
        
        List<Notification> allNotis = repo.findRelevantNotifications(targetId);
        for (Notification n : allNotis) {
            if (readStatusRepo.existsByNotificationIdAndStudentId(n.getId(), targetId)) {
                n.setIsRead(true); 
            }
        }
        return allNotis;
    }

    @Transactional
    public void markAllAsRead(String identifier) {
        Long targetId = findIdByIdentifier(identifier);
        
        List<Notification> allNotis = repo.findRelevantNotifications(targetId);
        for (Notification n : allNotis) {
            if (!readStatusRepo.existsByNotificationIdAndStudentId(n.getId(), targetId)) {
                NotificationReadStatus status = new NotificationReadStatus();
                status.setNotificationId(n.getId());
                status.setStudentId(targetId);
                status.setReadAt(LocalDateTime.now());
                readStatusRepo.save(status);
            }
            if (Boolean.FALSE.equals(n.getIsGlobal())) {
                n.setIsRead(true);
                repo.save(n);
            }
        }
    }

    // Hàm bổ trợ để tìm ID Long từ mã Code String
    private Long findIdByIdentifier(String identifier) {
        // Thử tìm trong bảng Sinh viên trước
        return studentRepo.findByStudentCode(identifier)
                .map(Student::getId)
                .orElseGet(() -> 
                    // Nếu không có thì tìm trong bảng Giảng viên
                    teacherRepo.findByTeacherCode(identifier)
                            .map(Teacher::getId)
                            .orElseThrow(() -> new RuntimeException("Không tìm thấy mã: " + identifier))
                );
    }
}