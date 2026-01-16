package com.example.sms.repository;
import com.example.sms.model.RegistrationPeriod;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;

public interface RegistrationPeriodRepository extends JpaRepository<RegistrationPeriod, Long> {
    // Kiểm tra xem có đợt nào đang Active và thời gian hiện tại nằm trong khoảng Start - End
    boolean existsByActiveTrueAndStartTimeBeforeAndEndTimeAfter(LocalDateTime now1, LocalDateTime now2);
}
