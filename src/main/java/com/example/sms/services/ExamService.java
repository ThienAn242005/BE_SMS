// ExamService.java
package com.example.sms.services;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.sms.model.AcademicTerm;
import com.example.sms.model.Exam;
import com.example.sms.repository.AcademicTermRepository;
import com.example.sms.repository.ExamRepository;

@Service
public class ExamService {
    @Autowired private AcademicTermRepository termRepo;
    private final ExamRepository repo;
    public ExamService(ExamRepository repo) { this.repo = repo; }
    public List<Exam> getAll() { return repo.findAll(); }
    public Optional<Exam> getById(Long id) { return repo.findById(id); }
    public Exam save(Exam exam) {
        // 1. Lấy thông tin đợt học (Term)
        AcademicTerm term = termRepo.findById(exam.getAcademicTerm().getId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đợt học!"));

        LocalDate examDate = exam.getExamDate();
        LocalDate termEnd = term.getEndDate();

        // 2. Chốt chặn: Ngày thi phải nằm trong phạm vi của Term
        if (examDate.isBefore(term.getStartDate()) || examDate.isAfter(termEnd)) {
            throw new RuntimeException("Lỗi: Ngày thi nằm ngoài phạm vi thời gian của đợt học!");
        }

        // 3. LOGIC QUAN TRỌNG: Kiểm tra ngày thi có thuộc tuần cuối cùng không
        // Tính ngày đầu tiên của tuần cuối cùng (EndDate trừ đi 6 ngày)
        LocalDate startOfFinalWeek = termEnd.minusDays(6); 

        if (examDate.isBefore(startOfFinalWeek)) {
            long weeksEarly = ChronoUnit.WEEKS.between(examDate, termEnd);
            throw new RuntimeException("Lỗi: Ngày thi " + examDate + " không thuộc tuần cuối của đợt học. " +
                    "Ngày thi sớm nhất phải từ: " + startOfFinalWeek);
        }

        return repo.save(exam);
    }
    public void delete(Long id) { repo.deleteById(id); }
    public List<Exam> getExamsByStudent(Long studentId) {
    return repo.findExamsByStudentId(studentId);
}
}
