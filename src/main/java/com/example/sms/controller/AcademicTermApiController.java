package com.example.sms.controller;

import com.example.sms.model.AcademicTerm;
import com.example.sms.repository.AcademicTermRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/academic-terms")
@PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class AcademicTermApiController {

    @Autowired
    private AcademicTermRepository repo;

    @GetMapping
    public List<AcademicTerm> getAll() {
        return repo.findAll();
    }

    @PostMapping
    public AcademicTerm create(@RequestBody AcademicTerm term) {
        // Tự động tính ngày kết thúc (15 tuần kể từ ngày bắt đầu) nếu Admin không nhập
        if (term.getEndDate() == null && term.getStartDate() != null) {
            term.setEndDate(term.getStartDate().plusWeeks(15).minusDays(1));
        }
        return repo.save(term);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        repo.deleteById(id);
        return ResponseEntity.ok().build();
    }
}