package com.petcare.shen.repository;

import com.petcare.shen.entity.MedicalRecordAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecordAttachmentRepository extends JpaRepository<MedicalRecordAttachment, Integer> {
    
    // Tìm tất cả file đính kèm của một hồ sơ bệnh án cụ thể
    // (Dùng để hiển thị lại list ảnh khi xem lại lịch sử khám)
    List<MedicalRecordAttachment> findByMedicalRecord_RecordId(Integer recordId);
}