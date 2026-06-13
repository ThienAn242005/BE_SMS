// SemesterService.java
package com.example.sms.services;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import com.example.sms.model.Semester;
import com.example.sms.repository.SemesterRepository;

import jakarta.transaction.Transactional;

@Service
public class SemesterService {
    private final SemesterRepository repo;
    public SemesterService(SemesterRepository repo) { this.repo = repo; }
    public List<Semester> getAll() { return repo.findAll(); }
    public Optional<Semester> getById(Long id) { return repo.findById(id); }
    public Semester save(Semester s) { return repo.save(s); }
    public void delete(Long id) { repo.deleteById(id); }
    // Giả sử today là LocalDate.now()
// s.getStartDate() phải trả về kiểu LocalDate (không phải String)

public Optional<Semester> getCurrentSemester() {
    LocalDate today = LocalDate.now();
    return repo.findAll().stream()
            .filter(s -> {
                // Đảm bảo getStartDate() và getEndDate() trong Model là kiểu LocalDate
                return !today.isBefore(s.getStartDate()) && !today.isAfter(s.getEndDate());
            })
            .findFirst();
}

    // Đánh dấu thủ công một học kỳ là "Active" (Ưu tiên dùng cho Logic Portal)
    @Transactional
    public void setCurrentSemester(Long id) {
        repo.findAll().forEach(s -> {
            s.setCurrent(s.getId().equals(id));
            repo.save(s);
        });
    }
    // SemesterService.java
@Transactional
public void forceSetCurrentSemester(Long semesterId) {
    // Đặt tất cả về false
    repo.findAll().forEach(s -> s.setCurrent(false));
    
    // Đặt kỳ được chọn thành true
    Semester target = repo.findById(semesterId)
        .orElseThrow(() -> new RuntimeException("Không tìm thấy kỳ này"));
    target.setCurrent(true);
    repo.save(target);
}
}