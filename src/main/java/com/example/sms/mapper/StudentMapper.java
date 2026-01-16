package com.example.sms.mapper;

import com.example.sms.dto.StudentProfileDTO;
import com.example.sms.model.Student;
import com.example.sms.model.User;
import com.example.sms.model.Enrollment;

public class StudentMapper {

//    public static StudentProfileDTO toDTO(Student student, User user) {
//     if (student == null) return null;

//     StudentProfileDTO dto = new StudentProfileDTO();
//     dto.setId(student.getId());
//     dto.setFullName(student.getFullName());
//     dto.setStudentCode(student.getStudentCode());
//     dto.setAcademicStatus(student.getAcademicStatus());
//     dto.setGpa(student.getGpa());
//     dto.setEmail(student.getEmail() != null ? student.getEmail() : user.getEmail());

   
//     if (user != null) {
//         dto.setAvatar(user.getAvatar());
//     }

//     return dto;
// }
public static StudentProfileDTO toDTO(Student student, User user) {
     if (student == null) return null;
    StudentProfileDTO dto = new StudentProfileDTO();
    dto.setId(student.getId());
    dto.setStudentCode(student.getStudentCode());
    dto.setFullName(student.getFullName());
    dto.setEmail(student.getEmail());
    dto.setPhone(student.getPhone());
    dto.setAvatar(user.getAvatar());
    dto.setBirthday(student.getBirthday() != null ? student.getBirthday().toString() : null);
    dto.setDepartment(student.getDepartment() != null ? student.getDepartment().getName() : null);

    // QUAN TRỌNG: Bạn phải thêm 2 dòng này thì React mới nhận được dữ liệu
    dto.setAcademicStatus(student.getAcademicStatus());
    dto.setGpa(student.getGpa());

    return dto;
}
}