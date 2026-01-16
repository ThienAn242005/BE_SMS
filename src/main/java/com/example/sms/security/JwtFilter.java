package com.example.sms.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtFilter extends OncePerRequestFilter {

    /**
     * Phương thức này quyết định request nào KHÔNG cần chạy qua bộ lọc JWT.
     * Khi trả về true, filter này sẽ bị bỏ qua hoàn toàn cho request đó.
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getServletPath();
        String method = request.getMethod();

        // 1. Bỏ qua API đăng nhập (vì lúc này chưa có token)
        // 2. Bỏ qua các yêu cầu OPTIONS (CORS Preflight từ React)
        // 3. Bỏ qua trang chủ hoặc tài nguyên tĩnh nếu cần
        return path.equals("/api/login") || 
               method.equals(HttpMethod.OPTIONS.name()) ||
               path.equals("/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // Lấy header Authorization từ request
        String authHeader = request.getHeader("Authorization");
        
        // Kiểm tra xem header có hợp lệ không (phải bắt đầu bằng "Bearer ")
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7); // Cắt bỏ chữ "Bearer " để lấy token
            
            try {
                // Giải mã token để lấy thông tin (Claims)
                Claims claims = JwtUtil.parseToken(token); 
                String username = claims.getSubject();
                
                // Nếu lấy được username và chưa có thông tin xác thực trong SecurityContext
                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    // Tạo đối tượng xác thực cho Spring Security
                    UsernamePasswordAuthenticationToken auth =
                            new UsernamePasswordAuthenticationToken(username, null, Collections.emptyList());
                    
                    // Lưu vào Context để các Controller sau này biết user đã đăng nhập
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
                
            } catch (Exception e) {
                // Nếu token sai, hết hạn... in lỗi ra console để debug
                System.err.println("JWT Validation failed: " + e.getMessage());
                
                // Xóa sạch thông tin xác thực cũ nếu có lỗi
                SecurityContextHolder.clearContext();
                
                // Lưu ý: Không cần ném lỗi ở đây, 
                // Spring Security sẽ tự trả về 401 thông qua AuthenticationEntryPoint
            }
        }

        // Chuyển tiếp request sang filter tiếp theo trong chuỗi bảo mật
        filterChain.doFilter(request, response);
    }
}