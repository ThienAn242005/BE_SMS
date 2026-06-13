package com.example.sms.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import java.security.Key;
import java.util.Date;

public class JwtUtil {
    // Chuỗi bí mật (Phải đủ 32 ký tự trở lên cho HS256)
    private static final String SECRET_STRING = "01234567890123456789012345678901234567890123456789"; 
    
    // Tạo Key một lần duy nhất từ chuỗi byte
    private static final Key key = Keys.hmacShaKeyFor(SECRET_STRING.getBytes());

    private static final long EXPIRATION = 24 * 60 * 60 * 1000; // 1 ngày

    // SỬA LẠI: Dùng Key object để ký cho đồng bộ
    public static String generateToken(String username, String role) {
        return Jwts.builder()
                .claim("role", role) // Nạp role vào claim
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(key, SignatureAlgorithm.HS256) // Dùng KEY object thay vì String
                .compact();
    }

    public static Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key) // Dùng chung KEY object ở trên
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}