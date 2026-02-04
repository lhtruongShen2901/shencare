package com.petcare.shen.repository;

import com.petcare.shen.entity.ServicePrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ServicePriceRepository extends JpaRepository<ServicePrice, Integer> {
    
    // Tìm tất cả cấu hình giá của một dịch vụ cụ thể
    List<ServicePrice> findByService_ServiceId(Integer serviceId);
}