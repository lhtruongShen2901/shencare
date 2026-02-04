package com.petcare.shen.repository;

import com.petcare.shen.entity.Booking;
import com.petcare.shen.entity.Role;
import com.petcare.shen.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Integer> {

        // ==============================================================
        // PHẦN 1: DÀNH CHO BOOKING SERVICE (Logic Đặt lịch - Task 4)
        // ==============================================================
        // 1. Check trùng lịch (Dùng cho TẠO MỚI)
        @Query("SELECT COUNT(b) > 0 FROM Booking b "
                        + "WHERE b.doctor.userId = :doctorId "
                        + "AND b.bookingDate = :date "
                        + "AND b.status NOT IN ('CANCELLED', 'NO_SHOW', 'REJECTED') "
                        + "AND ((:newStart < b.endTime) AND (:newEnd > b.startTime))")
        boolean existsConflictingBooking(@Param("doctorId") Integer doctorId,
                        @Param("date") LocalDate date,
                        @Param("newStart") LocalTime newStart,
                        @Param("newEnd") LocalTime newEnd);

        // 1.1. [QUAN TRỌNG] Check trùng lịch (Dùng cho CẬP NHẬT/EDIT)
        // Logic: Giống bên trên nhưng TRỪ RA bookingId hiện tại (b.bookingId !=
        // :bookingId)
        @Query("SELECT COUNT(b) > 0 FROM Booking b "
                        + "WHERE b.doctor.userId = :doctorId "
                        + "AND b.bookingDate = :date "
                        + "AND b.status NOT IN ('CANCELLED', 'NO_SHOW', 'REJECTED') "
                        + "AND ((:newStart < b.endTime) AND (:newEnd > b.startTime)) "
                        + "AND b.bookingId != :bookingId")
        boolean existsConflictingBookingExcludingId(@Param("doctorId") Integer doctorId,
                        @Param("date") LocalDate date,
                        @Param("newStart") LocalTime newStart,
                        @Param("newEnd") LocalTime newEnd,
                        @Param("bookingId") Integer bookingId);

        // 2. Tra cứu lịch hẹn
        @Query("SELECT b FROM Booking b WHERE "
                        + "(:date IS NULL OR b.bookingDate = :date) "
                        + "AND (:keyword IS NULL OR :keyword = '' OR "
                        + "     b.customer.phoneNumber LIKE concat('%', :keyword, '%') OR "
                        + "     lower(b.customer.fullName) LIKE lower(concat('%', :keyword, '%')) OR "
                        + "     lower(b.doctor.fullName) LIKE lower(concat('%', :keyword, '%')))")
        Page<Booking> searchBookings(@Param("date") LocalDate date,
                        @Param("keyword") String keyword,
                        Pageable pageable);

        // 3. Lấy danh sách booking để vẽ lên Timeline (Smart Schedule)
        // 3. Lấy danh sách booking để vẽ lên Timeline (Smart Schedule)
        // [FIX] Update logic: Exclude CANCELLED from Doctor Dashboard View
        @Query("SELECT b FROM Booking b WHERE b.doctor.userId = :doctorId "
                        + "AND b.bookingDate = :date "
                        + "AND b.status NOT IN ('CANCELLED', 'REJECTED', 'NO_SHOW') "
                        + "ORDER BY b.startTime ASC")
        List<Booking> findByDoctor_UserIdAndBookingDateOrderByStartTimeAsc(@Param("doctorId") Integer doctorId,
                        @Param("date") LocalDate date);

        // 3.1. Dùng cho Scheduler quét đơn trễ
        List<Booking> findByBookingDateAndStatus(LocalDate bookingDate, String status);

        // ==============================================================
        // PHẦN 2: DÀNH CHO MEDICAL SERVICE (Quản lý Dịch vụ)
        // ==============================================================
        @Query("SELECT COUNT(b) FROM Booking b "
                        + "WHERE b.service.serviceId = :serviceId "
                        + "AND b.status IN ('CONFIRMED', 'BOOKED', 'CHECKED_IN')")
        long countActiveBookingsForService(@Param("serviceId") Integer serviceId);

        @Query("SELECT COUNT(b) FROM Booking b WHERE b.service.serviceId = :serviceId")
        long countTotalUsageOfService(@Param("serviceId") Integer serviceId);

        // ==============================================================
        // PHẦN 3: LOGISTICS / PET TAXI (Đưa đón)
        // ==============================================================
        @Query("SELECT b FROM Booking b WHERE b.isPickupRequired = true "
                        + "AND b.status NOT IN ('CANCELLED', 'COMPLETED') "
                        + "ORDER BY CASE WHEN b.pickupStaff IS NULL THEN 0 ELSE 1 END, b.bookingDate ASC, b.startTime ASC")
        List<Booking> findAllPickupTasks();

        @Query("SELECT u FROM User u WHERE u.role IN :roles AND u.isActive = true")
        List<User> findAvailableDrivers(@Param("roles") List<Role> roles);

        // ==============================================================
        // PHẦN 4: KHÁCH HÀNG (Customer Detail)
        // ==============================================================
        List<Booking> findByCustomer_CustomerIdOrderByBookingDateDesc(Integer customerId);

        // 1.2. Tìm kiếm danh sách Booking theo ngày (CHO RECEPTIONIST VIEW)
        @Query("SELECT b FROM Booking b WHERE "
                        + "b.bookingDate = :date " // STRICTLY FILTER BY DATE
                        + "AND (:keyword IS NULL OR :keyword = '' OR "
                        + "     b.customer.phoneNumber LIKE concat('%', :keyword, '%') OR "
                        + "     lower(b.customer.fullName) LIKE lower(concat('%', :keyword, '%')) OR "
                        + "     lower(b.pet.petName) LIKE lower(concat('%', :keyword, '%'))) "
                        + "ORDER BY b.startTime ASC")
        List<Booking> searchDailyBookings(@Param("date") LocalDate date, @Param("keyword") String keyword);

        // 3. LOGISTICS: Chỉ lấy booking ĐANG CHỜ của ngày được chọn
        @Query("SELECT b FROM Booking b WHERE b.isPickupRequired = true "
                        + "AND b.bookingDate = :date "
                        + "AND b.status NOT IN ('CANCELLED', 'COMPLETED') "
                        + "ORDER BY b.startTime ASC")
        List<Booking> findPickupTasksByDate(@Param("date") LocalDate date);

        // 1. Lấy danh sách bệnh nhân ĐANG CHỜ (CHECKED_IN) của bác sĩ đó trong hôm nay
        @Query("SELECT b FROM Booking b WHERE b.doctor.userId = :doctorId "
                        + "AND b.bookingDate = :today "
                        + "AND b.status = 'CHECKED_IN' "
                        + "ORDER BY b.isEmergency DESC, b.startTime ASC")
        List<Booking> findWaitingPatients(@Param("doctorId") Integer doctorId,
                        @Param("today") LocalDate today);

        // 2. Lấy lịch sử khám bệnh của thú cưng (để bác sĩ tham khảo khi đang khám)
        @Query("SELECT b FROM Booking b WHERE b.pet.petId = :petId "
                        + "AND b.status = 'COMPLETED' "
                        + "ORDER BY b.bookingDate DESC")
        List<Booking> findPetMedicalHistory(@Param("petId") Integer petId);

        // REMOVED DUPLICATE searchDailyBookings HERE

        // 2. Thống kê Dashboard
        long countByBookingDateAndStatus(LocalDate date, String status);

        // 3. Đếm lịch hẹn tương lai chưa xác nhận (Trạng thái BOOKED)
        @Query("SELECT COUNT(b) FROM Booking b WHERE b.bookingDate > CURRENT_DATE AND b.status = 'BOOKED'")
        long countUpcomingConfirmations();

        // 4. Lấy danh sách ca cấp cứu trong ngày
        List<Booking> findByBookingDateAndIsEmergencyTrue(LocalDate date);

        // 5. Dashboard Stats
        @Query("SELECT b FROM Booking b ORDER BY b.createdAt DESC")
        List<Booking> findTop5RecentBookings(Pageable pageable);

        long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

        // 6. Generic By Date (For Receptionist) - Added per request
        // 6. Generic By Date (For Receptionist) - Added per request
        List<Booking> findByBookingDateOrderByStartTimeAsc(LocalDate date);

        // ============================================================== 
        // CUSTOMER: Upcoming appointment reminders
        // ============================================================== 
        @Query("SELECT b FROM Booking b WHERE b.customer.customerId = :customerId "
                        + "AND b.bookingDate >= :today "
                        + "AND b.status IN ('BOOKED', 'CONFIRMED', 'CHECKED_IN') "
                        + "ORDER BY b.bookingDate ASC, b.startTime ASC")
        List<Booking> findUpcomingBookingsForCustomer(@Param("customerId") Integer customerId,
                        @Param("today") LocalDate today);

        @Query("SELECT b FROM Booking b WHERE b.pet.petId = :petId "
                        + "AND b.bookingDate >= :today "
                        + "AND b.status IN ('BOOKED', 'CONFIRMED', 'CHECKED_IN') "
                        + "ORDER BY b.bookingDate ASC, b.startTime ASC")
        List<Booking> findUpcomingBookingsForPet(@Param("petId") Integer petId,
                        @Param("today") LocalDate today);
}
