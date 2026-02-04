package com.petcare.shen.service;

import com.petcare.shen.entity.ImportBatch;
import com.petcare.shen.entity.Medicine;
import com.petcare.shen.entity.StockLog;
import com.petcare.shen.repository.ImportBatchRepository;
import com.petcare.shen.repository.MedicineRepository;
import com.petcare.shen.repository.StockLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class InventoryService {

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private ImportBatchRepository importBatchRepository;

    @Autowired
    private StockLogRepository stockLogRepository;

    /**
     * 1. STOCK IMPORT - Handles 2-level conversion (Box -> Blister -> Pill) and
     * QA/QC
     */
    @Transactional(rollbackFor = Exception.class)
    public void importMedicine(ImportBatch batch) {
        Medicine med = batch.getMedicine();
        if (med == null) {
            throw new RuntimeException("Invalid medicine data!");
        }

        // --- MEDICAL SAFETY CHECK ---
        if (batch.getExpiryDate() != null && batch.getExpiryDate().before(new Date())) {
            throw new RuntimeException("CANNOT IMPORT: The batch has already expired!");
        }

        // --- 2-LEVEL CONVERSION LOGIC (Englishized) ---
        // f1: Box to Blister, f2: Blister to Pill
        int f1 = (med.getFactorBoxToBlister() != null) ? med.getFactorBoxToBlister() : 1;
        int f2 = (med.getFactorBlisterToPill() != null) ? med.getFactorBlisterToPill() : 1;
        int qtyImported = (batch.getQuantityImported() != null) ? batch.getQuantityImported() : 0;

        // Total smallest units (Pills) = Qty (Boxes) * f1 * f2
        int totalBaseUnits = qtyImported * f1 * f2;

        batch.setQuantityConverted(totalBaseUnits);
        batch.setRemainingQuantity(totalBaseUnits);

        // --- SAVE BATCH (Includes Temperature, Packaging, Shelf Location) ---
        importBatchRepository.save(batch);

        // --- UPDATE TOTAL STOCK ---
        int currentStock = (med.getStockQuantity() != null) ? med.getStockQuantity() : 0;
        med.setStockQuantity(currentStock + totalBaseUnits);
        medicineRepository.save(med);

        // --- RECORD DETAILED LOG ---
        StockLog log = new StockLog();
        log.setMedicine(med);
        log.setActionType("IMPORT");
        log.setQuantityChange(totalBaseUnits);
        String qaNote = String.format("Import Batch: %s | Temp: %s°C | Location: %s",
                batch.getBatchNumber(),
                batch.getReceivedTemperature() != null ? batch.getReceivedTemperature() : "N/A",
                batch.getShelfLocation() != null ? batch.getShelfLocation() : "Unknown");
        log.setNote(qaNote);
        stockLogRepository.save(log);
    }

    /**
     * 2. SMART DEDUCT STOCK - Supports multi-unit sales (Box/Blister/Pill)
     * Strategy: FEFO (First Expired, First Out)
     */
    @Transactional(rollbackFor = Exception.class)
    public void deductStock(Integer medicineId, Integer quantityNeeded, String unitType, String reason) {
        if (quantityNeeded == null || quantityNeeded <= 0) {
            return;
        }

        Medicine med = medicineRepository.findById(medicineId)
                .orElseThrow(() -> new RuntimeException("Medicine not found!"));

        // --- CONVERT SALES QUANTITY TO BASE UNITS (Pills) ---
        int baseUnitsToDeduct = 0;
        int f1 = (med.getFactorBoxToBlister() != null) ? med.getFactorBoxToBlister() : 1;
        int f2 = (med.getFactorBlisterToPill() != null) ? med.getFactorBlisterToPill() : 1;

        if ("Box".equalsIgnoreCase(unitType)) {
            baseUnitsToDeduct = quantityNeeded * f1 * f2;
        } else if ("Blister".equalsIgnoreCase(unitType)) {
            baseUnitsToDeduct = quantityNeeded * f2;
        } else {
            baseUnitsToDeduct = quantityNeeded; // Smallest unit: Pill/ml
        }

        // Check total available stock
        if (med.getStockQuantity() < baseUnitsToDeduct) {
            throw new RuntimeException("Insufficient stock! Required: " + baseUnitsToDeduct + " " + med.getUnitPill()
                    + ", Available: " + med.getStockQuantity());
        }

        // --- FEFO LOGIC (Deduct from earliest expiring batches first) ---
        List<ImportBatch> activeBatches = importBatchRepository
                .findByMedicine_MedicineIdAndRemainingQuantityGreaterThanOrderByExpiryDateAsc(medicineId, 0);

        int remainingNeed = baseUnitsToDeduct;
        for (ImportBatch batch : activeBatches) {
            int currentBatchQty = batch.getRemainingQuantity();

            if (currentBatchQty >= remainingNeed) {
                batch.setRemainingQuantity(currentBatchQty - remainingNeed);
                remainingNeed = 0;
                importBatchRepository.save(batch);
                break;
            } else {
                remainingNeed -= currentBatchQty;
                batch.setRemainingQuantity(0);
                importBatchRepository.save(batch);
            }
        }

        if (remainingNeed > 0) {
            throw new RuntimeException("Data integrity error: Total batch stock does not match total medicine stock.");
        }

        // --- UPDATE TOTAL MEDICINE STOCK & RECORD LOG ---
        med.setStockQuantity(med.getStockQuantity() - baseUnitsToDeduct);
        medicineRepository.save(med);

        StockLog log = new StockLog();
        log.setMedicine(med);
        log.setActionType("EXPORT");
        log.setQuantityChange(-baseUnitsToDeduct);
        log.setNote(String.format("%s (Sold %d %s)", reason != null ? reason : "Inventory Export", quantityNeeded,
                unitType));
        stockLogRepository.save(log);
    }

    /**
     * 3. ADD STOCK (For Returns/Refunds)
     * Adds back to the latest batch or creates a virtual return.
     */
    @Transactional(rollbackFor = Exception.class)
    public void addStock(Integer medicineId, Integer quantity, String unitType, String reason) {
        if (quantity == null || quantity <= 0)
            return;

        Medicine med = medicineRepository.findById(medicineId)
                .orElseThrow(() -> new RuntimeException("Medicine not found!"));

        // Convert to base units
        int baseUnits = 0;
        int f1 = (med.getFactorBoxToBlister() != null) ? med.getFactorBoxToBlister() : 1;
        int f2 = (med.getFactorBlisterToPill() != null) ? med.getFactorBlisterToPill() : 1;

        if ("Box".equalsIgnoreCase(unitType)) {
            baseUnits = quantity * f1 * f2;
        } else if ("Blister".equalsIgnoreCase(unitType)) {
            baseUnits = quantity * f2;
        } else {
            baseUnits = quantity;
        }

        // Add to Total Stock
        med.setStockQuantity((med.getStockQuantity() != null ? med.getStockQuantity() : 0) + baseUnits);
        medicineRepository.save(med);

        // Add to Latest Batch (Simplification for Returns)
        ImportBatch latestBatch = importBatchRepository.findFirstByMedicine_MedicineIdOrderByExpiryDateDesc(medicineId);
        if (latestBatch != null) {
            latestBatch.setRemainingQuantity(latestBatch.getRemainingQuantity() + baseUnits);
            importBatchRepository.save(latestBatch);
        } else {
            // Should verify if we need to create a new batch, but for now assuming at least
            // 1 batch exists if selling
        }

        // Log
        StockLog log = new StockLog();
        log.setMedicine(med);
        log.setActionType("IMPORT_RETURN");
        log.setQuantityChange(baseUnits);
        log.setNote(String.format("%s (Returned %d %s)", reason != null ? reason : "Return", quantity, unitType));
        stockLogRepository.save(log);
    }
}