package com.example.sms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.sms.model.Subject;
import com.example.sms.services.SubjectService;
@RestController
@RequestMapping("/api/subjects")
public class SubjectApiController {
    @Autowired private SubjectService subjectService;
    @GetMapping("/all") // Đây là cái React đang gọi bị 404
    public List<Subject> getAll() {
        return subjectService.getAll();
    }
}
