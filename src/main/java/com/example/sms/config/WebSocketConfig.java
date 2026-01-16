package com.example.sms.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // /topic dùng cho thông báo chung toàn trường (isGlobal = true)
        // /queue dùng cho thông báo riêng cho từng sinh viên
        config.enableSimpleBroker("/topic", "/queue");
        config.setApplicationDestinationPrefixes("/app");
        // Tiền tố bắt buộc để gửi tin nhắn đích danh (User-specific)
        config.setUserDestinationPrefix("/user");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Endpoint để React kết nối tới
        registry.addEndpoint("/ws-gs-guide")
                .setAllowedOrigins("http://localhost:5173") // Cổng React của anh
                .withSockJS();
    }
}