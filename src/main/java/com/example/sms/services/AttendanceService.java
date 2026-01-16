package com.example.sms.services;

import java.time.LocalDate;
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

            // Logic: Nếu đã có thì lấy bản ghi cũ để cập nhật, chưa có thì tạo mới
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

        return students.stream().map(s -> {
            StudentProfileDTO dto = new StudentProfileDTO();
            dto.setId(s.getId());
            dto.setStudentCode(s.getUser().getUsername());
            dto.setFullName(s.getFullName());
            dto.setEmail(s.getUser().getEmail());
            dto.setPhone(s.getPhone());
            dto.setBirthday(s.getBirthday() != null ? s.getBirthday().toString() : ""); 
            dto.setAcademicStatus(s.getAcademicStatus() != null ? s.getAcademicStatus().toString() : "NORMAL");
            dto.setGpa(s.getGpa() != null ? s.getGpa() : 0.0);
            
            // QUAN TRỌNG: Lấy dữ liệu điểm danh đã lưu từ Database đổ vào DTO
            attendanceRepository.findByScheduleIdAndStudentId(scheduleId, s.getId())
                .ifPresent(a -> {
                    dto.setAttendanceStatus(a.getStatus());
                    dto.setAttendanceNote(a.getNote());
                });
            
            return dto;
        }).collect(Collectors.toList());
    }
}