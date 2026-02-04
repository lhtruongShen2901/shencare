package com.petcare.shen.repository;

import com.petcare.shen.entity.ImportBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ImportBatchRepository extends JpaRepository<ImportBatch, Integer> {

    // 1. Dùng cho logic FEFO (First Expired First Out) và hiển thị Modal chi tiết
    // Tìm tất cả lô của thuốc, sắp xếp lô hết hạn trước lên đầu
    List<ImportBatch> findByMedicine_MedicineIdOrderByExpiryDateAsc(Integer medicineId);

    // 2. Query tùy chỉnh (nếu bạn muốn tìm lô còn hàng)
    // Sửa 'currentQuantity' thành 'remainingQuantity' cho khớp Entity
    @Query("SELECT b FROM ImportBatch b WHERE b.medicine.medicineId = :medicineId AND b.remainingQuantity > :minQuantity ORDER BY b.expiryDate ASC")
    List<ImportBatch> findAvailableBatches(
            @Param("medicineId") Integer medicineId,
            @Param("minQuantity") int minQuantity);

    List<ImportBatch> findBySupplier_SupplierIdOrderByImportDateDesc(Integer supplierId);

    @Query("SELECT b FROM ImportBatch b WHERE b.supplier.isActive = false AND b.remainingQuantity > 0 ORDER BY b.expiryDate ASC")
    List<ImportBatch> findStockFromInactiveSuppliers();

    List<ImportBatch> findByMedicine_MedicineIdAndRemainingQuantityGreaterThanOrderByExpiryDateAsc(Integer medicineId,
            Integer minQuantity);

    ImportBatch findFirstByMedicine_MedicineIdOrderByExpiryDateDesc(Integer medicineId);
}
