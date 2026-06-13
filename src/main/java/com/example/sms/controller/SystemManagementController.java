package com.example.sms.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.sms.services.EnrollmentService;

@RestController
@RequestMapping("/api/admin/system")
public class SystemManagementController {

    @Autowired
    private EnrollmentService enrollmentService;

    @PostMapping("/scan-debtors")
    public ResponseEntity<String> triggerScan() {
        enrollmentService.scanAndLockDebtors();
        return ResponseEntity.ok("Đã quét và khóa các tài khoản nợ phí thành công!");
    }
}
