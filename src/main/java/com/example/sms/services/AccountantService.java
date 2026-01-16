package com.example.sms.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import com.example.sms.dto.AccountantSummaryDTO;
import com.example.sms.model.Accountant;
import com.example.sms.model.Payment;
import com.example.sms.repository.AccountantRepository;
import com.example.sms.repository.PaymentRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AccountantService {
    @Autowired private PaymentRepository paymentRepository;
    private final AccountantRepository accountantRepository;

    public List<Accountant> getAll() {
        return accountantRepository.findAll();
    }

    public Optional<Accountant> getById(Long id) {
        return accountantRepository.findById(id);
    }

    public Accountant create(Accountant accountant) {
        return accountantRepository.save(accountant);
    }

    public Accountant update(Long id, Accountant updated) {
        return accountantRepository.findById(id).map(existing -> {
            existing.setFullName(updated.getFullName());
            existing.setPhone(updated.getPhone());
            existing.setEmail(updated.getEmail());
            existing.setDepartment(updated.getDepartment());
            return accountantRepository.save(existing);
        }).orElseThrow(() -> new RuntimeException("Không tìm thấy kế toán"));
    }

    public void delete(Long id) {
        accountantRepository.deleteById(id);
    }
      public AccountantSummaryDTO getSummary() {
        Double totalRevenue = paymentRepository.getTotalRevenue();
        Double todayRevenue = paymentRepository.getTodayRevenue();
        Long pending = paymentRepository.countByStatus("PENDING");
        Long paid = paymentRepository.countByStatus("PAID");

        return new AccountantSummaryDTO(
            totalRevenue != null ? totalRevenue : 0,
            todayRevenue != null ? todayRevenue : 0,
            pending,
            paid
        );
    }

    public List<Map<String, Object>> getRevenueByMonth(int year) {
        List<Object[]> results = paymentRepository.getRevenueByMonth(year);
        List<Map<String, Object>> data = new ArrayList<>();

        for (Object[] row : results) {
            Map<String, Object> map = new HashMap<>();
            map.put("month", row[0]);
            map.put("revenue", row[1]);
            data.add(map);
        }

        return data;
    }
    public Map<String, Double> getMonthlyRevenue(int year) {
    List<Object[]> rawData = paymentRepository.getRevenueByMonth(year);

    Map<String, Double> result = new LinkedHashMap<>();
    for (int i = 1; i <= 12; i++) {
        result.put("Tháng " + i, 0.0);
    }

    for (Object[] row : rawData) {
        Integer month = (Integer) row[0];
        Double total = (Double) row[1];
        result.put("Tháng " + month, total);
    }

    return result;
}

    public List<Payment> getRecentPayments() {
        return paymentRepository.findTop5ByOrderByCreatedAtDesc();
    }
}
