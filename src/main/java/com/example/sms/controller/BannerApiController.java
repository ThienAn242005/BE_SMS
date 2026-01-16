package com.example.sms.controller;

import com.example.sms.model.Banner;
import com.example.sms.services.BannerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

// Sử dụng @RestController để trả về dữ liệu JSON
@RestController
@RequestMapping("/api/banners") // Đặt prefix /api/ để phân biệt với View Controller

public class BannerApiController {

    private final BannerService bannerService;

    public BannerApiController(BannerService bannerService) {
        this.bannerService = bannerService;
    }

    // ======================================================================
    // 1. READ ALL (GET /api/banners)
    // ======================================================================
    /**
     * Lấy tất cả các banner.
     */
    @GetMapping
    public ResponseEntity<List<Banner>> getAllBanners() {
        List<Banner> banners = bannerService.getAll();
        return ResponseEntity.ok(banners);
    }

    // ======================================================================
    // 2. READ BY ID (GET /api/banners/{id})
    // ======================================================================
    /**
     * Lấy banner theo ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Banner> getBannerById(@PathVariable Long id) {
        Optional<Banner> optionalBanner = bannerService.getById(id);
        
        return optionalBanner.map(ResponseEntity::ok)
                             .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // ======================================================================
    // 3. CREATE (POST /api/banners)
    // ======================================================================
    /**
     * Tạo mới một banner. Dữ liệu JSON được gửi trong Body.
     */
    @PostMapping
    public ResponseEntity<Banner> createBanner(@RequestBody Banner banner) {
        // ID thường là null khi tạo mới, service.save() sẽ insert
        Banner savedBanner = bannerService.save(banner);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedBanner);
    }

    // ======================================================================
    // 4. UPDATE (PUT /api/banners/{id})
    // ======================================================================
    /**
     * Cập nhật banner theo ID.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Banner> updateBanner(@PathVariable Long id, @RequestBody Banner updatedBanner) {
        // Đảm bảo ID của đối tượng cập nhật được set (để service.save() thực hiện update)
        if (bannerService.getById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        updatedBanner.setId(id);
        Banner savedBanner = bannerService.save(updatedBanner); // service.save() sẽ update nếu ID tồn tại
        return ResponseEntity.ok(savedBanner);
    }

    // ======================================================================
    // 5. DELETE (DELETE /api/banners/{id})
    // ======================================================================
    /**
     * Xóa banner theo ID.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBanner(@PathVariable Long id) {
        if (bannerService.getById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        bannerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}