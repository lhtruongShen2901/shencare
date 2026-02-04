package com.petcare.shen.repository;

import com.petcare.shen.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupplierRepository extends JpaRepository<Supplier, Integer> {
    
    // 1. Tìm kiếm tổng quát theo Tên hoặc SĐT hoặc Mã số thuế (Dùng cho thanh tìm kiếm)
    @Query("SELECT s FROM Supplier s WHERE s.supplierName LIKE %?1% OR s.phoneNumber LIKE %?1% OR s.taxCode LIKE %?1%")
    List<Supplier> searchSuppliers(String keyword);
    
    // 2. Lấy danh sách NCC đang hợp tác (Dùng cho dropdown Nhập kho)
    List<Supplier> findByIsActiveTrue();

    // 3. [BỔ SUNG] Kiểm tra trùng Mã số thuế
    // Sử dụng Optional để Controller dễ dàng kiểm tra .isPresent()
    Optional<Supplier> findByTaxCode(String taxCode);

    // 4. [BỔ SUNG] Kiểm tra trùng Số điện thoại
    Optional<Supplier> findByPhoneNumber(String phoneNumber);
    
    // 5. [BỔ SUNG] Kiểm tra trùng Email
    Optional<Supplier> findByEmail(String email);
}