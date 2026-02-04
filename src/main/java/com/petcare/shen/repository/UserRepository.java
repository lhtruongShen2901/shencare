package com.petcare.shen.repository;

import com.petcare.shen.entity.Role;
import com.petcare.shen.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    
    Optional<User> findByEmail(String email);
    Optional<User> findByPhoneNumber(String phoneNumber);
    Optional<User> findByCitizenId(String citizenId);

    long countByRole(Role role);

       List<User> findByRoleAndIsActiveTrue(Role role);

    // --- CÂU QUERY MỚI (Đã thêm lọc theo trạng thái isActive) ---
    @Query("SELECT u FROM User u WHERE u.role <> 'CUSTOMER' " +
           "AND (:role IS NULL OR u.role = :role) " +
           "AND (:isActive IS NULL OR u.isActive = :isActive) " + // Thêm dòng này
           "AND (u.fullName LIKE %:keyword% " +
           "     OR u.email LIKE %:keyword% " +
           "     OR u.phoneNumber LIKE %:keyword% " +
           "     OR u.citizenId LIKE %:keyword%)")
    Page<User> searchStaff(@Param("keyword") String keyword, 
                           @Param("role") Role role, 
                           @Param("isActive") Boolean isActive, // Thêm tham số này
                           Pageable pageable);
    
}