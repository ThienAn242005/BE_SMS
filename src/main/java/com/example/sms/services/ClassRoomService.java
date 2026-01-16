// ClassRoomService.java
package com.example.sms.services;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import com.example.sms.model.ClassRoom;
import com.example.sms.repository.ClassRoomRepository;

@Service
public class ClassRoomService {
    private final ClassRoomRepository repository;

    public ClassRoomService(ClassRoomRepository repository) { this.repository = repository; }

    public List<ClassRoom> getAll() { return repository.findAll(); }
    public Optional<ClassRoom> getById(Long id) { return repository.findById(id); }
    public ClassRoom save(ClassRoom classRoom) { return repository.save(classRoom); }
    public void delete(Long id) { repository.deleteById(id); }
}
