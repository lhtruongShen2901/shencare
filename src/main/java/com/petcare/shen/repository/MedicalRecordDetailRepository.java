package com.petcare.shen.repository;

import com.petcare.shen.entity.MedicalRecord;
import com.petcare.shen.entity.MedicalRecordDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface MedicalRecordDetailRepository extends JpaRepository<MedicalRecordDetail, Integer> {
    // Tìm các chi tiết của 1 bệnh án
    List<MedicalRecordDetail> findByMedicalRecord_RecordId(Integer recordId);
    
    @Modifying
    @Transactional
    void deleteByMedicalRecord(MedicalRecord medicalRecord);
}