package com.example.sms.services;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.sms.enums.NotificationType;
import com.example.sms.enums.ScheduleStatus;
import com.example.sms.enums.SessionType;
import com.example.sms.model.*;
import com.example.sms.repository.*;

@Service
public class ScheduleService {

    @Autowired
    private ScheduleRepository repo;
    @Autowired
    private RoomRepository roomRepo;
    @Autowired
    private CourseRepository courseRepo;
    @Autowired
    private AcademicTermRepository termRepo;
    @Autowired
    private ExamRepository examRepo;
    @Autowired
    private NotificationRepository notificationRepo;

    // --- QUẢN LÝ CƠ BẢN (GIỮ NGUYÊN) ---
    public List<Schedule> getAll() {
        return repo.findAll();
    }

    public Optional<Schedule> getById(Long id) {
        return repo.findById(id);
    }

    public Schedule save(Schedule s) {
        return repo.save(s);
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<Schedule> getScheduleForStudent(Long studentId) {
        return repo.findScheduleWithDetailsByStudentId(studentId);
    }

    private boolean isSlotConflict(LocalDate date, int startP, int endP, Long roomId, Long teacherId, Long courseId) {
        if (repo.countConflicts(date, startP, endP, roomId, teacherId, courseId) > 0)
            return true;
        if (repo.countStudentConflicts(date, startP, endP, courseId) > 0)
            return true;
        return false;
    }

    // --- LOGIC 1: RẢI LỊCH TỰ ĐỘNG (Đã tối ưu Transaction) ---
    @Transactional
    public void generateFullSchedules(Long courseId, Long termId,
            Long theoryRoomId, Integer theoryDay, Integer theoryStart,
            Long practiceRoomId, Integer practiceDay, Integer practiceStart) {

        Course course = courseRepo.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Không thấy lớp học phần"));
        AcademicTerm term = termRepo.findById(termId).orElseThrow(() -> new RuntimeException("Không thấy đợt học"));
        Subject subject = course.getSubject();
        LocalDate examDate = examRepo.findExamDateByCourseId(courseId).orElse(null);

        // Chuẩn bị danh sách để lưu hàng loạt (Batch save) giúp đảm bảo tính liên tục
        List<Schedule> allSessions = new ArrayList<>();

        // 1. Tính toán & Tạo danh sách Lý thuyết
        int theorySessions = (subject != null && subject.getTheoryPeriods() != null)
                ? subject.getTheoryPeriods() / 5
                : 15;
        allSessions.addAll(prepareContinuousSessions(course, term, theoryRoomId, theoryDay, theoryStart,
                SessionType.THEORY, theorySessions, examDate));

        // 2. Tính toán & Tạo danh sách Thực hành
        if (subject != null && subject.getPracticePeriods() != null && subject.getPracticePeriods() > 0) {
            int practiceSessions = subject.getPracticePeriods() / 5;
            Long pRoomId = (practiceRoomId != null) ? practiceRoomId : theoryRoomId;
            allSessions.addAll(prepareContinuousSessions(course, term, pRoomId, practiceDay, practiceStart,
                    SessionType.PRACTICE, practiceSessions, examDate));
        }

        // CHỈ LƯU KHI TẤT CẢ CÁC BUỔI ĐỀU HỢP LỆ
        repo.saveAll(allSessions);
    }

    // Chuyển từ việc save trực tiếp sang chuẩn bị danh sách để kiểm tra tính liên
    // tục
    private List<Schedule> prepareContinuousSessions(Course course, AcademicTerm term, Long roomId,
            Integer dayOfWeek, Integer startPeriod, SessionType type, int total, LocalDate examDate) {

        List<Schedule> sessions = new ArrayList<>();
        Room room = roomRepo.findById(roomId).orElseThrow(() -> new RuntimeException("Không thấy phòng"));

        LocalDate dateIdx = term.getStartDate();
        while (dateIdx.getDayOfWeek().getValue() != dayOfWeek) {
            dateIdx = dateIdx.plusDays(1);
        }

        for (int i = 0; i < total; i++) {
            LocalDate sessionDate = dateIdx.plusWeeks(i);

            // Kiểm tra tuần thi của môn
            if (examDate != null) {
                LocalDate startOfExamWeek = examDate.minusDays(examDate.getDayOfWeek().getValue() - 1);
                LocalDate startOfSessionWeek = sessionDate.minusDays(sessionDate.getDayOfWeek().getValue() - 1);

                if (startOfSessionWeek.equals(startOfExamWeek)) {
                    throw new RuntimeException("Lỗi: Không được xếp lịch học vào tuần thi của môn này!");
                }
                if (startOfSessionWeek.isAfter(startOfExamWeek)) {
                    throw new RuntimeException("Lỗi: Không thể xếp lịch học sau tuần thi của môn này!");
                }
            }

            if (sessionDate.isAfter(term.getEndDate())) {
                throw new RuntimeException("Lỗi: Vượt quá thời gian học kỳ tại ngày " + sessionDate);
            }

            if (term.isExamWeek(sessionDate)) {
                throw new RuntimeException("Lỗi: Lịch học bị ngắt quãng bởi tuần thi chung tại ngày " + sessionDate);
            }

            if (isSlotConflict(sessionDate, startPeriod, startPeriod + 4, room.getId(), course.getTeacher().getId(),
                    course.getId())) {
                throw new RuntimeException("Lỗi trùng lịch tại ngày " + sessionDate + " (" + type + ")");
            }

            Schedule s = new Schedule();
            s.setCourse(course);
            s.setTeacher(course.getTeacher());
            s.setAcademicTerm(term);
            s.setRoom(room);
            s.setDate(sessionDate);
            s.setDayOfWeek(sessionDate.getDayOfWeek());
            s.setStartPeriod(startPeriod);
            s.setEndPeriod(startPeriod + 4);
            s.setStatus(ScheduleStatus.ACTIVE);
            s.setSessionType(type);
            assignTimes(s, startPeriod);
            sessions.add(s);
        }
        return sessions;
    }

    // --- LOGIC 2: TÌM SLOT TRỐNG BÙ LỊCH (GIỮ NGUYÊN) ---
    @Transactional(readOnly = true)
    public List<Map<String, Object>> findAvailableSlots(Long scheduleId) {
        Schedule current = repo.findById(scheduleId).orElseThrow(() -> new RuntimeException("Không thấy buổi học"));
        AcademicTerm term = current.getAcademicTerm();
        List<Map<String, Object>> suggestions = new ArrayList<>();
        List<Room> allRooms = roomRepo.findAll();

        LocalDate searchDate = current.getDate().plusDays(1);
        LocalDate maxSearchDate = term.getStartDate().plusWeeks(16);

        for (LocalDate date = searchDate; date.isBefore(maxSearchDate); date = date.plusDays(1)) {
            if (date.getDayOfWeek() == DayOfWeek.SUNDAY || term.isExamWeek(date))
                continue;
            for (int startP : new int[] { 1, 6, 11 }) {
                for (Room room : allRooms) {
                    if (!isSlotConflict(date, startP, startP + 4, room.getId(), current.getTeacher().getId(),
                            current.getCourse().getId())) {
                        Map<String, Object> slot = new HashMap<>();
                        slot.put("date", date.toString());
                        slot.put("startPeriod", startP);
                        slot.put("roomId", room.getId());
                        slot.put("roomName", room.getRoomName());
                        slot.put("dayOfWeek", date.getDayOfWeek().toString());

                        // --- THÊM LOGIC START/END TIME TẠI ĐÂY ---
                        if (startP == 1) {
                            slot.put("startTime", "07:30");
                            slot.put("endTime", "11:30");
                        } else if (startP == 6) {
                            slot.put("startTime", "12:30");
                            slot.put("endTime", "16:30");
                        } else if (startP == 11) {
                            slot.put("startTime", "17:00");
                            slot.put("endTime", "20:30"); // Đã cập nhật theo yêu cầu 20:30 của ông
                        }
                        // -----------------------------------------

                        suggestions.add(slot);
                        if (suggestions.size() >= 30)
                            return suggestions;
                    }
                }
            }
        }
        return suggestions;
    }
@Transactional(readOnly = true)
    public List<Schedule> findByStudentCode(String studentCode) {
        // Giả sử bạn dùng join query trong Repository
        return repo.findScheduleByStudentCode(studentCode);
    }
    // --- LOGIC 3: THỰC THI HOÃN VÀ BÙ LỊCH (GIỮ NGUYÊN) ---
    @Transactional
    public Schedule postponeAndFindReplacement(Long scheduleId, LocalDate newDate, Integer newStartP, Long newRoomId) {
        Schedule old = repo.findById(scheduleId).orElseThrow(() -> new RuntimeException("Không thấy buổi học"));
        if (isSlotConflict(newDate, newStartP, newStartP + 4, newRoomId, old.getTeacher().getId(),
                old.getCourse().getId())) {
            throw new RuntimeException("Slot mới bị trùng lịch!");
        }
        old.setStatus(ScheduleStatus.POSTPONED);
        repo.save(old);

        Schedule s = new Schedule();
        s.setCourse(old.getCourse());
        s.setTeacher(old.getTeacher());
        s.setAcademicTerm(old.getAcademicTerm());
        s.setRoom(roomRepo.findById(newRoomId).get());
        s.setDate(newDate);
        s.setDayOfWeek(newDate.getDayOfWeek());
        s.setStartPeriod(newStartP);
        s.setEndPeriod(newStartP + 4);
        s.setSessionType(old.getSessionType());
        s.setStatus(ScheduleStatus.RESCHEDULED);
        assignTimes(s, newStartP);
        Schedule savedSchedule = repo.save(s);

        // 3. LOGIC MỚI: Gửi thông báo cho sinh viên
        sendBulkNotification(old, savedSchedule);
        return repo.save(s);
    }

    private void sendBulkNotification(Schedule oldS, Schedule newS) {
        // 1. Lấy danh sách sinh viên thuộc lớp học phần
        List<Student> students = oldS.getCourse().getEnrollments()
                .stream().map(Enrollment::getStudent).toList();

        // 2. Tạo tiêu đề thông báo
        String title = "THÔNG BÁO LỊCH HỌC BÙ: " + oldS.getCourse().getSubject().getSubjectName();

        // 3. KHAI BÁO BIẾN description (Phải có dòng này)
        String description = String.format(
                "Lớp %s: Buổi học ngày %s được dời sang ngày mới: %s (Tiết %d) tại phòng %s.",
                oldS.getCourse().getSectionCode(),
                oldS.getDate(),
                newS.getDate(),
                newS.getStartPeriod(),
                newS.getRoom().getRoomName());

        List<Notification> notes = new ArrayList<>();
        for (Student student : students) {
            Notification note = new Notification();
            note.setTitle(title);

            // Gán biến đã khai báo ở trên vào thuộc tính của Object
            note.setDescription(description);

            note.setIsRead(false);
            note.setIsGlobal(false);
            note.setType(NotificationType.ACADEMIC);
            note.setStudent(student);
            notes.add(note);
        }

        // Lưu hàng loạt để tối ưu hiệu suất
        notificationRepo.saveAll(notes);
    }

    private void assignTimes(Schedule s, int startPeriod) {
        if (startPeriod == 1) {
            s.setStartTime(LocalTime.of(7, 30));
            s.setEndTime(LocalTime.of(11, 30));
        } else if (startPeriod == 6) {
            s.setStartTime(LocalTime.of(12, 30));
            s.setEndTime(LocalTime.of(16, 30));
        } else {
            s.setStartTime(LocalTime.of(17, 0));
            s.setEndTime(LocalTime.of(20, 30));
        }
    }
}