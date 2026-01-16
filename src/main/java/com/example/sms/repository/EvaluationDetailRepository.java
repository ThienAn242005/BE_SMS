package com.example.sms.repository;

import com.example.sms.model.EvaluationDetail;
import com.example.sms.model.StudentEvaluation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface EvaluationDetailRepository extends JpaRepository<EvaluationDetail, Long> {
    // Lấy toàn bộ các dòng chi tiết của một phiếu đánh giá
    List<EvaluationDetail> findByEvaluationId(Long evaluationId);
    
    // Tìm chi tiết của một tiêu chí cụ thể trong một phiếu
    Optional<EvaluationDetail> findByEvaluationIdAndCriteriaId(Long evaluationId, Long criteriaId);

    
}