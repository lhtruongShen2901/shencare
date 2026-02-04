package com.petcare.shen.repository;

import com.petcare.shen.entity.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, Integer> {
    
    // 1. Lấy tất cả thuốc đang kinh doanh
    List<Medicine> findAllByIsActiveTrue();
    List<Medicine> findByIsActiveTrue();

    // 2. Tìm kiếm thông minh: Theo tên thuốc HOẶC Hoạt chất HOẶC SKUCoded
    // Dùng cho thanh tìm kiếm nhanh của bác sĩ
    @Query("SELECT m FROM Medicine m WHERE m.isActive = true AND " +
           "(LOWER(m.medicineName) LIKE LOWER(concat('%', :keyword, '%')) OR " +
           "LOWER(m.genericName) LIKE LOWER(concat('%', :keyword, '%')) OR " +
           "LOWER(m.skuCode) LIKE LOWER(concat('%', :keyword, '%')))")
    List<Medicine> searchMedicine(@Param("keyword") String keyword);

    // 3. Tìm nhanh theo tên để gợi ý (Datalist)
    List<Medicine> findByMedicineNameContainingIgnoreCaseAndIsActiveTrue(String name);
}