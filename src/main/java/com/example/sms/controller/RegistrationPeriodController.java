package com.example.sms.controller;

import com.example.sms.dto.RegistrationStatusResponse;
import com.example.sms.model.RegistrationPeriod;
import com.example.sms.repository.RegistrationPeriodRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Optional;

@RestController
@RequestMapping("/api/registration-periods")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class RegistrationPeriodController {

    @Autowired
    private RegistrationPeriodRepository periodRepo;

    @GetMapping("/check")
    public RegistrationStatusResponse checkStatus() {
        LocalDateTime now = LocalDateTime.now();
        
        // Tìm đợt đăng ký đang active và trong thời gian cho phép
        // Lưu ý: Anh cần thêm method này vào Repository (xem bước dưới)
        Optional<RegistrationPeriod> activePeriod = periodRepo.findAll().stream()
                .filter(p -> p.isActive() && 
                             now.isAfter(p.getStartTime()) && 
                             now.isBefore(p.getEndTime()))
                .findFirst();

        if (activePeriod.isPresent()) {
            return new RegistrationStatusResponse(true, activePeriod.get());
        } else {
            return new RegistrationStatusResponse(false, null);
        }
    }
}