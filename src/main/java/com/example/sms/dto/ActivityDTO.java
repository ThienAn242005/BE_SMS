package com.example.sms.dto;

import com.example.sms.model.Activity;
import com.example.sms.model.TrainingCriteria;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data // Tự động tạo Getter, Setter, toString, equals, hashCode
@NoArgsConstructor // Tạo Constructor không đối số
@AllArgsConstructor // Tạo Constructor đầy đủ đối số
@Builder // Hỗ trợ khởi tạo object theo phong cách Builder (nếu cần)
public class ActivityDTO {
    private Long id;
    private String title;
    private String description;
    private int point;
    private LocalDateTime startDate;
    private Integer maxParticipants;
    private String status;
    private TrainingCriteria criteria;
    
    // Đã thêm 2 trường này để Controller gọi setExpired và setRegistered
    private boolean registered; 
    private boolean expired;

    // Constructor để convert nhanh từ Entity sang DTO
    public ActivityDTO(Activity activity) {
        if (activity != null) {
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
}