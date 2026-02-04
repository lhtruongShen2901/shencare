package com.petcare.shen.repository;

import com.petcare.shen.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice, Integer> {
        Optional<Invoice> findByBooking_BookingId(Integer bookingId);

        List<Invoice> findByStatus(String status);

        @org.springframework.data.jpa.repository.Query("SELECT i FROM Invoice i " +
                        "JOIN FETCH i.booking b " +
                        "JOIN FETCH b.customer c " +
                        "JOIN FETCH b.pet p " +
                        "WHERE i.booking.bookingId = :bookingId")
        Optional<Invoice> findInvoiceWithDetails(
                        @org.springframework.data.repository.query.Param("bookingId") Integer bookingId);

        // --- REPORTING QUERIES ---

        // --- REPORTING QUERIES (FLEXIBLE) ---

        // 1. Daily Revenue (for ranges <= 31 days)
        @org.springframework.data.jpa.repository.Query("SELECT cast(i.payTime as LocalDate), SUM(i.totalAmount) FROM Invoice i WHERE i.status = 'PAID' AND i.payTime BETWEEN :start AND :end GROUP BY cast(i.payTime as LocalDate) ORDER BY cast(i.payTime as LocalDate)")
        List<Object[]> findDailyRevenue(
                        @org.springframework.data.repository.query.Param("start") java.time.LocalDateTime start,
                        @org.springframework.data.repository.query.Param("end") java.time.LocalDateTime end);

        // 2. Monthly Revenue (for ranges > 31 days)
        @org.springframework.data.jpa.repository.Query("SELECT YEAR(i.payTime), MONTH(i.payTime), SUM(i.totalAmount) FROM Invoice i WHERE i.status = 'PAID' AND i.payTime BETWEEN :start AND :end GROUP BY YEAR(i.payTime), MONTH(i.payTime) ORDER BY YEAR(i.payTime), MONTH(i.payTime)")
        List<Object[]> findMonthlyRevenueRange(
                        @org.springframework.data.repository.query.Param("start") java.time.LocalDateTime start,
                        @org.springframework.data.repository.query.Param("end") java.time.LocalDateTime end);

        // Total Revenue in Range
        @org.springframework.data.jpa.repository.Query("SELECT SUM(i.totalAmount) FROM Invoice i WHERE i.status = 'PAID' AND i.payTime BETWEEN :start AND :end")
        java.math.BigDecimal findTotalRevenueInRange(
                        @org.springframework.data.repository.query.Param("start") java.time.LocalDateTime start,
                        @org.springframework.data.repository.query.Param("end") java.time.LocalDateTime end);
}