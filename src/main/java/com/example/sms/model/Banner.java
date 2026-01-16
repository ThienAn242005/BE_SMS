package com.example.sms.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "banners")
public class Banner {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title; // Tiêu đề banner

    @Column(nullable = false)
    private String imageUrl; // Link ảnh banner

    private String link; // Link điều hướng khi click banner

    @Column(nullable = false)
    private Boolean status = true; // true = active, false = inactive
@CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

   @CreationTimestamp
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    @PrePersist
protected void onCreate() {
    // Nếu status bị null do Jackson parse từ React lên
    if (this.status == null) {
        this.status = true;
    }
}
}

