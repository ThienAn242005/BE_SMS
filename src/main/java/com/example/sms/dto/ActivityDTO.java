package com.example.sms.dto;

import com.example.sms.model.Activity;
import com.example.sms.model.TrainingCriteria;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ActivityDTO {
    private Long id;
    private String title;
    private String description;
    private int point;
    private LocalDateTime startDate;
    private Integer maxParticipants;
    private String status;
    private TrainingCriteria criteria;
    private boolean isRegistered; // Trường quan trọng để React check nút

    // Constructor chuyển đổi từ Entity sang DTO
    public ActivityDTO(Activity activity) {
        this.id = activity.getId();
        this.title = activity.getTitle();
        this.description = activity.getDescription();
        this.point = activity.getPoint();
        this.startDate = activity.getStartDate();
        this.maxParticipants = activity.getMaxParticipants();
        this.status = activity.getStatus();
        this.criteria = activity.getCriteria();
    }
}