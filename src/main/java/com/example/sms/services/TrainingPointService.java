package com.example.sms.services;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.sms.dto.TrainingGradeDTO;
import com.example.sms.model.*;
import com.example.sms.repository.*;

@Service
public class TrainingPointService {

    private final StudentEvaluationRepository evaluationRepo;
    private final EvaluationDetailRepository detailRepo;
    private final TrainingCriteriaRepository criteriaRepo;
    private final GradeService gradeService;
    private final PaymentService paymentService;
    private final StudentRepository studentRepo;
    private final SemesterRepository semesterRepo;
    private final ActivityRegistrationRepository registrationRepo;
    public TrainingPointService(StudentEvaluationRepository evaluationRepo, 
                                EvaluationDetailRepository detailRepo,
                                TrainingCriteriaRepository criteriaRepo,
                                GradeService gradeService,
                                PaymentService paymentService,
                                StudentRepository studentRepo,
                                SemesterRepository semesterRepo,
                                ActivityRegistrationRepository registrationRepo) {
        this.evaluationRepo = evaluationRepo;
        this.detailRepo = detailRepo;
        this.criteriaRepo = criteriaRepo;
        this.gradeService = gradeService;
        this.paymentService = paymentService;
        this.studentRepo = studentRepo;
        this.semesterRepo = semesterRepo;
        this.registrationRepo=registrationRepo;
    }

    /**
     * Lấy phiếu hiện có. Nếu chưa có, trả về dữ liệu ảo (chưa lưu DB) để Frontend hiển thị.
     * Giải quyết lỗi F5 tự tạo bản ghi.
     */
    public StudentEvaluation getOrInitEvaluation(Long studentId, Long semesterId) {
        List<StudentEvaluation> existing = evaluationRepo.findAllByStudentIdAndSemesterId(studentId, semesterId);
        
        if (!existing.isEmpty()) {
            return updateTotals(existing.get(0).getId());
        }

        // Nếu chưa có, tạo Object tạm thời (Virtual) - KHÔNG DÙNG .save() Ở ĐÂY
        Student student = studentRepo.findById(studentId).orElseThrow();
        Semester semester = semesterRepo.findById(semesterId).orElseThrow();

        StudentEvaluation virtualEval = new StudentEvaluation();
        virtualEval.setStudent(student);
        virtualEval.setSemester(semester);
        virtualEval.setStatus("NEW"); // Đánh dấu là phiếu mới, chưa có trong DB
        return virtualEval;
    }

    /**
     * Thực sự lưu phiếu vào Database khi người dùng nhấn "Lưu" hoặc "Nộp"
     */
    // Thêm vào TrainingPointService.java
private int calculateActivityPoints(Long studentId, Long criteriaId, Long semesterId) {
    // 1. Lấy danh sách đăng ký đã điểm danh
    List<ActivityRegistration> attendedRegs = registrationRepo
        .findByStudentIdAndActivity_CriteriaIdAndActivity_SemesterId(studentId, criteriaId, semesterId);

    // 2. Tính tổng điểm, lọc những bản ghi có status là 'ATTENDED'
    int total = attendedRegs.stream()
            .filter(r -> "ATTENDED".equals(r.getStatus()))
            .mapToInt(r -> r.getActivity().getPoint())
            .sum();

    // 3. Lấy khung tiêu chí để biết điểm tối đa cho phép
    TrainingCriteria criteria = criteriaRepo.findById(criteriaId).orElse(null);
    if (criteria == null) return 0;

    // Trả về tổng điểm nhưng không vượt quá mức trần của tiêu chí đó
    return Math.min(total, criteria.getMaxPoint());
}
@Transactional
public StudentEvaluation syncSystemPoints(Long evaluationId) {
    StudentEvaluation eval = evaluationRepo.findById(evaluationId).orElseThrow();
    List<EvaluationDetail> details = detailRepo.findByEvaluationId(evaluationId);

    for (EvaluationDetail detail : details) {
        // Chỉ chạy lại logic cho các mục tự động
        processAutoPoints(detail, detail.getCriteria(), eval.getStudent().getId(), eval.getSemester().getName());
        detailRepo.save(detail);
    }
    
    return updateTotals(evaluationId);
}
// Trong TrainingPointService.java
private int getAutoActivityPoint(Long studentId, Long criteriaId, Long semesterId) {
    // 1. Lấy tất cả các lần điểm danh của SV cho mục này
    List<ActivityRegistration> attendedList = registrationRepo
        .findByStudentIdAndActivity_CriteriaIdAndActivity_SemesterId(studentId, criteriaId, semesterId);

    // 2. Cộng tổng điểm từ các hoạt động có trạng thái 'ATTENDED'
    int total = attendedList.stream()
            .filter(r -> "ATTENDED".equals(r.getStatus()))
            .mapToInt(r -> r.getActivity().getPoint())
            .sum();

    // 3. Lấy criteria từ DB để biết điểm tối đa (Max Point)
    TrainingCriteria criteria = criteriaRepo.findById(criteriaId).orElse(null);
    if (criteria == null) return 0;

    // Trả về tổng điểm nhưng không vượt quá điểm trần của tiêu chí
    return Math.min(total, criteria.getMaxPoint());
}
   @Transactional
public StudentEvaluation saveEvaluation(Long studentId, Long semesterId, List<EvaluationDetail> clientDetails) {
    List<StudentEvaluation> existing = evaluationRepo.findAllByStudentIdAndSemesterId(studentId, semesterId);
    StudentEvaluation evaluation;

    if (existing.isEmpty()) {
        // TẠO MỚI PHIẾU
        evaluation = new StudentEvaluation();
        evaluation.setStudent(studentRepo.findById(studentId).orElseThrow());
        evaluation.setSemester(semesterRepo.findById(semesterId).orElseThrow());
        evaluation.setStatus("DRAFT");
        evaluation = evaluationRepo.save(evaluation);
        
        // CHỈ TẠO CHI TIẾT KHI CHƯA CÓ DÒNG NÀO TRONG DB
        initDetailsFromCriteria(evaluation, studentId);
    } else {
        evaluation = existing.get(0);
    }

    // CẬP NHẬT ĐIỂM (Đây là phần giúp điểm không còn là 0)
    if (clientDetails != null) {
        for (EvaluationDetail clientDetail : clientDetails) {
            // Phải tìm theo ID mà Frontend gửi lên
            if (clientDetail.getId() != null) {
                detailRepo.findById(clientDetail.getId()).ifPresent(dbDetail -> {
                    dbDetail.setStudentPoint(clientDetail.getStudentPoint());
                    dbDetail.setStudentNote(clientDetail.getStudentNote());
                    detailRepo.save(dbDetail);
                });
            }
        }
    }

    return updateTotals(evaluation.getId());
}

