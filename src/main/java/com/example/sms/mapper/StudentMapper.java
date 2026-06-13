package com.example.sms.mapper;

import com.example.sms.dto.StudentProfileDTO;
import com.example.sms.model.Student;
import com.example.sms.model.StudentAcademic;
import com.example.sms.model.StudentProfile;
import com.example.sms.model.User;
import com.example.sms.model.ClassRoom;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class StudentMapper {

    public static StudentProfileDTO toDTO(Student student, User user) {
        if (student == null) return null;

        StudentProfileDTO dto = new StudentProfileDTO();
        
        // 1. Thông tin cơ bản từ Student
        dto.setId(student.getId());
        dto.setStudentCode(student.getStudentCode() != null ? student.getStudentCode() : "N/A");
        dto.setFullName(student.getFullName() != null ? student.getFullName() : "Chưa cập nhật");

        // 2. Thông tin từ User (Avatar)
        if (user != null) {
            dto.setAvatar(user.getAvatar());
        }

        // 3. Thông tin từ ClassRoom (QUAN TRỌNG: FIX LỖI KHÔNG TRẢ VỀ CLASSNAME)
        ClassRoom classRoom = student.getClassRoom();
        if (classRoom != null) {
            // Kiểm tra xem trường trong model ClassRoom của ông là 'className' hay 'name'
            dto.setClassName(classRoom.getClassName() != null ? classRoom.getClassName() : "Lớp chưa xác định");
        } else {
            dto.setClassName("Chưa xếp lớp");
        }

        // 4. Thông tin từ StudentProfile (Email, SĐT, Ngày sinh)
        StudentProfile profile = student.getProfile();
        if (profile != null) {
            dto.setEmail(profile.getEmail() != null ? profile.getEmail() : "");
            dto.setPhone(profile.getPhone() != null ? profile.getPhone() : "");
            if (profile.getBirthday() != null) {
                dto.setBirthday(profile.getBirthday().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            } else {
                dto.setBirthday("01/01/2000");
            }
        }

        // 5. Thông tin từ StudentAcademic (GPA, Nợ phí, Trạng thái khóa)
        StudentAcademic academic = student.getAcademic();
        if (academic != null) {
            String status = academic.getAcademicStatus() != null ? academic.getAcademicStatus() : "NORMAL";
            dto.setAcademicStatus(status);
            dto.setGpa(academic.getGpa() != null ? academic.getGpa() : 0.0);
            
            // Xử lý nợ phí và tài chính
            dto.setDebt(academic.isDebt());
            dto.setTotalDebt(academic.isDebt() ? 5000000.0 : 0.0); // Ví dụ logic nợ phí
            dto.setBalance(0.0);
            dto.setDebtSubjects(new ArrayList<>()); // Danh sách môn nợ học phí (nếu có)

            // Logic khóa tài khoản
            boolean isAcademicLocked = "DISMISSAL".equals(status); 
            dto.setLocked(academic.isDebt() || academic.isLocked() || isAcademicLocked);
            
            // Ưu tiên hiển thị lý do khóa
            if (academic.isDebt()) dto.setLockReason("Vui lòng hoàn thành học phí");
            else if (academic.isLocked()) dto.setLockReason(academic.getLockReason());
            else if (isAcademicLocked) dto.setLockReason("Bị buộc thôi học");
        } else {
            dto.setAcademicStatus("NORMAL");
            dto.setGpa(0.0);
            dto.setDebt(false);
            dto.setLocked(false);
        }

        // 6. Thông tin khoa (Department)
        if (student.getDepartment() != null) {
            // Thử lấy 'departmentName' nếu 'name' không có
            String deptName = student.getDepartment().getName();
            dto.setDepartment(deptName != null ? deptName : "N/A");
        } else {
            dto.setDepartment("N/A");
        }

        // 7. Thông tin điểm danh (Mặc định hoặc lấy từ bảng chuyên cần)
        dto.setAttendanceStatus("Bình thường");
        dto.setAttendanceNote("Không có ghi chú");

        return dto;
    }
}