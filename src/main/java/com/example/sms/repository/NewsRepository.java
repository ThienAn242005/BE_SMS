package com.example.sms.repository;

import com.example.sms.model.News;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NewsRepository extends JpaRepository<News, Long> {
    // Lấy tin tức sắp xếp theo thời gian giảm dần
    List<News> findAllByOrderByCreatedAtDesc();
}