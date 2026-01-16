package com.example.sms.model;

import java.time.LocalDateTime;
import java.util.List; // LỖI 1: Thiếu Import này

import jakarta.persistence.*; // Dùng .* cho gọn các trường hợp Entity
import lombok.Data;

@Data
@Entity
@Table(name = "news")
public class News {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String content;

    private String thumbnail;
    
    private LocalDateTime createdAt = LocalDateTime.now();

    // Liên kết với bảng User để biết ai đăng bài
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User author; 

    // Liên kết với bảng NewsImage để chứa nhiều ảnh minh họa
    @OneToMany(mappedBy = "news", cascade = CascadeType.ALL)
    private List<NewsImage> images;
}
// LỖI 2: Xóa dấu đóng ngoặc dư thừa ở đây