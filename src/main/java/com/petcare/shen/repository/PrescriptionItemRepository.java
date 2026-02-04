package com.petcare.shen.repository;

import com.petcare.shen.entity.MedicalRecord;
import com.petcare.shen.entity.PrescriptionItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface PrescriptionItemRepository extends JpaRepository<PrescriptionItem, Integer> {

    @Modifying
    @Transactional
    void deleteByMedicalRecord(MedicalRecord medicalRecord);

    // --- REPORTING QUERIES (FLEXIBLE) ---

    // Top Bestselling Medicines in Range
    @org.springframework.data.jpa.repository.Query("SELECT p.medicine, SUM(p.quantity) as totalSold FROM PrescriptionItem p JOIN p.medicalRecord m WHERE m.visitDate BETWEEN :start AND :end GROUP BY p.medicine ORDER BY totalSold DESC")
    java.util.List<Object[]> findTopMedicinesInRange(
            @org.springframework.data.repository.query.Param("start") java.time.LocalDateTime start,
            @org.springframework.data.repository.query.Param("end") java.time.LocalDateTime end,
            org.springframework.data.domain.Pageable pageable);
}
