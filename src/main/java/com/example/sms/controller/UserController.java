package com.example.sms.controller;

import com.example.sms.model.User;
import com.example.sms.services.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/api/users")
// THÊM CORS VÀO ĐÂY ĐỂ REACT GỌI ĐƯỢC
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true") 
public class UserController {
    private final UserService service;

    public UserController(UserService service) { this.service = service; }

    @GetMapping("/all") // Đổi thành /all để khớp với frontend mình viết lúc nãy
    public List<User> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getById(@PathVariable Long id) {
        return service.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/add") // Đổi thành /add cho rõ ràng
    public User create(@RequestBody User user) {
        return service.save(user);
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> update(@PathVariable Long id, @RequestBody User user) {
        return service.getById(id).map(existing -> {
            existing.setUsername(user.getUsername());
            // Chỉ update password nếu React có gửi pass mới về
            if (user.getPassword() != null && !user.getPassword().isEmpty()) {
                existing.setPassword(user.getPassword());
            }
            existing.setFullName(user.getFullName());
            existing.setEmail(user.getEmail());
            existing.setPhone(user.getPhone());
            existing.setRole(user.getRole());
            existing.setAddress(user.getAddress());
            existing.setEnabled(user.isEnabled());
            return ResponseEntity.ok(service.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok().build();
    }

    // --- Upload Avatar giữ nguyên logic của bro ---
    @PostMapping("/upload-avatar/{id}")
    public ResponseEntity<String> uploadAvatar(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        return service.getById(id).map(user -> {
            if (file.isEmpty()) return ResponseEntity.badRequest().body("File is empty");
            try {
                String uploadDir = "uploads/avatars/";
                File dir = new File(uploadDir);
                if (!dir.exists()) dir.mkdirs();

                String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
                Path filePath = Paths.get(uploadDir, fileName);
                file.transferTo(filePath);

                user.setAvatar("/" + uploadDir + fileName);
                service.save(user);
                return ResponseEntity.ok(user.getAvatar());
            } catch (Exception e) {
                return ResponseEntity.status(500).body("Could not upload file");
            }
        }).orElse(ResponseEntity.notFound().build());
    }
}