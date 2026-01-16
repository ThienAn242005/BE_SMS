package com.example.sms.controller;

import java.util.List;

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
import org.springframework.web.bind.annotation.RestController;

import com.example.sms.model.ClassRoom;
import com.example.sms.services.ClassRoomService;

@RestController
@RequestMapping("/api/classrooms")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class ClassRoomApiController {
    @Autowired private ClassRoomService service;

    @GetMapping("/all")
    public ResponseEntity<List<ClassRoom>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @PostMapping("/add")
    public ClassRoom create(@RequestBody ClassRoom classRoom) {
        return service.save(classRoom);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClassRoom> update(@PathVariable Long id, @RequestBody ClassRoom details) {
        return service.getById(id).map(classroom -> {
            classroom.setClassName(details.getClassName());
            classroom.setCourseYear(details.getCourseYear());
            return ResponseEntity.ok(service.save(classroom));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok().build();
    }
}
