package com.example.sms.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.sms.dto.ScheduleResponse;
import com.example.sms.model.Schedule;
import com.example.sms.repository.ScheduleRepository;

@Service
public class STService {
    @Autowired 
    private ScheduleRepository scheduleRepository;

    public List<ScheduleResponse> getTeacherSchedule(Long teacherId) {
        // Lấy danh sách lịch dạy từ Repository
        List<Schedule> schedules = scheduleRepository.findByTeacherId(teacherId);
        
        return schedules.stream().map(s -> {
            return ScheduleResponse.builder()
                .id(s.getId())
                .subject(s.getCourse().getSubject().getSubjectName())
                .code(s.getCourse().getSectionCode())
                .dayOfWeek(s.getDayOfWeek().toString()) 
                .date(s.getDate() != null ? s.getDate().toString() : null) // QUAN TRỌNG: Để React lọc tuần
                .startTime(s.getStartTime() != null ? s.getStartTime().toString() : "")
                .endTime(s.getEndTime() != null ? s.getEndTime().toString() : "")
                .startPeriod(s.getStartPeriod())
                .endPeriod(s.getEndPeriod())
                .room(s.getRoom() != null ? s.getRoom().getRoomName() : "N/A")
                .teacher(s.getTeacher() != null ? s.getTeacher().getFullName() : "N/A")
                .status(s.getStatus() != null ? s.getStatus().name() : "ACTIVE") // Để làm mờ nếu hoãn
                .sessionType(s.getSessionType() != null ? s.getSessionType().name() : "THEORY") // Để tô màu card
                .courseId(s.getCourse().getId()) // Để truyền sang trang tìm lịch bù
                .build();
        }).collect(Collectors.toList());
    }
}