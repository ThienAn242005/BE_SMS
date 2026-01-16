// SemesterRepository.java
package com.example.sms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.sms.model.Semester;

public interface SemesterRepository extends JpaRepository<Semester, Long> {
    List<Semester> findByAcademicYear(String academicYear);
}
