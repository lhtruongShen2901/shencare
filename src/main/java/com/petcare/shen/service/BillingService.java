package com.petcare.shen.service;

import com.petcare.shen.entity.*;
import com.petcare.shen.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BillingService {

    @Autowired
    private InvoiceRepository invoiceRepo;
    @Autowired
    private MedicalRecordRepository medicalRepo;
    @Autowired
    private BookingRepository bookingRepo;
    @Autowired
    private PaymentRepository paymentRepo;
    @Autowired
    private ServiceUsageRepository serviceUsageRepo;
    @Autowired
    private PrescriptionItemRepository prescriptionRepo;
    @Autowired
    private InventoryService inventoryService;

    /**
     * TỰ ĐỘNG GOM TẤT CẢ MẢNH GHÉP GIÁ THÀNH HÓA ĐƠN HOÀN CHỈNH Logic: Dịch vụ
     * chính (Weight-based) + Đa dịch vụ + Thuốc thực mua + Phí đưa đón
     */
    @Transactional
    public Invoice createInvoiceFromMedicalRecord(Integer bookingId, User creator) {
        // 1. Khởi tạo hoặc tìm Hóa đơn cũ
        Invoice invoice = invoiceRepo.findByBooking_BookingId(bookingId).orElseGet(() -> {
            Invoice newInv = new Invoice();
            newInv.setBooking(bookingRepo.findById(bookingId)
                    .orElseThrow(() -> new RuntimeException("Booking not found")));
            return newInv;
        });

        MedicalRecord record = medicalRepo.findByBooking_BookingId(bookingId)
                .orElseThrow(() -> new RuntimeException("Chưa có hồ sơ bệnh án để tính tiền"));

        invoice.setCreatedBy(creator);
        invoice.setCreatedAt(LocalDateTime.now());
        invoice.setStatus("UNPAID");

        // 2. BẮT ĐẦU GOM CÁC MẢNH GHÉP GIÁ
        BigDecimal total = BigDecimal.ZERO;

        // MẢNH 1: Dịch vụ chính (Snapshot giá theo cân nặng từ MedicalRecord)
        if (record.getServicePriceAtTime() != null) {
            total = total.add(record.getServicePriceAtTime());
        }

        // MẢNH 2: Các dịch vụ đa khoa/phát sinh (ServiceUsage)
        List<ServiceUsage> additionalUsages = serviceUsageRepo.findByMedicalRecord_RecordId(record.getRecordId());
        for (ServiceUsage usage : additionalUsages) {
            if (usage.getPriceAtTime() != null) {
                total = total.add(usage.getPriceAtTime());
            }
        }

        // MẢNH 3: Thuốc men (Sử dụng trường boolean purchasedAtClinic và kiểu
        // BigDecimal mới)
        if (record.getPrescriptionItems() != null) {
            for (PrescriptionItem item : record.getPrescriptionItems()) {
                // Kiểm tra trực tiếp trường boolean đã lưu trong DB
                if (Boolean.TRUE.equals(item.isPurchasedAtClinic()) && item.getTotalPrice() != null) {
                    // Không cần ép kiểu BigDecimal.valueOf nữa vì totalPrice đã là BigDecimal
                    total = total.add(item.getTotalPrice());
                }
            }
        }

        // MẢNH 4: Phí dịch vụ đưa đón (Logistics)
        Booking booking = invoice.getBooking();
        if (Boolean.TRUE.equals(booking.getIsPickupRequired())) {
            // Giả định phí vận chuyển cố định là 50,000đ
            total = total.add(new BigDecimal("50000"));
        }

        invoice.setTotalAmount(total);
        return invoiceRepo.save(invoice);
    }

    /**
     * CẬP NHẬT SỐ LƯỢNG / TRẠNG THÁI MUA THUỐC TẠI QUẦY
     */
    @Transactional
    public void updatePrescriptionItem(Integer itemId, Integer quantity, Boolean purchasedAtClinic) {
        PrescriptionItem item = prescriptionRepo.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found"));

        // --- LOGIC KHO (QUAN TRỌNG) ---
        // 1. Phục hồi kho cũ (nếu trước đó đã mua)
        if (Boolean.TRUE.equals(item.isPurchasedAtClinic())) {
            inventoryService.addStock(item.getMedicine().getMedicineId(), item.getQuantity(), item.getUnit(),
                    "Refund/Adjust Inv#" + itemId);
        }

        // 2. Cập nhật thông tin mới
        item.setQuantity(quantity);
        item.setPurchasedAtClinic(purchasedAtClinic);

        // 3. Trừ kho mới (nếu khách đồng ý mua mới)
        if (Boolean.TRUE.equals(purchasedAtClinic)) {
            try {
                inventoryService.deductStock(item.getMedicine().getMedicineId(), quantity, item.getUnit(),
                        "Sale/Adjust Inv#" + itemId);
            } catch (Exception e) {
                // Nếu hết hàng, revert lại purchasedAtClinic = false
                item.setPurchasedAtClinic(false);
                prescriptionRepo.save(item);
                throw new RuntimeException("Không đủ hàng trong kho: " + e.getMessage());
            }
        }

        // Tính lại giá tiền của item này
        if (item.getMedicine() != null) {
            Double priceUnit = "Box".equalsIgnoreCase(item.getUnit()) ? item.getMedicine().getPriceBox()
                    : "Blister".equalsIgnoreCase(item.getUnit()) ? item.getMedicine().getPriceBlister()
                            : item.getMedicine().getPricePill();
            item.setUnitPrice(BigDecimal.valueOf(priceUnit != null ? priceUnit : 0));
        }
        item.calculateTotalPrice(); // Lưu lại giá mới
        prescriptionRepo.save(item);

        // Trigger tính lại tổng hóa đơn
        MedicalRecord record = item.getMedicalRecord();
        if (record != null) {
            Invoice invoice = invoiceRepo.findByBooking_BookingId(record.getBooking().getBookingId()).orElse(null);
            if (invoice != null && !"PAID".equals(invoice.getStatus())) {
                recalculateInvoiceTotal(invoice);
            }
        }
    }

    /**
     * TÍNH LẠI TỔNG TIỀN HÓA ĐƠN (GỌI SAU KHI UPDATE ITEM)
     */
    @Transactional
    public void recalculateInvoiceTotal(Invoice invoiceInput) {
        // IMPORTANT: Reload Invoice to ensure it is attached to the current Transaction
        // Fixes LazyInitializationException when accessing invoice.getBooking()
        Invoice invoice = invoiceRepo.findById(invoiceInput.getInvoiceId())
                .orElseThrow(() -> new RuntimeException("Invoice not found during recalculation"));

        BigDecimal total = BigDecimal.ZERO;
        MedicalRecord record = medicalRepo.findByBooking_BookingId(invoice.getBooking().getBookingId()).orElse(null);

        if (record != null) {
            // 1. Dịch vụ chính
            if (record.getServicePriceAtTime() != null) {
                total = total.add(record.getServicePriceAtTime());
            }

            // 2. Dịch vụ phụ
            List<ServiceUsage> additionalUsages = serviceUsageRepo.findByMedicalRecord_RecordId(record.getRecordId());
            for (ServiceUsage usage : additionalUsages) {
                if (usage.getPriceAtTime() != null) {
                    total = total.add(usage.getPriceAtTime());
                }
            }

            // 3. Thuốc (Chỉ tính nếu purchasedAtClinic = true)
            if (record.getPrescriptionItems() != null) {
                for (PrescriptionItem item : record.getPrescriptionItems()) {
                    if (Boolean.TRUE.equals(item.isPurchasedAtClinic()) && item.getTotalPrice() != null) {
                        total = total.add(item.getTotalPrice());
                    }
                }
            }
        }

        // 4. Phí vận chuyển
        if (Boolean.TRUE.equals(invoice.getBooking().getIsPickupRequired())) {
            total = total.add(new BigDecimal("50000"));
        }

        invoice.setTotalAmount(total);
        invoiceRepo.save(invoice);
    }

    /**
     * XỬ LÝ THANH TOÁN & ĐÓNG QUY TRÌNH
     */
    @Transactional
    public void processPayment(Integer invoiceId, String method, String transactionCode) {
        Invoice invoice = invoiceRepo.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));

        if ("PAID".equals(invoice.getStatus())) {
            throw new RuntimeException("Hóa đơn này đã được thanh toán");
        }

        // 1. Ghi nhận giao dịch
        Payment payment = new Payment();
        payment.setInvoice(invoice);
        payment.setAmount(invoice.getTotalAmount());
        payment.setPaymentMethod(method);
        payment.setTransactionCode(transactionCode);
        payment.setStatus("SUCCESS");
        payment.setCreatedDate(LocalDateTime.now());
        paymentRepo.save(payment);

        // 2. Chốt trạng thái Hóa đơn
        invoice.setStatus("PAID");
        invoice.setPayTime(LocalDateTime.now());
        invoiceRepo.save(invoice);

        // 3. Chốt trạng thái Lịch hẹn -> Hoàn tất hoàn toàn
        // 3. Chốt trạng thái Lịch hẹn -> Hoàn tất hoàn toàn
        Integer bookingId = invoice.getBooking().getBookingId();
        Booking booking = bookingRepo.findById(bookingId).orElseThrow(() -> new RuntimeException("Booking not found"));
        booking.setStatus("COMPLETED");
        bookingRepo.save(booking);

        // 4. Note: Kho đã được xử lý real-time khi update/create đơn thuốc.
        // Chỉ cần đảm bảo logic revert nếu payment fail (nhưng Mock thì luôn success).
    }

    // =========================================================================
    // [TASK 10] BÁN HÀNG & TÙY CHỈNH HÓA ĐƠN (FLEXIBLE ITEMS)
    // =========================================================================

    /**
     * 1. TẠO BOOKING CHO KHÁCH VÃN LAI (RETAIL SALES)
     * Tư tưởng: Tạo ra 1 Booking "ảo" đã Completed, chỉ dùng để gắn Hóa đơn.
     * Khách hàng: Generic "Khách Lẻ" (Phone: 0000000000).
     */
    @Transactional
    public Invoice createWalkInInvoice(User creator) {
        // A. Tìm/Tạo khách hàng "Khách Lẻ"
        Customer retailCust = customerRepository.findByPhoneNumber("0000000000").orElseGet(() -> {
            Customer c = new Customer();
            c.setPhoneNumber("0000000000");
            c.setFullName("Khách Mua Lẻ");
            c.setAddress("Tại quầy");
            return customerRepository.save(c);
        });

        // B. Tìm/Tạo Pet "N/A"
        Pet retailPet = petRepository.findByCustomer_CustomerIdAndIsDeletedFalse(retailCust.getCustomerId()).stream()
                .findFirst().orElseGet(() -> {
                    Pet p = new Pet();
                    p.setCustomer(retailCust);
                    p.setPetName("N/A");
                    p.setSpecies("Other");
                    p.setPetCode("WALKIN_" + System.currentTimeMillis()); // Generate unique code
                    return petRepository.save(p);
                });

        // C. Tìm Service mặc định (Retail) - hoặc lấy Service đầu tiên tìm thấy
        ServiceEntity retailService = serviceRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new RuntimeException("Chưa có dịch vụ nào trong hệ thống"));

        // D. Tạo Booking "Completed" ngay lập tức
        Booking walkInBooking = new Booking();
        walkInBooking.setCustomer(retailCust);
        walkInBooking.setPet(retailPet);
        walkInBooking.setDoctor(creator); // Gán người tạo là staff hiện tại
        walkInBooking.setCreatedBy(creator);
        walkInBooking.setBookingDate(java.time.LocalDate.now());
        walkInBooking.setStatus("COMPLETED"); // Coi như đã khám xong, chỉ việc tính tiền
        walkInBooking.setService(retailService); // Placeholder
        bookingRepo.save(walkInBooking);

        // E. Tạo Hồ sơ bệnh án Rỗng (Để móc nối ServiceUsage/PrescriptionItem)
        MedicalRecord record = new MedicalRecord();
        record.setBooking(walkInBooking);
        record.setDoctor(creator);
        record.setVisitDate(LocalDateTime.now());
        medicalRepo.save(record);

        // F. Tạo Hóa đơn Rỗng
        return createInvoiceFromMedicalRecord(walkInBooking.getBookingId(), creator);
    }

    /**
     * 2. THÊM DỊCH VỤ VÀO HÓA ĐƠN
     */
    @Transactional
    public void addServiceToInvoice(Integer invoiceId, Integer serviceId) {
        Invoice invoice = invoiceRepo.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));
        // Lấy MedicalRecord từ Booking
        MedicalRecord record = medicalRepo.findByBooking_BookingId(invoice.getBooking().getBookingId())
                .orElseThrow(() -> new RuntimeException("Medical Record not found"));

        ServiceEntity service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new RuntimeException("Service not found"));

        // Tạo ServiceUsage
        ServiceUsage usage = new ServiceUsage();
        usage.setMedicalRecord(record);
        usage.setService(service);
        usage.setQuantity(1);
        usage.setPriceAtTime(service.getPrice()); // Snapshot giá
        usage.setNote("Added at billing");
        serviceUsageRepo.save(usage);

        recalculateInvoiceTotal(invoice);
    }

    /**
     * 3. XÓA DỊCH VỤ KHỎI HÓA ĐƠN
     */
    @Transactional
    public void removeServiceFromInvoice(Integer invoiceId, Integer usageId) {
        serviceUsageRepo.deleteById(usageId);
        // Recalculate
        Invoice invoice = invoiceRepo.findById(invoiceId).orElseThrow();
        recalculateInvoiceTotal(invoice);
    }

    /**
     * 4. THÊM THUỐC VÀO HÓA ĐƠN
     */
    @Transactional
    public void addMedicineToInvoice(Integer invoiceId, Integer medicineId) {
        Invoice invoice = invoiceRepo.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));
        MedicalRecord record = medicalRepo.findByBooking_BookingId(invoice.getBooking().getBookingId())
                .orElseThrow(() -> new RuntimeException("Medical Record not found"));

        Medicine medicine = medicineRepository.findById(medicineId)
                .orElseThrow(() -> new RuntimeException("Medicine not found"));

        // Tạo PrescriptionItem
        PrescriptionItem item = new PrescriptionItem();
        item.setMedicalRecord(record);
        item.setMedicine(medicine);
        item.setMedicineName(medicine.getMedicineName());
        item.setQuantity(1);
        item.setUnit(medicine.getUnitBox()); // Mặc định đơn vị Hộp (hoặc logic khác)
        // Set giá snapshot (Logic chọn giá theo Unit, mặc định)
        item.setUnitPrice(BigDecimal.valueOf(medicine.getPriceBox() != null ? medicine.getPriceBox() : 0));
        item.setPurchasedAtClinic(true); // Mặc định là mua luôn
        item.setNote("Retail Sale");
        item.calculateTotalPrice();

        // Trừ kho ngay lập tức (Vì purchasedAtClinic = true)
        try {
            inventoryService.deductStock(medicineId, 1, item.getUnit(), "Retail Add Inv#" + invoiceId);
        } catch (Exception e) {
            throw new RuntimeException("Không đủ hàng: " + e.getMessage());
        }

        prescriptionRepo.save(item);
        recalculateInvoiceTotal(invoice);
    }

    /**
     * 5. XÓA THUỐC KHỎI HÓA ĐƠN
     */
    @Transactional
    public void removeMedicineFromInvoice(Integer invoiceId, Integer itemId) {
        PrescriptionItem item = prescriptionRepo.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found"));

        // Hoàn kho nếu đang là đã mua
        if (Boolean.TRUE.equals(item.isPurchasedAtClinic())) {
            inventoryService.addStock(item.getMedicine().getMedicineId(), item.getQuantity(), item.getUnit(),
                    "Retail Remove Inv#" + invoiceId);
        }

        prescriptionRepo.delete(item);

        Invoice invoice = invoiceRepo.findById(invoiceId).orElseThrow();
        recalculateInvoiceTotal(invoice);
    }

    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private PetRepository petRepository;
    @Autowired
    private ServiceRepository serviceRepository;
    @Autowired
    private MedicineRepository medicineRepository;

}
