package com.example.sms.aspect;

import com.example.sms.exception.StudentLockException;
import com.example.sms.model.Student;
import com.example.sms.model.StudentAcademic;
import com.example.sms.repository.UserRepository;
import com.example.sms.services.StudentService;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class StudentGuardAspect {

    @Autowired 
    private StudentService studentService;
    
    @Autowired 
    private UserRepository userRepository;

    @Before("execution(* com.example.sms.services.EnrollmentService.*(..)) || " +
            "execution(* com.example.sms.services.GradeService.*(..))")
    public void checkLockStatus() {
        Long studentId = getCurrentStudentId();
        if (studentId == null) return;

        if (studentService.hasTuitionDebt(studentId)) {
            throw new StudentLockException("LOCKED_DEBT", "Tài khoản bị khóa do nợ học phí.");
        }

        if (isAcademicLocked(studentId)) {
            throw new StudentLockException("LOCKED_ACADEMIC", "Tài khoản bị khóa do cảnh báo học vụ.");
        }
    }

    private boolean isAcademicLocked(Long id) {
        return studentService.getById(id).map(s -> {
            StudentAcademic a = s.getAcademic();
            if (a == null) return false;
            
            double gpa = a.getGpa() != null ? a.getGpa() : 4.0;
            int total = a.getTotalCredits() != null ? a.getTotalCredits() : 0;
            int failed = a.getFailedCredits() != null ? a.getFailedCredits() : 0;

            boolean lowGpa = gpa < 2.0;
            boolean tooManyFailed = total > 0 && failed > (total / 2);

            return lowGpa || tooManyFailed;
        }).orElse(false);
    }

    private Long getCurrentStudentId() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .flatMap(user -> studentService.findByUser(user))
                .map(Student::getId)
                .orElse(null);
    }
}