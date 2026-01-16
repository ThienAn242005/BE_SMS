package com.example.sms.repository;

import com.example.sms.model.TrainingCriteria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TrainingCriteriaRepository extends JpaRepository<TrainingCriteria, Long> {
    // Tìm các tiêu chí gốc (Mục I, II, III...)
    List<TrainingCriteria> findByParentIsNull();
    
    // Tìm tiêu chí theo mã mục (Ví dụ: "I.1")
    Optional<TrainingCriteria> findBySection(String section);
}