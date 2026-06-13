package com.example.sms.controller;

import com.example.sms.dto.ActivityDTO;
import com.example.sms.model.Activity;
import com.example.sms.model.ActivityRegistration;
import com.example.sms.model.Student;
import com.example.sms.repository.ActivityRegistrationRepository;
import com.example.sms.repository.ActivityRepository;
import com.example.sms.repository.StudentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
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

    // 1. LẤY TẤT CẢ HOẠT ĐỘNG KÈM TRẠNG THÁI (Dùng studentCode)
    @GetMapping("/upcoming-with-status/{studentCode}")
    public ResponseEntity<List<ActivityDTO>> getUpcomingWithStatus(@PathVariable String studentCode) {
        // Tìm student theo code
        Student student = studentRepo.findByStudentCode(studentCode)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên code: " + studentCode));

        // Lấy tất cả hoạt động (bao gồm cả UPCOMING, ONGOING, COMPLETED) để hiển thị lịch sử
        List<Activity> activities = activityRepo.findAll();
        
        // Lấy danh sách ID các hoạt động sinh viên đã đăng ký
        List<Long> registeredIds = registrationRepo.findByStudentId(student.getId())
                .stream()
                .map(reg -> reg.getActivity().getId())
                .toList();

        // Chuyển sang DTO và xử lý logic expired/registered
        List<ActivityDTO> dtos = activities.stream().map(act -> {
            ActivityDTO dto = new ActivityDTO(act);
            dto.setRegistered(registeredIds.contains(act.getId()));
            
            // Logic: Nếu đã qua ngày bắt đầu HOẶC trạng thái là COMPLETED thì coi như hết hạn
            boolean isExpired = act.getStartDate().isBefore(LocalDateTime.now()) 
                                || "COMPLETED".equals(act.getStatus());
            dto.setExpired(isExpired);
            
            return dto;
        }).toList();

        return ResponseEntity.ok(dtos);
    }

    // 2. ĐĂNG KÝ HOẠT ĐỘNG (Dùng studentCode)
    @PostMapping("/register/{activityId}/{studentCode}")
    public ResponseEntity<?> register(@PathVariable Long activityId, @PathVariable String studentCode) {
        Student student = studentRepo.findByStudentCode(studentCode)
                .orElseThrow(() -> new RuntimeException("Sinh viên không tồn tại"));
        
        Activity activity = activityRepo.findById(activityId)
                .orElseThrow(() -> new RuntimeException("Hoạt động không tồn tại"));

        // CHẶN 1: Nếu hoạt động đã kết thúc/quá hạn
        if (activity.getStartDate().isBefore(LocalDateTime.now()) || "COMPLETED".equals(activity.getStatus())) {
            return ResponseEntity.badRequest().body("Hoạt động này đã kết thúc hoặc quá hạn đăng ký!");
        }

        // CHẶN 2: Nếu đã đăng ký rồi
        if (registrationRepo.findByStudentIdAndActivityId(student.getId(), activityId).isPresent()) {
            return ResponseEntity.badRequest().body("Bạn đã đăng ký hoạt động này rồi!");
        }

        // CHẶN 3: Kiểm tra sĩ số (Nếu có)
        long currentReg = registrationRepo.countByActivityId(activityId);
        if (activity.getMaxParticipants() != null && currentReg >= activity.getMaxParticipants()) {
            return ResponseEntity.badRequest().body("Hoạt động này đã đủ số lượng người tham gia!");
        }

        ActivityRegistration reg = new ActivityRegistration();
        reg.setActivity(activity);
        reg.setStudent(student);
        reg.setStatus("REGISTERED");
        reg.setRegisteredAt(LocalDateTime.now());
        
        registrationRepo.save(reg);
        return ResponseEntity.ok("Đăng ký thành công!");
    }

    // 3. HỦY ĐĂNG KÝ (Dùng studentCode)
    @DeleteMapping("/unregister/{activityId}/{studentCode}")
    public ResponseEntity<?> unregister(@PathVariable Long activityId, @PathVariable String studentCode) {
        Student student = studentRepo.findByStudentCode(studentCode)
                .orElseThrow(() -> new RuntimeException("Sinh viên không tồn tại"));

        ActivityRegistration reg = registrationRepo.findByStudentIdAndActivityId(student.getId(), activityId)
                .orElseThrow(() -> new RuntimeException("Bạn chưa đăng ký hoạt động này"));
        
        // CHẶN: Nếu đã điểm danh (ATTENDED) thì không được hủy để tránh gian lận điểm
        if ("ATTENDED".equals(reg.getStatus())) {
            return ResponseEntity.badRequest().body("Không thể hủy hoạt động đã được điểm danh tích lũy điểm!");
        }

        registrationRepo.delete(reg);
        return ResponseEntity.ok("Đã hủy đăng ký thành công!");
    }

    // 4. LẤY TẤT CẢ (Cho Admin - Giữ nguyên logic cũ nếu cần)
    @GetMapping("/upcoming")
    public List<Activity> getUpcoming() {
        return activityRepo.findByStatus("UPCOMING");
    }
}