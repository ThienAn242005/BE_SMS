package com.example.sms.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.io.Encoders; // Thêm import này
import io.jsonwebtoken.io.Decoders; // Thêm import này

import java.security.Key;
import java.util.Date;

public class JwtUtil {
    // Chuỗi 32 ký tự ban đầu (256 bit)
    private static final String ORIGINAL_SECRET_STRING = "01234567890123456789012345678901"; 
    
    // **BƯỚC 1: MÃ HÓA CHUỖI GỐC SANG BASE64**
    // Key JWT hiện đại thường yêu cầu là chuỗi Base64.
    private static final String SECRET_KEY = Encoders.BASE64.encode(ORIGINAL_SECRET_STRING.getBytes());
    
    // **BƯỚC 2: GIẢI MÃ VÀ TẠO KEY**
    // Giải mã Base64 trước khi tạo Key. Đây là cách chuẩn để đảm bảo tính toàn vẹn chữ ký.
    private static final Key key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET_KEY)); // <-- ĐÂY LÀ KHẮC PHỤC CHÍNH

    private static final long EXPIRATION = 24 * 60 * 60 * 1000; // 1 day

    public static String generateToken(String username) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public static Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}