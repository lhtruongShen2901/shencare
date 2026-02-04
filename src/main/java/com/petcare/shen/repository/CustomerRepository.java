package com.petcare.shen.repository;

import com.petcare.shen.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Integer> {

        // 1. Tìm duy nhất (cho login/check trùng cơ bản)
        Optional<Customer> findByPhoneNumber(String phoneNumber);

        // Support login by either Email or Phone
        @Query("SELECT c FROM Customer c WHERE c.email = :login OR c.phoneNumber = :login")
        Optional<Customer> findByEmailOrPhoneNumber(@Param("login") String login);

        Optional<Customer> findByEmail(String email);

        // 2. Tìm kiếm danh sách (cho Admin/Lễ tân tìm ở trang List)
        @Query("SELECT c FROM Customer c WHERE c.isDeleted = false " +
                        "AND (c.fullName LIKE %:keyword% OR c.phoneNumber LIKE %:keyword%)")
        Page<Customer> searchCustomers(@Param("keyword") String keyword, Pageable pageable);

        // =========================================================================
        // 3. [QUAN TRỌNG] TÌM KHÁCH KÈM THEO PET (FIX LỖI LAZY LOAD)
        // =========================================================================
        // Method này dùng cho trang Đặt Lịch (Booking Controller)
        // "LEFT JOIN FETCH" giúp lấy luôn danh sách Pets ngay lập tức, không bị lỗi
        // session đóng.
        // Method này dùng cho trang Đặt Lịch (Booking Controller)
        // "LEFT JOIN FETCH" giúp lấy luôn danh sách Pets ngay lập tức, không bị lỗi
        // session đóng.
        @Query("SELECT DISTINCT c FROM Customer c LEFT JOIN FETCH c.pets WHERE c.phoneNumber = :phone")
        Optional<Customer> findCustomerWithPets(@Param("phone") String phone);

        // Fetch Customer with Pets by Email OR Phone (for Portal)
        @Query("SELECT DISTINCT c FROM Customer c LEFT JOIN FETCH c.pets WHERE c.email = :login OR c.phoneNumber = :login")
        Optional<Customer> findWithPetsByEmailOrPhoneNumber(@Param("login") String login);

        // --- REPORTING QUERIES (FLEXIBLE) ---

        // 1. Daily New Customers
        @Query("SELECT cast(c.createdAt as LocalDate), COUNT(c) FROM Customer c WHERE c.isDeleted = false AND c.createdAt BETWEEN :start AND :end GROUP BY cast(c.createdAt as LocalDate) ORDER BY cast(c.createdAt as LocalDate)")
        java.util.List<Object[]> findDailyNewCustomers(@Param("start") java.time.LocalDateTime start,
                        @Param("end") java.time.LocalDateTime end);

        // 2. Monthly New Customers Range
        @Query("SELECT YEAR(c.createdAt), MONTH(c.createdAt), COUNT(c) FROM Customer c WHERE c.isDeleted = false AND c.createdAt BETWEEN :start AND :end GROUP BY YEAR(c.createdAt), MONTH(c.createdAt) ORDER BY YEAR(c.createdAt), MONTH(c.createdAt)")
        java.util.List<Object[]> findMonthlyNewCustomersRange(@Param("start") java.time.LocalDateTime start,
                        @Param("end") java.time.LocalDateTime end);

        // Total Active Customers All Time (Keep existing)
        @Query("SELECT COUNT(c) FROM Customer c WHERE c.isDeleted = false")
        long countActiveCustomers();

        // --- STATS ---
        long countByCreatedAtBetween(java.time.LocalDateTime start, java.time.LocalDateTime end);
}