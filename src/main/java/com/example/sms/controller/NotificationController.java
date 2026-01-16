package com.example.sms.controller;

import com.example.sms.model.Notification;
import com.example.sms.repository.NotificationRepository;
import com.example.sms.services.NotificationService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
// KHÔNG dùng @CrossOrigin ở đây vì đã có AppConfig
public class NotificationController {

    @Autowired
    private NotificationRepository notificationRepository;

    @GetMapping("/student/{studentId}")
public ResponseEntity<List<Notification>> getByStudent(@PathVariable Long studentId) {
    // Dùng hàm có xử lý logic check bảng status
    List<Notification> notifications = service.getNotificationsForStudent(studentId);
    return ResponseEntity.ok(notifications);
}

    @PutMapping("/{id}/read")
    public void markAsRead(@PathVariable Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông báo ID: " + id));

        // Đảm bảo trong Entity Notification.java có biến boolean isRead hoặc dùng
        // Lombok
        notification.setIsRead(true);
        notificationRepository.save(notification);
    }
        @GetMapping
        public List<Notification> getAll() {
            return notificationRepository.findAllByOrderByIdDesc();
    }

    // 2. Tạo thông báo mới
    @PostMapping
    public Notification create(@RequestBody Notification notification) {
        // Mặc định là chưa đọc khi mới tạo
        notification.setIsRead(false);
        return notificationRepository.save(notification);
    }

    // 3. Xóa thông báo
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        notificationRepository.deleteById(id);
    }
    @Autowired
    private NotificationService service;

    // Endpoint: PUT /api/notifications/mark-read-all/{studentId}
    @PutMapping("/mark-read-all/{studentId}")
    public ResponseEntity<?> markReadAll(@PathVariable Long studentId) {
        try {
            service.markAllAsRead(studentId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Lỗi khi cập nhật thông báo");
        }
    }
}