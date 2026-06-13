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
        this.registrationRepo = registrationRepo;
    }

    public StudentEvaluation getOrInitEvaluation(String studentCode, Long semesterId) {
        List<StudentEvaluation> existing = evaluationRepo.findAllByStudentStudentCodeAndSemesterId(studentCode, semesterId);
        
        if (!existing.isEmpty()) {
            return updateTotals(existing.get(0).getId());
        }

        Student student = studentRepo.findByStudentCode(studentCode)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên: " + studentCode));
        Semester semester = semesterRepo.findById(semesterId).orElseThrow();

        StudentEvaluation virtualEval = new StudentEvaluation();
        virtualEval.setStudent(student);
        virtualEval.setSemester(semester);
        virtualEval.setStatus("NEW"); 
        return virtualEval;
    }

    private int calculateActivityPoints(Long studentId, Long criteriaId, Long semesterId) {
        List<ActivityRegistration> attendedRegs = registrationRepo
            .findByStudentIdAndActivity_CriteriaIdAndActivity_SemesterId(studentId, criteriaId, semesterId);

        int total = attendedRegs.stream()
                .filter(r -> "ATTENDED".equals(r.getStatus()))
                .mapToInt(r -> r.getActivity().getPoint())
                .sum();

        TrainingCriteria criteria = criteriaRepo.findById(criteriaId).orElse(null);
        if (criteria == null) return 0;

        return Math.min(total, criteria.getMaxPoint());
    }

    @Transactional
    public StudentEvaluation syncSystemPoints(Long evaluationId) {
        StudentEvaluation eval = evaluationRepo.findById(evaluationId).orElseThrow();
        List<EvaluationDetail> details = detailRepo.findByEvaluationId(evaluationId);

        for (EvaluationDetail detail : details) {
            processAutoPoints(detail, detail.getCriteria(), eval.getStudent(), eval.getSemester());
            detailRepo.save(detail);
        }
        
        return updateTotals(evaluationId);
    }


    @Transactional
    public StudentEvaluation saveEvaluation(String studentCode, Long semesterId, List<EvaluationDetail> clientDetails) {
        List<StudentEvaluation> existing = evaluationRepo.findAllByStudentStudentCodeAndSemesterId(studentCode, semesterId);
        StudentEvaluation evaluation;

        if (existing.isEmpty()) {
            Student student = studentRepo.findByStudentCode(studentCode).orElseThrow();
            evaluation = new StudentEvaluation();
            evaluation.setStudent(student);
            evaluation.setSemester(semesterRepo.findById(semesterId).orElseThrow());
            evaluation.setStatus("DRAFT");
            evaluation = evaluationRepo.save(evaluation);
            
            initDetailsFromCriteria(evaluation, student);
        } else {
            evaluation = existing.get(0);
        }

        if (clientDetails != null) {
            for (EvaluationDetail clientDetail : clientDetails) {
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

    private void initDetailsFromCriteria(StudentEvaluation evaluation, Student student) {
        List<TrainingCriteria> criteriaList = criteriaRepo.findAll();
        for (TrainingCriteria criteria : criteriaList) {
            EvaluationDetail detail = new EvaluationDetail();
            detail.setEvaluation(evaluation);
            detail.setCriteria(criteria);

            processAutoPoints(detail, criteria, student, evaluation.getSemester());
            
            detailRepo.save(detail);
        }
    }

    private void processAutoPoints(EvaluationDetail detail, TrainingCriteria criteria, Student student, Semester semester) {
        Long studentId = student.getId();
        String studentCode = student.getStudentCode();
        String semesterName = semester.getName();
        Long semesterId = semester.getId();

        if ("I.1".equals(criteria.getSection())) {
            double gpa = getGpaFromSystem(studentCode, semesterName);
            int p = calculateGradePoint(gpa);
            detail.setStudentPoint(p);
            detail.setDeptPoint(p);
            detail.setStudentNote("GPA hệ 10: " + gpa);
        } 
        else if ("II.3".equals(criteria.getSection())) {
            boolean isPaid = paymentService.isSemesterPaid(studentId, semesterName);
            int p = isPaid ? 5 : -5;
            detail.setStudentPoint(p);
            detail.setDeptPoint(p);
            detail.setStudentNote(isPaid ? "Đã đóng học phí" : "Nợ học phí");
        }
        else if (criteria.getSection().startsWith("III") || 
                 criteria.getSection().startsWith("IV") || 
                 criteria.getSection().startsWith("V")) {
            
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

        int studentTotal = details.stream()
                .mapToInt(d -> d.getStudentPoint() != null ? d.getStudentPoint() : 0)
                .sum();

        eval.setTotalPointStudent(Math.min(100, studentTotal));
        
        return evaluationRepo.save(eval);
    }

    private double getGpaFromSystem(String studentCode, String semesterName) {
        List<TrainingGradeDTO> allGrades = gradeService.getSimpleGrades(studentCode);
        
        double totalWeighted = 0; 
        int totalCredits = 0;

        for (TrainingGradeDTO g : allGrades) {
            if (semesterName.equalsIgnoreCase(g.getSemesterName())) {
                totalWeighted += (g.getScore() * g.getCredit());
                totalCredits += g.getCredit();
            }
        }

        if (totalCredits == 0) return 0.0;
        
        double rawGpa = totalWeighted / totalCredits;
        return Math.round(rawGpa * 100.0) / 100.0;
    }

    private int calculateGradePoint(double gpa) {
        if (gpa >= 9.0) return 20;
        if (gpa >= 8.0) return 18;
        if (gpa >= 6.5) return 10;
        if (gpa >= 5.0) return 7;
        return 0;
    }
}