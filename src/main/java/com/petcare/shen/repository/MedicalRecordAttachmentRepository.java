package com.petcare.shen.repository;

import com.petcare.shen.entity.MedicalRecordAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MedicalRecordAttachmentRepository extends JpaRepository<MedicalRecordAttachment, Integer> {
    
    /**
     * Tìm tất cả tệp đính kèm của một hồ sơ bệnh án cụ thể
     * @param recordId ID của MedicalRecord
     * @return Danh sách các tệp đính kèm (X-quang, Siêu âm, tài liệu...)
     */
    List<MedicalRecordAttachment> findByMedicalRecord_RecordId(Integer recordId);
    
    /**
     * Xóa tất cả đính kèm của một bệnh án (dùng khi cần dọn dẹp dữ liệu)
     */
    void deleteByMedicalRecord_RecordId(Integer recordId);
}