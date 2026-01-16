package com.example.sms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.sms.model.Accountant;

import java.util.Optional;

public interface AccountantRepository extends JpaRepository<Accountant, Long> {
    Optional<Accountant> findByEmployeeCode(String employeeCode);
}
