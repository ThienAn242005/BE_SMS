package com.example.sms.repository;

import com.example.sms.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findTop5ByOrderByCreatedAtDesc();

    Optional<Payment> findByStudentIdAndSemester(Long studentId, String semester);

    List<Payment> findByStudentId(Long studentId);

    List<Payment> findByStudentIdAndStatus(Long studentId, String status);

    @Query("SELECT SUM(p.amountPaid) FROM Payment p WHERE p.status = 'PAID'")
    Double getTotalRevenue();

    @Query("""
                SELECT SUM(p.amountPaid)
                FROM Payment p
                WHERE FUNCTION('DATE', p.lastPaymentDate) = CURRENT_DATE
                AND p.status = 'PAID'
            """)
    Double getTodayRevenue();

    Long countByStatus(String status);

    @Query("""
                SELECT FUNCTION('MONTH', p.lastPaymentDate), SUM(p.amountPaid)
                FROM Payment p
                WHERE FUNCTION('YEAR', p.lastPaymentDate) = :year
                AND p.status = 'PAID'
                GROUP BY FUNCTION('MONTH', p.lastPaymentDate)
                ORDER BY FUNCTION('MONTH', p.lastPaymentDate)
            """)
    List<Object[]> getRevenueByMonth(@Param("year") int year);

    List<Payment> findTop5ByOrderByLastPaymentDateDesc();
}
