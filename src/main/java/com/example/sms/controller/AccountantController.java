package com.example.sms.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.sms.dto.AccountantSummaryDTO;
import com.example.sms.model.Accountant;
import com.example.sms.model.Payment;
import com.example.sms.services.AccountantService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accountants")
@RequiredArgsConstructor
public class AccountantController {

    private final AccountantService accountantService;

    @GetMapping("/summary")
    public AccountantSummaryDTO getSummary() {
        return accountantService.getSummary();
    }

    @GetMapping("/revenue/monthly")
    public ResponseEntity<?> getMonthlyRevenue(@RequestParam int year) {
        return ResponseEntity.ok(accountantService.getMonthlyRevenue(year));
    }
    @GetMapping("/revenue-by-month")
    public List<Map<String, Object>> getRevenueByMonth(@RequestParam int year) {
        return accountantService.getRevenueByMonth(year);
    }

    @GetMapping("/recent-payments")
    public List<Payment> getRecentPayments() {
        return accountantService.getRecentPayments();
    }

    @GetMapping
    public List<Accountant> getAll() {
        return accountantService.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Accountant> getById(@PathVariable Long id) {
        return accountantService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Accountant create(@RequestBody Accountant accountant) {
        return accountantService.create(accountant);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Accountant> update(@PathVariable Long id, @RequestBody Accountant accountant) {
        return ResponseEntity.ok(accountantService.update(id, accountant));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        accountantService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
