package com.petcare.shen.repository;

import com.petcare.shen.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Integer> {

    // Tìm danh sách các giao dịch thanh toán thuộc về một hóa đơn
    List<Payment> findByInvoice_InvoiceId(Integer invoiceId);

    // Tìm kiếm giao dịch theo mã tham chiếu MoMo hoặc Ngân hàng (để đối soát)
    Optional<Payment> findByTransactionCode(String transactionCode);

    // Tìm các giao dịch thành công của một hóa đơn
    // Tìm các giao dịch thành công của một hóa đơn
    List<Payment> findByInvoice_InvoiceIdAndStatus(Integer invoiceId, String status);

    // [NEW] Thống kê doanh thu theo ngày và phương thức
    @org.springframework.data.jpa.repository.Query("SELECT SUM(p.amount) FROM Payment p WHERE " +
            "p.createdDate >= :startOfDay AND p.createdDate < :endOfDay " +
            "AND p.paymentMethod = :method AND p.status = 'SUCCESS'")
    java.math.BigDecimal sumRevenueByDateAndMethod(
            @org.springframework.data.repository.query.Param("startOfDay") java.time.LocalDateTime startOfDay,
            @org.springframework.data.repository.query.Param("endOfDay") java.time.LocalDateTime endOfDay,
            @org.springframework.data.repository.query.Param("method") String method);
}