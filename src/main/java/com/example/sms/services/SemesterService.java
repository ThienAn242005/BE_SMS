// SemesterService.java
package com.example.sms.services;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import com.example.sms.model.Semester;
import com.example.sms.repository.SemesterRepository;

@Service
public class SemesterService {
    private final SemesterRepository repo;
    public SemesterService(SemesterRepository repo) { this.repo = repo; }
    public List<Semester> getAll() { return repo.findAll(); }
    public Optional<Semester> getById(Long id) { return repo.findById(id); }
    public Semester save(Semester s) { return repo.save(s); }
    public void delete(Long id) { repo.deleteById(id); }
}
