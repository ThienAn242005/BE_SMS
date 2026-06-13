package com.example.sms.services;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.sms.dto.AttendanceRequest;
import com.example.sms.dto.StudentProfileDTO;
import com.example.sms.model.Attendance;
import com.example.sms.model.Schedule;
import com.example.sms.model.Student;
import com.example.sms.model.StudentAcademic;
import com.example.sms.model.StudentProfile;
import com.example.sms.repository.AttendanceRepository;
import com.example.sms.repository.ScheduleRepository;
import com.example.sms.repository.StudentRepository;

@Service
public class AttendanceService {
    @Autowired private ScheduleRepository scheduleRepository;
    @Autowired private StudentRepository studentRepository;
    @Autowired private AttendanceRepository attendanceRepository;

    @Transactional
    public void saveAll(List<AttendanceRequest> requests) {
        if (requests == null || requests.isEmpty()) return;

        Long scheduleId = requests.get(0).getScheduleId();
        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lịch dạy với ID: " + scheduleId));

        List<Attendance> attendanceList = requests.stream().map(req -> {
            Student student = studentRepository.findById(req.getStudentId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên ID: " + req.getStudentId()));

            Attendance attendance = attendanceRepository
                    .findByScheduleIdAndStudentId(scheduleId, req.getStudentId())
                    .orElse(new Attendance());

            attendance.setSchedule(schedule);
            attendance.setStudent(student);
            attendance.setStatus(req.getStatus());
            attendance.setNote(req.getNote());
            attendance.setAttendanceDate(LocalDate.now());
            
            return attendance;
        }).collect(Collectors.toList());

        attendanceRepository.saveAll(attendanceList);
    }

    public List<StudentProfileDTO> getStudentsInCourse(Long scheduleId) {
        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lịch dạy"));

        Long courseId = schedule.getCourse().getId();
        List<Student> students = studentRepository.findByCourseId(courseId);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        return students.stream().map(s -> {
            StudentProfileDTO dto = new StudentProfileDTO();
            dto.setId(s.getId());
            dto.setStudentCode(s.getStudentCode());
            dto.setFullName(s.getFullName());

            StudentProfile profile = s.getProfile();
            if (profile != null) {
                dto.setEmail(profile.getEmail());
                dto.setPhone(profile.getPhone());
                if (profile.getBirthday() != null) {
                    dto.setBirthday(profile.getBirthday().format(formatter));
                }
            }

            StudentAcademic academic = s.getAcademic();
            if (academic != null) {
                dto.setAcademicStatus(academic.getAcademicStatus() != null ? academic.getAcademicStatus() : "NORMAL");
                dto.setGpa(academic.getGpa() != null ? academic.getGpa() : 0.0);
                dto.setDebt(academic.isDebt());
            }
            
            attendanceRepository.findByScheduleIdAndStudentId(scheduleId, s.getId())
                .ifPresent(a -> {
                    dto.setAttendanceStatus(a.getStatus());
                    dto.setAttendanceNote(a.getNote());
                });
            
            return dto;
        }).collect(Collectors.toList());
    }
}