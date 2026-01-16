package com.example.sms.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller // Sử dụng @Controller để Spring tìm kiếm file template HTML
@RequestMapping("/admin")
public class AdminController {

    @GetMapping("/dashboard")
    public String adminDashboard() {
        // Trả về tên file dashboard.html nằm trong thư mục templates/admin/
        // Nếu bạn để file dashboard.html ngay tại thư mục templates thì chỉ cần return "dashboard";
        return "admin/dashboard"; 
    }
}