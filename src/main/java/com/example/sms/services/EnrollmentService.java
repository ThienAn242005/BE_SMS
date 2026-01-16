package com.example.sms.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.sms.model.*;
import com.example.sms.repository.*;

@Service
public class EnrollmentService {
    private final EnrollmentRepository repo;
    private final PaymentRepository paymentRepo;
    private final CourseRepository courseRepo;
    private final StudentRepository studentRepo;
    private final RegistrationPeriodRepository periodRepo;

    private static final double PRICE_PER_CREDIT = 500000;

    @Autowired
    public EnrollmentService(EnrollmentRepository repo,
            PaymentRepository paymentRepo,
            CourseRepository courseRepo,
            StudentRepository studentRepo,
            RegistrationPeriodRepository periodRepo) {
        this.repo = repo;
        this.paymentRepo = paymentRepo;
        this.courseRepo = courseRepo;
        this.studentRepo = studentRepo;
        this.periodRepo = periodRepo;
    }

    @Transactional
    public Enrollment save(Enrollment e) {
        return repo.save(e);
    }

    private void validateRegistrationPeriod() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        boolean isOpen = periodRepo.existsByActiveTrueAndStartTimeBeforeAndEndTimeAfter(now, now);
        if (!isOpen) {
            throw new Exception("Hệ thống hiện đang đóng đợt đăng ký hoặc đã hết hạn!");
        }
    }

   @Transactional
public Enrollment enrollStudent(Long studentId, Long courseId) throws Exception {
    // 1. KIỂM TRA ĐỢT ĐĂNG KÝ
    validateRegistrationPeriod();

    Course course = courseRepo.findById(courseId)
            .orElseThrow(() -> new Exception("Lớp học phần không tồn tại"));

    Student student = studentRepo.findById(studentId)
            .orElseThrow(() -> new Exception("Sinh viên không tồn tại"));

    Subject targetSubject = course.getSubject();

    // ============================================================
    // MỚI: KIỂM TRA MÔN TIÊN QUYẾT (PREREQUISITES)
    // ============================================================
    Set<Subject> prerequisites = targetSubject.getPrerequisites();
    if (prerequisites != null && !prerequisites.isEmpty()) {
        // Lấy danh sách các môn sinh viên đã hoàn thành (giả sử là các môn đã được Approved)
        List<Enrollment> studentHistory = repo.findByStudentId(studentId);

        for (Subject pre : prerequisites) {
            boolean hasCompleted = studentHistory.stream()
                    .anyMatch(en -> en.getCourse().getSubject().getId().equals(pre.getId()) && en.isApproved());

            if (!hasCompleted) {
                throw new Exception("Lỗi tiên quyết: Bạn phải hoàn thành môn [" + 
                                   pre.getSubjectCode() + " - " + pre.getSubjectName() + 
                                   "] trước khi đăng ký môn này.");
            }
        }
    }
    // ============================================================

    // 2. KIỂM TRA TRÙNG MÔN (SUBJECT) TRONG KỲ HIỆN TẠI
    Long subjectId = targetSubject.getId();
    List<Enrollment> currentEnrollments = repo.findByStudentId(studentId);

    boolean alreadyEnrolledSubject = currentEnrollments.stream()
            .anyMatch(en -> en.getCourse().getSubject().getId().equals(subjectId));
    if (alreadyEnrolledSubject) {
        throw new Exception("Bạn đã đăng ký một lớp khác của môn học này rồi!");
    }

    // 3. KIỂM TRA TRÙNG LỊCH HỌC (TIME CONFLICT)
    List<Schedule> newSchedules = course.getSchedules();
    for (Enrollment existingEn : currentEnrollments) {
        List<Schedule> existingSchedules = existingEn.getCourse().getSchedules();
        for (Schedule newSch : newSchedules) {
            for (Schedule exSch : existingSchedules) {
                if (newSch.getDayOfWeek().equals(exSch.getDayOfWeek())) {
                    if (newSch.getStartTime().isBefore(exSch.getEndTime()) &&
                            newSch.getEndTime().isAfter(exSch.getStartTime())) {
                        throw new Exception("Trùng lịch với môn: " +
                                existingEn.getCourse().getSubject().getSubjectName());
                    }
                }
            }
        }
    }

    // 4. KIỂM TRA SĨ SỐ
    long currentCount = repo.countByCourseId(courseId);
    if (course.getMaxCapacity() != null && currentCount >= course.getMaxCapacity()) {
        throw new Exception("Lớp đã đầy sĩ số (" + course.getMaxCapacity() + ")");
    }

    // 5. TẠO VÀ LƯU ENROLLMENT
    Enrollment enrollment = new Enrollment();
    enrollment.setStudent(student);
    enrollment.setCourse(course);
    enrollment.setSubject(course.getSubject());
    enrollment.setRegistrationDate(LocalDate.now());
    enrollment.setApproved(true);

    Enrollment saved = repo.save(enrollment);
    repo.flush();

    // 6. CẬP NHẬT SĨ SỐ LỚP
    course.setCurrentEnrolled((int) repo.countByCourseId(courseId));
    courseRepo.save(course);

    // 7. ĐỒNG BỘ HỌC PHÍ
    syncPaymentData(studentId);

    return saved;
}

    @Transactional
    public void delete(Long id) {
        // Chặn xóa nếu hết đợt đăng ký
        try {
            validateRegistrationPeriod();
        } catch (Exception ex) {
            throw new RuntimeException(ex.getMessage());
        }

        Enrollment e = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy dữ liệu đăng ký"));

        Long studentId = e.getStudent().getId();
        Course course = e.getCourse();

        repo.deleteById(id);
        repo.flush();

        // Cập nhật lại sĩ số sau khi xóa
        if (course != null) {
            int newCount = (int) repo.countByCourseId(course.getId());
            course.setCurrentEnrolled(newCount);
            courseRepo.save(course);
        }

        syncPaymentData(studentId);
    }

  @Transactional
