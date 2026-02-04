package com.petcare.shen.repository;

import com.petcare.shen.entity.ServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository; // Nên thêm annotation này
import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceRepository extends JpaRepository<ServiceEntity, Integer> {
    // Tìm chính xác theo tên (không phân biệt hoa thường) để kiểm tra trùng
    Optional<ServiceEntity> findByServiceNameIgnoreCase(String serviceName);

    // SỬA LẠI: Đổi Object thành List và đồng bộ tên hàm
    List<ServiceEntity> findAllByIsActiveTrue();

    // Bạn có thể giữ lại hàm này nếu thích dùng tên ngắn hơn (logic giống hệt hàm trên)
    List<ServiceEntity> findByIsActiveTrue();

    // Kiểm tra tên dịch vụ có trùng không
    boolean existsByServiceName(String serviceName);

    // --- THÊM HÀM TÌM KIẾM DỊCH VỤ CÓ LỌC TRẠNG THÁI ---
    @Query("SELECT s FROM ServiceEntity s WHERE "
            + "(:keyword IS NULL OR LOWER(s.serviceName) LIKE LOWER(concat('%', :keyword, '%')) OR LOWER(s.category.categoryName) LIKE LOWER(concat('%', :keyword, '%'))) "
            + "AND (:isActive IS NULL OR s.isActive = :isActive)")
    List<ServiceEntity> searchServices(@Param("keyword") String keyword, @Param("isActive") Boolean isActive);
}