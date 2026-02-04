package com.petcare.shen.repository;

import com.petcare.shen.entity.MedicalRecord;
import com.petcare.shen.entity.ServiceUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface ServiceUsageRepository extends JpaRepository<ServiceUsage, Integer> {
    // Tìm danh sách dịch vụ thực tế của một bệnh án
    List<ServiceUsage> findByMedicalRecord_RecordId(Integer recordId);
    
    @Modifying
    @Transactional
    void deleteByMedicalRecord(MedicalRecord medicalRecord);
}