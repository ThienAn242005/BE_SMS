package com.example.sms.controller;

import com.example.sms.model.News;
import com.example.sms.repository.NewsRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/news")
@CrossOrigin(origins = "http://localhost:5173")
public class NewsApiController {

    private final NewsRepository repo;

    public NewsApiController(NewsRepository repo) { this.repo = repo; }

    @GetMapping
    public List<News> getAll() { 
        return repo.findAllByOrderByCreatedAtDesc(); 
    }

    // --- HÀM LẤY CHI TIẾT BÀI BÁO (MỚI THÊM) ---
    @GetMapping("/{id}")
    public ResponseEntity<News> getDetail(@PathVariable Long id) {
        return repo.findById(id)
                .map(news -> ResponseEntity.ok(news))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public News create(@RequestBody News news) {
        if (news.getImages() != null) {
            news.getImages().forEach(img -> img.setNews(news));
        }
        return repo.save(news);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        repo.deleteById(id);
        return ResponseEntity.ok().build();
    }
}