    private void initDetailsFromCriteria(StudentEvaluation evaluation, Long studentId) {
        List<TrainingCriteria> criteriaList = criteriaRepo.findAll();
        for (TrainingCriteria criteria : criteriaList) {
            EvaluationDetail detail = new EvaluationDetail();
            detail.setEvaluation(evaluation);
            detail.setCriteria(criteria);

            // Tự động tính các mục hệ thống
            processAutoPoints(detail, criteria, studentId, evaluation.getSemester().getName());
            
            detailRepo.save(detail);
        }
    }

    private void processAutoPoints(EvaluationDetail detail, TrainingCriteria criteria, Long studentId, String semesterName) {
    Long semesterId = detail.getEvaluation().getSemester().getId();

    // 1. LOGIC TỰ ĐỘNG: Mục I.1 - Điểm học tập (GPA)
    if ("I.1".equals(criteria.getSection())) {
        double gpa = getGpaFromSystem(studentId, semesterName);
        int p = calculateGradePoint(gpa);
        detail.setStudentPoint(p);
        detail.setDeptPoint(p);
        detail.setStudentNote("GPA hệ 10: " + gpa);
    } 
    
    // 2. LOGIC TỰ ĐỘNG: Mục II.3 - Học phí
    else if ("II.3".equals(criteria.getSection())) {
        boolean isPaid = paymentService.isSemesterPaid(studentId, semesterName);
        int p = isPaid ? 5 : -5;
        detail.setStudentPoint(p);
        detail.setDeptPoint(p);
        detail.setStudentNote(isPaid ? "Đã đóng học phí" : "Nợ học phí");
    }

    // 3. LOGIC TỰ ĐỘNG: Các mục III, IV, V (Hoạt động ngoại khóa)
    else if (criteria.getSection().startsWith("III") || 
             criteria.getSection().startsWith("IV") || 
             criteria.getSection().startsWith("V")) {
        
        // Gọi hàm helper để tính tổng điểm từ các hoạt động 'ATTENDED'
        int activityPoints = calculateActivityPoints(studentId, criteria.getId(), semesterId);
        
        if (activityPoints > 0) {
            detail.setStudentPoint(activityPoints);
            detail.setDeptPoint(activityPoints);
            detail.setStudentNote("Hệ thống tự động cộng từ hoạt động đã tham gia.");
        }
    }
}

    @Transactional
    public void updateStudentPoints(List<EvaluationDetail> updatedDetails) {
        for (EvaluationDetail detail : updatedDetails) {
            EvaluationDetail existing = detailRepo.findById(detail.getId()).orElse(null);
            if (existing != null && !"APPROVED".equals(existing.getEvaluation().getStatus())) {
                existing.setStudentPoint(detail.getStudentPoint());
                existing.setStudentNote(detail.getStudentNote());
                detailRepo.save(existing);
            }
        }
    }
    
   @Transactional
public StudentEvaluation updateTotals(Long evaluationId) {
    StudentEvaluation eval = evaluationRepo.findById(evaluationId).orElseThrow();
    List<EvaluationDetail> details = detailRepo.findByEvaluationId(evaluationId);

    // Cộng tổng điểm sinh viên tự chấm
    int studentTotal = details.stream()
            .mapToInt(d -> d.getStudentPoint() != null ? d.getStudentPoint() : 0)
            .sum();

    // Chốt điểm (tối đa 100)
    eval.setTotalPointStudent(Math.min(100, studentTotal));
    
    // Đừng quên lưu lại eval
    return evaluationRepo.save(eval);
}

    private double getGpaFromSystem(Long studentId, String semesterName) {
        List<TrainingGradeDTO> allGrades = gradeService.getSimpleGrades(studentId);
        double totalWeighted = 0; int totalCredits = 0;
        for (TrainingGradeDTO g : allGrades) {
            if (semesterName.equals(g.getSemesterName())) {
                totalWeighted += (g.getScore() * g.getCredit());
                totalCredits += g.getCredit();
            }
        }
        return totalCredits == 0 ? 0.0 : Math.round((totalWeighted / totalCredits) * 100.0) / 100.0;
    }

    private int calculateGradePoint(double gpa) {
        if (gpa >= 9.0) return 20;
        if (gpa >= 8.0) return 18;
        if (gpa >= 6.25) return 10;
        if (gpa >= 5.0) return 7;
        return 0;
    }
}