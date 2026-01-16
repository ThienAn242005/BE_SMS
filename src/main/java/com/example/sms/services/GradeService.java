package com.example.sms.services;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import com.example.sms.dto.PerformanceSummaryDTO;
import com.example.sms.dto.SemesterGradeDTO;
import com.example.sms.dto.SubjectGradeDTO;
import com.example.sms.dto.TrainingGradeDTO;
import com.example.sms.model.Grade;
import com.example.sms.model.Student;
import com.example.sms.repository.GradeRepository;
import com.example.sms.repository.StudentRepository;

@Service
public class GradeService {

    private final GradeRepository repo;
    private final StudentRepository studentRepository;

    private static final double ASSIGNMENT_WEIGHT = 0.3;
    private static final double MIDTERM_WEIGHT = 0.3;
    private static final double FINALTERM_WEIGHT = 0.4;

    public GradeService(GradeRepository repo, StudentRepository studentRepository) {
        this.repo = repo;
        this.studentRepository = studentRepository;
    }

    public List<Grade> getAll() {
        return repo.findAll();
    }

    public Optional<Grade> getById(Long id) {
        return repo.findById(id);
    }
    public List<Grade> getGradesByStudent(Long studentId) {
    // Gọi hàm có filter theo ID thay vì findAll()
    return repo.findByStudentId(studentId);
}

    public List<SemesterGradeDTO> getGradesGroupedBySemester(Long studentId) {
        List<Grade> allGrades = repo.findByStudentId(studentId);

        Map<String, List<SubjectGradeDTO>> groupedMap = allGrades.stream()
                .collect(Collectors.groupingBy(
                        g -> (g.getCourse() != null && g.getCourse().getSemester() != null)
                                ? g.getCourse().getSemester().getName()
                                : "Chưa xác định",
                        Collectors.mapping(g -> {
                            Double s = (g.getScore() != null) ? g.getScore()
                                    : calculateTotalScore(g.getAssignment(), g.getMidTerm(), g.getFinalTerm());

                            // CẬP NHẬT: Lấy Tên và Tín chỉ từ Subject thông qua Course
                            String name = (g.getCourse() != null && g.getCourse().getSubject() != null)
                                    ? g.getCourse().getSubject().getSubjectName()
                                    : "N/A";
                            int credit = (g.getCourse() != null && g.getCourse().getSubject() != null)
                                    ? g.getCourse().getSubject().getCredit()
                                    : 0;

                            return new SubjectGradeDTO(name, credit, s);
                        }, Collectors.toList())));

        return groupedMap.entrySet().stream()
                .map(entry -> new SemesterGradeDTO(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }

    public List<TrainingGradeDTO> getSimpleGrades(Long studentId) {
        return repo.findByStudentId(studentId).stream()
                .map(g -> new TrainingGradeDTO(
                        (g.getCourse() != null && g.getCourse().getSemester() != null)
                                ? g.getCourse().getSemester().getName()
                                : "N/A",
                        (g.getCourse() != null && g.getCourse().getSubject() != null)
                                ? g.getCourse().getSubject().getCredit()
                                : 0,
                        (g.getScore() != null) ? g.getScore() : 0.0))
                .collect(Collectors.toList());
    }

    public PerformanceSummaryDTO getPerformanceSummary(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        int required = (student.getProgram() != null) ? student.getProgram().getRequiredCredits() : 0;
        List<Grade> allGrades = repo.findByStudentId(studentId);

        // CẬP NHẬT: Lấy tín chỉ tích lũy từ Subject
        int accumulated = allGrades.stream()
                .filter(g -> g.getScore() != null && g.getScore() >= 4.0)
                .mapToInt(g -> (g.getCourse() != null && g.getCourse().getSubject() != null)
                        ? g.getCourse().getSubject().getCredit()
                        : 0)
                .sum();

        double avgGpa4 = allGrades.stream()
                .filter(g -> g.getGpa4() != null)
                .mapToDouble(Grade::getGpa4)
                .average()
                .orElse(0.0);

        return new PerformanceSummaryDTO(
                studentId,
                required,
                accumulated,
                Math.max(0, required - accumulated),
                Math.round(avgGpa4 * 100.0) / 100.0);
    }

    public Grade save(Grade g) {
        Double totalScore = calculateTotalScore(g.getAssignment(), g.getMidTerm(), g.getFinalTerm());
        g.setScore(totalScore);
        g.setGpa4(calculateGpa4(totalScore));
        g.setGradeLetter(calculateGradeLetter(totalScore));
        return repo.save(g);
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }

    private Double calculateTotalScore(Double assignment, Double midTerm, Double finalTerm) {
        double a = (assignment != null) ? assignment : 0.0;
        double m = (midTerm != null) ? midTerm : 0.0;
        double f = (finalTerm != null) ? finalTerm : 0.0;
        double score = (a * ASSIGNMENT_WEIGHT) + (m * MIDTERM_WEIGHT) + (f * FINALTERM_WEIGHT);
        return Math.round(score * 100.0) / 100.0;
    }

    private Double calculateGpa4(Double totalScore) {
        if (totalScore == null)
            return 0.0;
        if (totalScore >= 9.0)
            return 4.0;
        if (totalScore >= 8.5)
            return 3.7;
        if (totalScore >= 8.0)
            return 3.5;
        if (totalScore >= 7.0)
            return 3.0;
        if (totalScore >= 6.5)
            return 2.5;
        if (totalScore >= 5.5)
            return 2.0;
        if (totalScore >= 4.0)
            return 1.0;
        return 0.0;
    }

    private String calculateGradeLetter(Double totalScore) {
        if (totalScore == null)
            return "F";
        if (totalScore >= 9.0)
            return "A+";
        if (totalScore >= 8.5)
            return "A";
        if (totalScore >= 8.0)
            return "B+";
        if (totalScore >= 7.0)
            return "B";
        if (totalScore >= 6.5)
            return "C+";
        if (totalScore >= 5.5)
            return "C";
        if (totalScore >= 5.0)
            return "D+";
        if (totalScore >= 4.0)
            return "D";
        return "F";
    }
}