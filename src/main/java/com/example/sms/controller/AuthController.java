package com.example.sms.controller;

import com.example.sms.model.User;
import com.example.sms.repository.UserRepository;
import com.example.sms.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

 @PostMapping("/login")
public ResponseEntity<?> login(@RequestBody LoginRequest request) {
    System.out.println(">>> Đang đăng nhập cho user: " + request.getUsername());
    try {
        Optional<User> optionalUser = userRepository.findByUsername(request.getUsername());
        
        if (optionalUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Username not found"));
        }

        User user = optionalUser.get();
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Incorrect password"));
        }

        // Tạo Token JWT
        String token = JwtUtil.generateToken(user.getUsername());

        // TRẢ VỀ DỮ LIỆU
        Map<String, Object> res = new HashMap<>(); 
        res.put("token", token);
        res.put("username", user.getUsername());
        res.put("role", user.getRole());

        // 🔥 PHẦN QUAN TRỌNG: Lấy fullName để tránh lỗi null ở React
        // Nếu user có liên kết với Student thì lấy tên Student, không thì lấy tên User
        if (user.getStudent() != null) {
            res.put("fullName", user.getStudent().getFullName());
        } else {
            res.put("fullName", user.getUsername()); // Cho Admin
        }

        return ResponseEntity.ok(res);

    } catch (Exception e) {
        e.printStackTrace();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
    }
}

    public static class LoginRequest {
        private String username;
        private String password;
        public LoginRequest() {}
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }
}