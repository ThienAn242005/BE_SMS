package com.example.sms.services;

import java.util.List;
import java.util.Optional;

import org.apache.poi.sl.draw.geom.GuideIf.Op;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.sms.model.Student;
import com.example.sms.model.Subject;
import com.example.sms.repository.SubjectRepository;

@Service // THIẾU DÒNG NÀY SẼ GÂY LỖI KHI CHẠY
public class SubjectService {
    @Autowired
    private SubjectRepository subjectRepository;

    public Optional<Subject> getById(Long id) {
        return subjectRepository.findById(id);
    }
    public List<Subject> getAll() {
        return subjectRepository.findAll();

    }
    public Subject save(Subject subject) {
        return subjectRepository.save(subject);
    }
}