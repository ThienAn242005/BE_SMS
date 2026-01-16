package com.example.sms.services;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.sms.model.Department;
import com.example.sms.repository.DepartmentRepository;

@Service
public class DepartmentService {
    
    private final DepartmentRepository repo;
    
    public DepartmentService(DepartmentRepository repo) { 
        this.repo = repo; 
    }

    @Transactional(readOnly = true)
    public List<Department> getAll() { 
        // Gọi phương thức JOIN FETCH để tải dữ liệu đầy đủ
        return repo.findAllWithCounts(); 
        
        // Vòng lặp 'for' đã được loại bỏ, giải quyết lỗi CME.
    }

    public Optional<Department> getById(Long id) { 
        return repo.findById(id); 
    }
    
    public Department save(Department d) { 
        return repo.save(d); 
    }
    
    public void delete(Long id) { 
        repo.deleteById(id); 
    }
}