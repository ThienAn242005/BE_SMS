package com.example.sms.controller;

import java.util.List;
import java.util.logging.Logger;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.sms.model.Semester;
import com.example.sms.services.ScheduleService;
import com.example.sms.services.SemesterService;
@RestController
@RequestMapping("/api/semesters")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class SemesterApiController {
    @Autowired private SemesterService service;
 private final org.slf4j.Logger logger = LoggerFactory.getLogger(ScheduleApiController.class); 
   
    @GetMapping("/all")
    public ResponseEntity<List<Semester>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @PostMapping("/add")
    public Semester create(@RequestBody Semester semester) {
        return service.save(semester);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Semester> update(@PathVariable Long id, @RequestBody Semester details) {
        return service.getById(id).map(sem -> {
            sem.setName(details.getName());
            sem.setAcademicYear(details.getAcademicYear());
            sem.setStartDate(details.getStartDate());
            sem.setEndDate(details.getEndDate());
            return ResponseEntity.ok(service.save(sem));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok().build();
    }
    // Endpoint này sẽ tính toán môn A (7 buổi) và môn B (12 buổi) để rải vào Database

}