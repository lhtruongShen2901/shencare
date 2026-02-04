package com.petcare.shen.repository;

import com.petcare.shen.entity.DoctorProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DoctorProfileRepository extends JpaRepository<DoctorProfile, Integer> {
    // Có thể thêm các hàm tìm kiếm sau này nếu cần, ví dụ:
    // DoctorProfile findByLicenseNumber(String licenseNumber);
    java.util.Optional<DoctorProfile> findByUser(com.petcare.shen.entity.User user);
}