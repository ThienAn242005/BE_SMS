package com.example.sms.services;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    // Trọng số điểm (Dễ dàng thay đổi khi cần)
    private static final double ASSIGNMENT_WEIGHT = 0.3;
    private static final double MIDTERM_WEIGHT = 0.3;
    private static final double FINALTERM_WEIGHT = 0.4;

    public GradeService(GradeRepository repo, StudentRepository studentRepository) {
        this.repo = repo;
        this.studentRepository = studentRepository;
    }

    // --- CÁC HÀM TRUY XUẤT DỮ LIỆU ---

    public List<Grade> getAll() {
        return repo.findAll();
    }

    public Optional<Grade> getById(Long id) {
        return repo.findById(id);
    }

    public List<Grade> getGradesByStudent(String studentCode) {
        return repo.findByStudentCode(studentCode);
    }

    public List<SemesterGradeDTO> getGradesGroupedBySemester(String studentCode) {
        List<Grade> allGrades = repo.findByStudentCode(studentCode);

        Map<String, List<SubjectGradeDTO>> groupedMap = allGrades.stream()
            .collect(Collectors.groupingBy(
                g -> (g.getCourse() != null && g.getCourse().getSemester() != null)
                    ? g.getCourse().getSemester().getName()
                    : "Chưa xác định",
                Collectors.mapping(g -> {
                    Double s = (g.getScore() != null) ? g.getScore()
                        : calculateTotalScore(g.getAssignment(), g.getMidTerm(), g.getFinalTerm());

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

    public List<TrainingGradeDTO> getSimpleGrades(String studentCode) {
        return repo.findByStudentCode(studentCode).stream()
            .map(g -> new TrainingGradeDTO(
                (g.getCourse() != null && g.getCourse().getSemester() != null)
                    ? g.getCourse().getSemester().getName() : "N/A",
                (g.getCourse() != null && g.getCourse().getSubject() != null)
                    ? g.getCourse().getSubject().getCredit() : 0,
                (g.getScore() != null) ? g.getScore() : 0.0))
            .collect(Collectors.toList());
    }

    public PerformanceSummaryDTO getPerformanceSummary(String studentCode) {
        Student student = studentRepository.findByStudentCode(studentCode)
            .orElseThrow(() -> new RuntimeException("Student not found with code: " + studentCode));

        int required = (student.getProgram() != null) ? student.getProgram().getRequiredCredits() : 0;
        List<Grade> allGrades = repo.findByStudentCode(studentCode);

        int accumulated = 0;
        double totalWeightedGpa4 = 0;
        int gpaCredits = 0;

        for (Grade g : allGrades) {
            if (g.getScore() != null && g.getCourse() != null && g.getCourse().getSubject() != null) {
                int credits = g.getCourse().getSubject().getCredit();
                if (g.getScore() >= 4.0) accumulated += credits;
                if (g.getGpa4() != null) {
                    totalWeightedGpa4 += (g.getGpa4() * credits);
                    gpaCredits += credits;
                }
            }
        }

        double avgGpa4 = (gpaCredits > 0) ? (totalWeightedGpa4 / gpaCredits) : 0.0;
        return new PerformanceSummaryDTO(
            student.getId(), required, accumulated,
            Math.max(0, required - accumulated),
            Math.round(avgGpa4 * 100.0) / 100.0);
    }

    // --- CÁC HÀM THAY ĐỔI DỮ LIỆU ---

    @Transactional
    public Grade save(Grade g) {
        if (g.getStudent() == null || g.getStudent().getStudentCode() == null) {
            throw new RuntimeException("Thiếu mã sinh viên!");
        }

        String code = g.getStudent().getStudentCode();
        Student student = studentRepository.findByStudentCode(code)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy SV!"));

        if (g.getId() == null) {
            boolean exists = repo.existsByStudentStudentCodeAndCourseId(code, g.getCourse().getId());
            if (exists) throw new RuntimeException("Lớp học phần này đã có điểm cho SV " + code);
        }

        Double totalScore = calculateTotalScore(g.getAssignment(), g.getMidTerm(), g.getFinalTerm());
        g.setScore(totalScore);
        g.setGpa4(calculateGpa4(totalScore));
        g.setGradeLetter(calculateGradeLetter(totalScore));
        g.setStudent(student);

        Grade savedGrade = repo.save(g);
        repo.flush(); 

        updateStudentAcademicPerformance(student.getId());
        return savedGrade;
    }

    @Transactional
    public void delete(Long id) {
        repo.findById(id).ifPresent(g -> {
            Long studentId = g.getStudent().getId();
            repo.deleteById(id);
            updateStudentAcademicPerformance(studentId); // Sửa lại tên hàm cho đúng
        });
    }

    private void updateStudentAcademicPerformance(Long studentId) {
        List<Grade> allGrades = repo.findByStudentId(studentId);

        double totalWeightedGpa4 = 0;
        int creditsForGpa = 0;
        int passedCredits = 0;
        int failedCredits = 0;

        for (Grade g : allGrades) {
            if (g.getCourse() != null && g.getCourse().getSubject() != null) {
                int credits = g.getCourse().getSubject().getCredit();
                Double score = g.getScore();

                if (score != null) {
                    if (score >= 4.0) passedCredits += credits;
                    else failedCredits += credits;
                }

                if (g.getGpa4() != null) {
                    totalWeightedGpa4 += (g.getGpa4() * credits);
                    creditsForGpa += credits;
                }
            }
        }

        double finalGpa4 = (creditsForGpa > 0) ? (totalWeightedGpa4 / creditsForGpa) : 0.0;
        final double resultGpa = Math.round(finalGpa4 * 100.0) / 100.0;
        final int finalPassed = passedCredits;
        final int finalFailed = failedCredits;

        studentRepository.findById(studentId).ifPresent(s -> {
            if (s.getAcademic() != null) {
                s.getAcademic().setGpa(resultGpa);
                s.getAcademic().setTotalCredits(finalPassed);
                s.getAcademic().setFailedCredits(finalFailed);
                s.getAcademic().setRank(calculateRankFromGpa4(resultGpa));
                s.getAcademic().setAcademicStatus(finalFailed >= 24 ? "WARNING" : "NORMAL");
                studentRepository.save(s);
            }
        });
    }

    // --- CÁC HÀM TÍNH TOÁN BỔ TRỢ ---

    private String calculateRankFromGpa4(double gpa4) {
        if (gpa4 >= 3.6) return "Xuất sắc";
        if (gpa4 >= 3.2) return "Giỏi";
        if (gpa4 >= 2.5) return "Khá";
        if (gpa4 >= 2.0) return "Trung bình";
        return "Yếu/Kém";
    }

    private Double calculateTotalScore(Double assignment, Double midTerm, Double finalTerm) {
        double a = (assignment != null) ? assignment : 0.0;
        double m = (midTerm != null) ? midTerm : 0.0;
        double f = (finalTerm != null) ? finalTerm : 0.0;
        double score = (a * ASSIGNMENT_WEIGHT) + (m * MIDTERM_WEIGHT) + (f * FINALTERM_WEIGHT);
        return Math.round(score * 100.0) / 100.0;
    }

    private Double calculateGpa4(Double totalScore) {
        if (totalScore == null) return 0.0;
        if (totalScore >= 9.0) return 4.0;
        if (totalScore >= 8.5) return 3.7;
        if (totalScore >= 8.0) return 3.5;
        if (totalScore >= 7.0) return 3.0;
        if (totalScore >= 6.5) return 2.5;
        if (totalScore >= 5.5) return 2.0;
        if (totalScore >= 4.0) return 1.0;
        return 0.0;
    }

    private String calculateGradeLetter(Double totalScore) {
        if (totalScore == null) return "F";
        if (totalScore >= 9.0) return "A+";
        if (totalScore >= 8.5) return "A";
        if (totalScore >= 8.0) return "B+";
        if (totalScore >= 7.0) return "B";
        if (totalScore >= 6.5) return "C+";
        if (totalScore >= 5.5) return "C";
        if (totalScore >= 5.0) return "D+";
        if (totalScore >= 4.0) return "D";
        return "F";
    }
}