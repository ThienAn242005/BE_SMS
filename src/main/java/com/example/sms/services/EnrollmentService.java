package com.example.sms.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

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
    private final GradeRepository gradeRepo; // THÊM REPO ĐIỂM

    private static final double PRICE_PER_CREDIT = 500000;

    @Autowired
    public EnrollmentService(EnrollmentRepository repo,
                            PaymentRepository paymentRepo,
                            CourseRepository courseRepo,
                            StudentRepository studentRepo,
                            RegistrationPeriodRepository periodRepo,
                            GradeRepository gradeRepo) { // INJECT REPO ĐIỂM
        this.repo = repo;
        this.paymentRepo = paymentRepo;
        this.courseRepo = courseRepo;
        this.studentRepo = studentRepo;
        this.periodRepo = periodRepo;
        this.gradeRepo = gradeRepo;
    }

    // ============================================================
    // 🟢 NÚT QUYỀN LỰC: QUÉT TOÀN BỘ SV VÀ KHÓA TRANG NẾU NỢ
    // ============================================================
    @Transactional
    public void scanAndLockDebtors() {
        List<Student> allStudents = studentRepo.findAll();
        for (Student student : allStudents) {
            List<Payment> payments = paymentRepo.findByStudentId(student.getId());
            boolean currentlyHasDebt = payments.stream()
                    .anyMatch(p -> p.getBalance() != null && p.getBalance() > 0);

            if (student.getAcademic() != null) {
                if (currentlyHasDebt) {
                    student.getAcademic().setDebt(true);
                    student.getAcademic().setLocked(true); 
                    student.getAcademic().setLockReason("Tài khoản bị khóa do chưa hoàn thành học phí theo quy định.");
                } else {
                    student.getAcademic().setDebt(false);
                    student.getAcademic().setLocked(false);
                    student.getAcademic().setLockReason(null);
                }
                studentRepo.save(student);
            }
        }
    }

    // --- CÁC HÀM DÙNG STUDENT CODE ---

    public List<Enrollment> getByStudentCode(String studentCode) {
        return repo.findByStudentStudentCode(studentCode);
    }

    @Transactional
    public Enrollment enrollStudentByCode(String studentCode, Long courseId) throws Exception {
        Student student = studentRepo.findByStudentCode(studentCode)
                .orElseThrow(() -> new Exception("Sinh viên có mã " + studentCode + " không tồn tại"));
        
        // KIỂM TRA MÔN ĐÃ ĐẬU TRƯỚC KHI GỌI LOGIC ĐĂNG KÝ
        checkIfSubjectAlreadyPassed(student.getId(), courseId);
        
        return enrollStudent(student.getId(), courseId);
    }

    // --- LOGIC KIỂM TRA MÔN ĐÃ ĐẬU ---
    private void checkIfSubjectAlreadyPassed(Long studentId, Long courseId) throws Exception {
        Course course = courseRepo.findById(courseId)
                .orElseThrow(() -> new Exception("Lớp học phần không tồn tại"));
        Long subjectId = course.getSubject().getId();

        // Lấy tất cả điểm của sinh viên
        List<Grade> studentGrades = gradeRepo.findByStudentId(studentId);

        // Kiểm tra xem có môn nào trùng ID và điểm số >= 4.0 không
        boolean hasPassed = studentGrades.stream()
                .anyMatch(g -> g.getCourse().getSubject().getId().equals(subjectId) 
                          && g.getScore() != null && g.getScore() >= 4.0);

        if (hasPassed) {
            throw new Exception("Bạn đã hoàn thành môn học này với điểm đạt. Không được phép đăng ký lại!");
        }
    }

    // --- CÁC HÀM CRUD VÀ LOGIC ĐĂNG KÝ ---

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
        validateRegistrationPeriod();

        Course course = courseRepo.findById(courseId)
                .orElseThrow(() -> new Exception("Lớp học phần không tồn tại"));

        Student student = studentRepo.findById(studentId)
                .orElseThrow(() -> new Exception("Sinh viên không tồn tại"));

        // 1. Kiểm tra môn tiên quyết (Sử dụng bảng Grade để chính xác hơn)
        Subject targetSubject = course.getSubject();
        Set<Subject> prerequisites = targetSubject.getPrerequisites();
        if (prerequisites != null && !prerequisites.isEmpty()) {
            List<Grade> studentGrades = gradeRepo.findByStudentId(studentId);
            for (Subject pre : prerequisites) {
                boolean hasCompletedPre = studentGrades.stream()
                        .anyMatch(g -> g.getCourse().getSubject().getId().equals(pre.getId()) 
                                  && g.getScore() != null && g.getScore() >= 4.0);
                if (!hasCompletedPre) {
                    throw new Exception("Lỗi tiên quyết: Bạn phải đậu môn [" + 
                                       pre.getSubjectCode() + " - " + pre.getSubjectName() + "] trước.");
                }
            }
        }

        // 2. Kiểm tra đăng ký trùng môn trong cùng đợt
        List<Enrollment> currentEnrollments = repo.findByStudentId(studentId);
        boolean alreadyEnrolledSubject = currentEnrollments.stream()
                .anyMatch(en -> en.getCourse().getSubject().getId().equals(targetSubject.getId()));
        if (alreadyEnrolledSubject) {
            throw new Exception("Bạn đã đăng ký một lớp khác của môn học này rồi!");
        }

        // 3. Kiểm tra trùng lịch học
        List<Schedule> newSchedules = course.getSchedules();
        for (Enrollment existingEn : currentEnrollments) {
            List<Schedule> existingSchedules = existingEn.getCourse().getSchedules();
            for (Schedule newSch : newSchedules) {
                for (Schedule exSch : existingSchedules) {
                    if (newSch.getDayOfWeek().equals(exSch.getDayOfWeek())) {
                        if (newSch.getStartTime().isBefore(exSch.getEndTime()) &&
                                newSch.getEndTime().isAfter(exSch.getStartTime())) {
                            throw new Exception("Trùng lịch với môn: " + existingEn.getCourse().getSubject().getSubjectName());
                        }
                    }
                }
            }
        }

        // 4. Kiểm tra sĩ số
        long currentCount = repo.countByCourseId(courseId);
        if (course.getMaxCapacity() != null && currentCount >= course.getMaxCapacity()) {
            throw new Exception("Lớp đã đầy sĩ số (" + course.getMaxCapacity() + ")");
        }

        // Tạo bản ghi đăng ký
        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setSubject(course.getSubject());
        enrollment.setRegistrationDate(LocalDate.now());
        enrollment.setApproved(true);

        Enrollment saved = repo.save(enrollment);
        repo.flush();

        // Cập nhật sĩ số lớp
        course.setCurrentEnrolled((int) repo.countByCourseId(courseId));
        courseRepo.save(course);

        syncPaymentData(studentId);
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        try { validateRegistrationPeriod(); } catch (Exception ex) { throw new RuntimeException(ex.getMessage()); }
        Enrollment e = repo.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy dữ liệu"));
        Long studentId = e.getStudent().getId();
        Course course = e.getCourse();
        repo.deleteById(id);
        repo.flush();
        if (course != null) {
            course.setCurrentEnrolled((int) repo.countByCourseId(course.getId()));
            courseRepo.save(course);
        }
        syncPaymentData(studentId);
    }

    @Transactional
    public void syncPaymentData(Long studentId) {
        List<Enrollment> allEnrollments = repo.findByStudentId(studentId);
        if (allEnrollments.isEmpty()) {
            paymentRepo.findByStudentId(studentId).forEach(p -> {
                p.setTotalAmount(0.0); p.setBalance(0.0); p.setStatus("PAID");
                paymentRepo.save(p);
            });
        } else {
            var enrollmentsBySemester = allEnrollments.stream()
                    .filter(en -> en.getCourse() != null && en.getCourse().getSemester() != null)
                    .collect(Collectors.groupingBy(en -> en.getCourse().getSemester().getName()));

            for (var entry : enrollmentsBySemester.entrySet()) {
                String semesterName = entry.getKey();
                List<Enrollment> semesterEnrollments = entry.getValue();
                double totalAmount = semesterEnrollments.stream()
                        .filter(Enrollment::isApproved)
                        .mapToDouble(en -> (en.getCourse().getSubject() != null)
                                ? en.getCourse().getSubject().getCredit() * PRICE_PER_CREDIT : 0.0)
                        .sum();

                Payment p = paymentRepo.findByStudentIdAndSemester(studentId, semesterName)
                        .stream().findFirst().orElse(new Payment());
                if (p.getId() == null) {
                    p.setStudent(semesterEnrollments.get(0).getStudent());
                    p.setSemester(semesterName);
                    p.setAmountPaid(0.0);
                }
                p.setTotalAmount(totalAmount);
                double paid = (p.getAmountPaid() != null) ? p.getAmountPaid() : 0.0;
                p.setBalance(totalAmount - paid);
                p.setStatus((totalAmount == 0 || paid >= totalAmount) ? "PAID" : "PENDING");
                paymentRepo.save(p);
            }
        }
    }

    public List<Enrollment> getByStudentId(Long studentId) { return repo.findByStudentId(studentId); }
    public List<Enrollment> getAll() { return repo.findAll(); }
    public Optional<Enrollment> findById(Long id) { return repo.findById(id); }
}