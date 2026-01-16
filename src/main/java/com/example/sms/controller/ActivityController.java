package com.example.sms.controller;

import com.example.sms.dto.ActivityDTO;
import com.example.sms.model.Activity;
import com.example.sms.model.ActivityRegistration;
import com.example.sms.repository.ActivityRegistrationRepository;
import com.example.sms.repository.ActivityRepository;
import com.example.sms.repository.StudentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/activities")
@CrossOrigin(origins = "http://localhost:5173")
public class ActivityController {

    private final ActivityRepository activityRepo;
    private final ActivityRegistrationRepository registrationRepo;
    private final StudentRepository studentRepo;

    public ActivityController(ActivityRepository activityRepo, 
                              ActivityRegistrationRepository registrationRepo, 
                              StudentRepository studentRepo) {
        this.activityRepo = activityRepo;
        this.registrationRepo = registrationRepo;
        this.studentRepo = studentRepo;
    }

    // Lấy tất cả hoạt động sắp diễn ra
    @GetMapping("/upcoming")
    public List<Activity> getUpcoming() {
        return activityRepo.findByStatus("UPCOMING");
    }

    // Sinh viên đăng ký hoạt động
    @PostMapping("/register/{activityId}/{studentId}")
    public ResponseEntity<?> register(@PathVariable Long activityId, @PathVariable Long studentId) {
        // Kiểm tra xem đã đăng ký chưa
        if (registrationRepo.findByStudentIdAndActivityId(studentId, activityId).isPresent()) {
            return ResponseEntity.badRequest().body("Bạn đã đăng ký hoạt động này rồi!");
        }

        ActivityRegistration reg = new ActivityRegistration();
        reg.setActivity(activityRepo.findById(activityId).orElseThrow());
        reg.setStudent(studentRepo.findById(studentId).orElseThrow());
        reg.setStatus("REGISTERED");
        
        registrationRepo.save(reg);
        return ResponseEntity.ok("Đăng ký thành công!");
    }
    @DeleteMapping("/unregister/{activityId}/{studentId}")
public ResponseEntity<?> unregister(@PathVariable Long activityId, @PathVariable Long studentId) {
    ActivityRegistration reg = registrationRepo.findByStudentIdAndActivityId(studentId, activityId)
            .orElseThrow(() -> new RuntimeException("Bạn chưa đăng ký hoạt động này"));
    
    // Chỉ cho phép hủy nếu chưa điểm danh (status là REGISTERED)
    if ("ATTENDED".equals(reg.getStatus())) {
        return ResponseEntity.badRequest().body("Không thể hủy hoạt động đã điểm danh!");
    }

    registrationRepo.delete(reg);
    return ResponseEntity.ok("Đã hủy đăng ký thành công!");
}

// 2. API lấy danh sách hoạt động kèm trạng thái đăng ký (Nâng cao)
@GetMapping("/upcoming-with-status/{studentId}")
public ResponseEntity<List<ActivityDTO>> getUpcomingWithStatus(@PathVariable Long studentId) {
    // 1. Lấy tất cả hoạt động sắp tới
    List<Activity> activities = activityRepo.findByStatus("UPCOMING");
    
    // 2. Lấy danh sách ID các hoạt động mà sinh viên này ĐÃ đăng ký
    List<Long> registeredActivityIds = registrationRepo.findByStudentId(studentId)
            .stream()
            .map(reg -> reg.getActivity().getId())
            .toList();

    // 3. Chuyển đổi sang DTO và gán trạng thái true/false
    List<ActivityDTO> dtos = activities.stream().map(act -> {
        ActivityDTO dto = new ActivityDTO(act);
        dto.setRegistered(registeredActivityIds.contains(act.getId()));
        return dto;
    }).toList();

    return ResponseEntity.ok(dtos);
}
}