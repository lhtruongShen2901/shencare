package com.petcare.shen.repository;

import com.petcare.shen.entity.MedicalRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Integer> {

    // Tìm bệnh án theo Booking ID (để xem chi tiết 1 ca khám)
    Optional<MedicalRecord> findByBooking_BookingId(Integer bookingId);

    // Lấy toàn bộ bệnh án của một thú cưng (để xem lịch sử bệnh lý chi tiết)
    List<MedicalRecord> findByBooking_Pet_PetIdOrderByCreatedAtDesc(Integer petId);

    List<MedicalRecord> findByBooking_Pet_PetIdOrderByVisitDateDesc(Integer petId);

    // Lấy lịch sử khám có trạng thái booking cụ thể (VD: COMPLETED)
    List<MedicalRecord> findByBooking_Pet_PetIdAndBooking_StatusOrderByVisitDateDesc(Integer petId, String status);

    // Lấy lần khám gần nhất có trạng thái booking cụ thể
    Optional<MedicalRecord> findTopByBooking_Pet_PetIdAndBooking_StatusOrderByVisitDateDesc(Integer petId,
            String status);
}