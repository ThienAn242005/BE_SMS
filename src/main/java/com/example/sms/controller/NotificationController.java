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
public class NotificationController {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private NotificationService service;

    /**
     * Lấy thông báo theo mã định danh (studentCode hoặc teacherCode)
     * Thay vì nhận Long ID, ta nhận String để xử lý mã số
     */
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Notification>> getByStudent(@PathVariable String studentId) {
        // Mặc dù tên param là studentId nhưng logic bên trong sẽ xử lý String (mã code)
        // Hàm này sẽ tự check: nếu là GV... gọi repo GV, nếu là SV... gọi repo SV
        List<Notification> notifications = service.getNotificationsForStudent(studentId);
        return ResponseEntity.ok(notifications);
    }

    @PutMapping("/{id}/read")
    public void markAsRead(@PathVariable Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông báo ID: " + id));

        notification.setIsRead(true);
        notificationRepository.save(notification);
    }

    @GetMapping
    public List<Notification> getAll() {
        return notificationRepository.findAllByOrderByIdDesc();
    }

    @PostMapping
    public Notification create(@RequestBody Notification notification) {
        notification.setIsRead(false);
        return notificationRepository.save(notification);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        notificationRepository.deleteById(id);
    }

    @PutMapping("/mark-read-all/{studentId}")
    public ResponseEntity<?> markReadAll(@PathVariable String studentId) {
        try {
            // studentId ở đây sẽ truyền vào là studentCode hoặc teacherCode
            service.markAllAsRead(studentId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Lỗi khi cập nhật thông báo");
        }
    }
}