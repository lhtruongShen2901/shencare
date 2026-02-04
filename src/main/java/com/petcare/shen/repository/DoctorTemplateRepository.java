package com.petcare.shen.repository;

import com.petcare.shen.entity.DoctorTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DoctorTemplateRepository extends JpaRepository<DoctorTemplate, Integer> {
    // Có thể thêm hàm tìm theo bác sĩ tạo nếu cần
    // List<DoctorTemplate> findByCreatedBy(Integer doctorId);
}