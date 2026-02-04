package com.petcare.shen.repository;

import com.petcare.shen.entity.StockLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface StockLogRepository extends JpaRepository<StockLog, Integer> {

    /**
     * 1. Lấy toàn bộ lịch sử của 1 loại thuốc cụ thể (Mới nhất lên đầu)
     */
    List<StockLog> findByMedicine_MedicineIdOrderByCreatedAtDesc(Integer medicineId);

    /**
     * 2. Lọc theo loại hành động (Ví dụ: Chỉ xem các đơn EXPORT)
     */
    List<StockLog> findByActionTypeOrderByCreatedAtDesc(String actionType);

    /**
     * 3. Tìm kiếm nâng cao cho báo cáo: Lọc theo thuốc, loại hành động và thời gian
     */
    @Query("SELECT l FROM StockLog l WHERE " +
           "(:medicineId IS NULL OR l.medicine.medicineId = :medicineId) AND " +
           "(:actionType IS NULL OR l.actionType = :actionType) AND " +
           "(l.createdAt BETWEEN :startDate AND :endDate) " +
           "ORDER BY l.createdAt DESC")
    List<StockLog> findAdvancedLogs(
            @Param("medicineId") Integer medicineId,
            @Param("actionType") String actionType,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    /**
     * 4. Lấy 10 biến động gần nhất để hiển thị tại trang Dashboard Admin
     */
    List<StockLog> findTop10ByOrderByCreatedAtDesc();

    /**
     * 5. Tính tổng số lượng biến động (Dùng để tính tổng xuất hoặc tổng nhập trong kỳ)
     */
    @Query("SELECT SUM(l.quantityChange) FROM StockLog l WHERE " +
           "l.medicine.medicineId = :medicineId AND " +
           "l.actionType = :actionType AND " +
           "l.createdAt BETWEEN :startDate AND :endDate")
    Integer sumQuantityChange(
            @Param("medicineId") Integer medicineId,
            @Param("actionType") String actionType,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
}