public void syncPaymentData(Long studentId) {
    List<Enrollment> enrollments = repo.findByStudentId(studentId);

    // 1. Nếu không có môn nào (Xóa hết môn)
    if (enrollments.isEmpty()) {
        paymentRepo.findByStudentId(studentId).forEach(p -> {
            p.setTotalAmount(0.0);
            p.setBalance(0.0); // Reset nợ về 0
            p.setStatus("PAID");
            paymentRepo.save(p);
        });
        return;
    }

    // 2. Tính tổng tiền dựa trên số tín chỉ của các môn đã duyệt
    double totalAmount = enrollments.stream()
            .filter(Enrollment::isApproved)
            .mapToDouble(en -> (en.getCourse() != null && en.getCourse().getSubject() != null)
                    ? en.getCourse().getSubject().getCredit() * PRICE_PER_CREDIT
                    : 0.0)
            .sum();

    // Lấy tên học kỳ từ môn đầu tiên
    String currentSemester = enrollments.get(0).getCourse().getSemester().getName();

    // 3. Tìm hoặc tạo mới Payment
    Payment p = paymentRepo.findByStudentIdAndSemester(studentId, currentSemester)
            .stream().findFirst().orElse(new Payment());

    if (p.getId() == null) {
        p.setStudent(enrollments.get(0).getStudent());
        p.setSemester(currentSemester);
        p.setAmountPaid(0.0);
    }

    // --- ĐOẠN QUAN TRỌNG NHẤT ---
    p.setTotalAmount(totalAmount);
    
    // Tính lại nợ: Balance = Tổng tiền - Tiền đã đóng
    double paid = (p.getAmountPaid() != null) ? p.getAmountPaid() : 0.0;
    double newBalance = totalAmount - paid;
    p.setBalance(newBalance > 0 ? newBalance : 0.0); 

    // Cập nhật trạng thái tự động
    if (totalAmount == 0 || p.getAmountPaid() >= totalAmount) {
        p.setStatus("PAID");
    } else {
        p.setStatus("PENDING");
    }

    paymentRepo.save(p);
}

    // Các hàm getter giữ nguyên
    public List<Enrollment> getByStudentId(Long studentId) {
        return repo.findByStudentId(studentId);
    }

    public List<Enrollment> getAll() {
        return repo.findAll();
    }

    public Optional<Enrollment> findById(Long id) {
        return repo.findById(id);
    }
}