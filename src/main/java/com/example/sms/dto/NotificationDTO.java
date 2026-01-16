package com.example.sms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class NotificationDTO {
    private Long id;
    private String title;
    private String description;
    private String type;
    private LocalDateTime createdAt;
    private boolean isRead; // Trạng thái này sẽ lấy từ kết quả JOIN
}