package com.example.sms.repository;

import com.example.sms.model.ProgramSemesterConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PSCRepository extends JpaRepository<ProgramSemesterConfig, Long> {
    // Spring Data JPA sẽ tự động tạo logic tìm kiếm theo program_id
    List<ProgramSemesterConfig> findByProgramId(Long programId);
}