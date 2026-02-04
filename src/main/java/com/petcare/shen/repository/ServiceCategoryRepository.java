package com.petcare.shen.repository;

import com.petcare.shen.entity.ServiceCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ServiceCategoryRepository extends JpaRepository<ServiceCategory, Integer> {

    // Lấy danh sách đang hoạt động
    List<ServiceCategory> findByIsActiveTrue();

    // Tìm kiếm
    @Query("SELECT c FROM ServiceCategory c WHERE :keyword IS NULL OR c.categoryName LIKE %:keyword%")
    List<ServiceCategory> searchCategories(@Param("keyword") String keyword);

    // Đếm số lượng dịch vụ trong nhóm (Dùng để check điều kiện Xóa/Khóa)
    @Query("SELECT COUNT(s) FROM ServiceEntity s WHERE s.category.categoryId = :categoryId")
    long countServicesInGroup(@Param("categoryId") Integer categoryId);

    // Đếm số lượng dịch vụ ĐANG HOẠT ĐỘNG trong nhóm (Dùng để check điều kiện Khóa)
    @Query("SELECT COUNT(s) FROM ServiceEntity s WHERE s.category.categoryId = :categoryId AND s.isActive = true")
    long countActiveServicesInGroup(@Param("categoryId") Integer categoryId);

    // --- CẬP NHẬT HÀM TÌM KIẾM CÓ LỌC TRẠNG THÁI ---
    @Query("SELECT c FROM ServiceCategory c WHERE "
            + "(:keyword IS NULL OR c.categoryName LIKE %:keyword%) "
            + "AND (:isActive IS NULL OR c.isActive = :isActive)")
    List<ServiceCategory> searchCategories(@Param("keyword") String keyword, @Param("isActive") Boolean isActive);
}
