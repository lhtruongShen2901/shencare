package com.petcare.shen.service;

import com.petcare.shen.dto.ServiceCategoryDTO;
import com.petcare.shen.dto.ServiceDTO;
import com.petcare.shen.entity.*;
import com.petcare.shen.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Transactional
public class MedicalService {

    @Autowired
    private ServiceRepository serviceRepo;
    @Autowired
    private ServiceCategoryRepository categoryRepo;
    @Autowired
    private BookingRepository bookingRepo;
    @Autowired
    private ServicePriceRepository priceRepo;
    @Autowired
    private SupplierRepository supplierRepo;

    // =========================================================================
    // PHẦN 1: QUẢN LÝ DỊCH VỤ (SERVICES)
    // =========================================================================
    public List<ServiceEntity> getAllServices() {
        return serviceRepo.findAll();
    }

    public List<ServiceEntity> getActiveServices() {
        return serviceRepo.findByIsActiveTrue();
    }

    public ServiceEntity getServiceById(Integer id) {
        return serviceRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Dịch vụ không tìm thấy!"));
    }

    /**
     * Tìm kiếm dịch vụ theo tên chính xác (Không phân biệt hoa thường)
     */
    public ServiceEntity getServiceByName(String name) {
        return serviceRepo.findByServiceNameIgnoreCase(name).orElse(null);
    }

    /**
     * LOGIC LƯU DỊCH VỤ & BẢNG GIÁ LINH HOẠT
     */
    public void saveService(ServiceDTO dto) throws IOException {
        // --- BỔ SUNG KIỂM TRA TRÙNG TÊN ---
        serviceRepo.findByServiceNameIgnoreCase(dto.getServiceName()).ifPresent(existing -> {
            if (dto.getServiceId() == null || !dto.getServiceId().equals(existing.getServiceId())) {
                throw new RuntimeException("DUPLICATE_NAME:" + dto.getServiceName());
            }
        });

        ServiceEntity service;
        if (dto.getServiceId() != null) {
            service = serviceRepo.findById(dto.getServiceId())
                    .orElseThrow(() -> new RuntimeException("Dịch vụ không tồn tại!"));
        } else {
            service = new ServiceEntity();
        }

        // 1. Map dữ liệu cơ bản
        service.setServiceName(dto.getServiceName());
        service.setPrice(dto.getPrice());
        service.setDurationMinutes(dto.getDurationMinutes());
        service.setDescription(dto.getDescription());
        service.setDetailedDescription(dto.getDetailedDescription());
        service.setPreRequisites(dto.getPreRequisites());

        // 2. Gán Nhóm
        if (dto.getCategoryId() != null) {
            ServiceCategory cat = categoryRepo.findById(dto.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Nhóm dịch vụ không hợp lệ"));
            service.setCategory(cat);
        }

        // 3. Upload ảnh
        if (dto.getImageFile() != null && !dto.getImageFile().isEmpty()) {
            String fileName = "svc_" + System.currentTimeMillis() + "_" + dto.getImageFile().getOriginalFilename();
            saveFile("./uploads/service-photos", fileName, dto.getImageFile());
            service.setImageUrl(fileName);
        }

        // 4. XỬ LÝ BẢNG GIÁ LINH HOẠT
        service.getPriceList().clear();
        if (dto.getPrices() != null && !dto.getPrices().isEmpty()) {
            for (ServiceDTO.ServicePriceDTO spDto : dto.getPrices()) {
                if (spDto.getCalculatedPrice() != null) {
                    ServicePrice sp = new ServicePrice();
                    sp.setPetType(spDto.getPetType());
                    sp.setGender(spDto.getGender());
                    sp.setMinWeight(spDto.getMinWeight());
                    sp.setMaxWeight(spDto.getMaxWeight());
                    sp.setMinAgeMonths(spDto.getMinAgeMonths());
                    sp.setMaxAgeMonths(spDto.getMaxAgeMonths());
                    sp.setCalculatedPrice(spDto.getCalculatedPrice());
                    sp.setDescription(spDto.getDescription());
                    service.addPrice(sp);
                }
            }
        }

        // 5. Bảo vệ trạng thái kinh doanh
        boolean newStatus = dto.getIsActive() != null ? dto.getIsActive() : true;
        if (!newStatus && service.getIsActive() && service.getServiceId() != null) {
            long activeBookings = bookingRepo.countActiveBookingsForService(service.getServiceId());
            if (activeBookings > 0) {
                throw new RuntimeException("Không thể ngừng kinh doanh vì đang có lịch hẹn chưa hoàn thành!");
            }
        }
        service.setIsActive(newStatus);
        serviceRepo.save(service);
    }

/**
     * CALCULATE MATCHED PRICE
     * Optimized to handle null values, prioritize specific rules, and fallback correctly.
     */
    public BigDecimal calculateMatchedPrice(Integer serviceId, String petType, String gender, Double weight, Integer ageMonths) {
        // Fetch service with its price rules
        ServiceEntity service = getServiceById(serviceId);
        List<ServicePrice> rules = priceRepo.findByService_ServiceId(serviceId);

        // If no flexible pricing rules exist, return the base price
        if (rules == null || rules.isEmpty()) {
            return service.getPrice();
        }

        // Standardize input for comparison to avoid null issues and case sensitivity
        final String searchType = (petType != null) ? petType.trim() : "UNKNOWN";
        final String searchGender = (gender != null) ? gender.trim() : "UNKNOWN";
        final double searchWeight = (weight != null) ? weight : -1.0; // Use -1 to indicate invalid/missing weight
        final int searchAge = (ageMonths != null) ? ageMonths : -1;

        for (ServicePrice rule : rules) {
            boolean isMatch = true;

            // 1. Match Pet Type (Species)
            if (rule.getPetType() != null && !rule.getPetType().equalsIgnoreCase("ALL")) {
                if (!rule.getPetType().equalsIgnoreCase(searchType)) {
                    isMatch = false;
                }
            }

            // 2. Match Gender
            if (isMatch && rule.getGender() != null && !rule.getGender().equalsIgnoreCase("ALL")) {
                if (!rule.getGender().equalsIgnoreCase(searchGender)) {
                    isMatch = false;
                }
            }

            // 3. Match Weight Range
            if (isMatch) {
                if (searchWeight >= 0) { // If weight is provided by the doctor
                    if (rule.getMinWeight() != null && searchWeight < rule.getMinWeight()) {
                        isMatch = false;
                    }
                    if (rule.getMaxWeight() != null && searchWeight > rule.getMaxWeight()) {
                        isMatch = false;
                    }
                } else if (rule.getMinWeight() != null || rule.getMaxWeight() != null) {
                    // If the rule requires a weight but none was provided, it's not a match
                    isMatch = false;
                }
            }

            // 4. Match Age Range (Only if age is provided)
            if (isMatch && searchAge >= 0) {
                if (rule.getMinAgeMonths() != null && searchAge < rule.getMinAgeMonths()) {
                    isMatch = false;
                }
                if (rule.getMaxAgeMonths() != null && searchAge > rule.getMaxAgeMonths()) {
                    isMatch = false;
                }
            }

            // If all conditions for this rule are met, return its calculated price
            if (isMatch) {
                return rule.getCalculatedPrice();
            }
        }

        // Fallback to default base price if no rules matched
        return service.getPrice();
    }

    /**
     * CLEANUP OLD FILES (Add this to helper section)
     */
    private void deleteOldFile(String dir, String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return;
        }
        try {
            Path filePath = Paths.get(dir).resolve(fileName);
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            System.err.println("Could not delete old file: " + fileName);
        }
    }

    public void toggleServiceStatus(Integer id) {
        ServiceEntity service = getServiceById(id);
        if (service.getIsActive() && bookingRepo.countActiveBookingsForService(id) > 0) {
            throw new RuntimeException("Đang có lịch hẹn chưa hoàn thành!");
        }
        service.setIsActive(!service.getIsActive());
        serviceRepo.save(service);
    }

    public void deleteServicePermanently(Integer id) {
        if (bookingRepo.countTotalUsageOfService(id) > 0) {
            throw new RuntimeException("Dịch vụ này đã có lịch sử giao dịch. Chỉ có thể 'Ngừng kinh doanh'.");
        }
        serviceRepo.deleteById(id);
    }

    // =========================================================================
    // PHẦN 2: QUẢN LÝ DANH MỤC (CATEGORIES)
    // =========================================================================
    public List<ServiceCategory> getAllCategories() {
        return categoryRepo.findAll();
    }

    public ServiceCategory getCategoryById(Integer id) {
        return categoryRepo.findById(id).orElseThrow(() -> new RuntimeException("Danh mục không tồn tại!"));
    }

    public void saveCategory(ServiceCategoryDTO dto) throws IOException {
        ServiceCategory category = (dto.getCategoryId() != null)
                ? categoryRepo.findById(dto.getCategoryId()).orElseThrow(() -> new RuntimeException("Lỗi"))
                : new ServiceCategory();

        category.setCategoryName(dto.getCategoryName());
        category.setDescription(dto.getDescription());
        category.setDetailedInfo(dto.getDetailedInfo());
        if (dto.getIsActive() != null) {
            category.setIsActive(dto.getIsActive());
        }

        if (dto.getImageFile() != null && !dto.getImageFile().isEmpty()) {
            String fileName = "cat_" + System.currentTimeMillis() + "_" + dto.getImageFile().getOriginalFilename();
            saveFile("./uploads/category-photos", fileName, dto.getImageFile());
            category.setImageUrl(fileName);
        }
        categoryRepo.save(category);
    }

    public void toggleCategoryStatus(Integer id) {
        ServiceCategory cat = getCategoryById(id);
        if (cat.getIsActive() && categoryRepo.countActiveServicesInGroup(id) > 0) {
            throw new RuntimeException("Đang có dịch vụ con hoạt động!");
        }
        cat.setIsActive(!cat.getIsActive());
        categoryRepo.save(cat);
    }

    public void deleteCategoryPermanently(Integer id) {
        if (categoryRepo.countServicesInGroup(id) > 0) {
            throw new RuntimeException("Nhóm đang chứa dịch vụ!");
        }
        categoryRepo.deleteById(id);
    }

    public List<ServiceEntity> searchServices(String kw, Boolean active) {
        return serviceRepo.searchServices(kw, active);
    }

    public List<ServiceCategory> searchCategories(String kw, Boolean active) {
        return categoryRepo.searchCategories(kw, active);
    }

    // =========================================================================
    // PHẦN 3: QUẢN LÝ NHÀ CUNG CẤP (SUPPLIERS)
    // =========================================================================
    /**
     * Cập nhật trạng thái hợp tác NCC kèm lý do và chứng từ
     */
    @Transactional
    public void updateStatusWithReason(Integer id, String reason, MultipartFile[] files) throws IOException {
        com.petcare.shen.entity.Supplier s = supplierRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Nhà cung cấp không tồn tại!"));

        boolean newStatus = !s.getIsActive();
        LocalDateTime now = LocalDateTime.now();
        String timeStr = now.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        String statusIcon = newStatus ? "✅ TÁI HỢP TÁC" : "🚫 NGƯNG HỢP TÁC";
        String historyEntry = String.format("\n%s [%s]\n👉 Lý do: %s", statusIcon, timeStr, reason);
        s.setCooperationHistory((s.getCooperationHistory() != null ? s.getCooperationHistory() : "") + historyEntry);

        if (files != null) {
            for (MultipartFile file : files) {
                if (!file.isEmpty()) {
                    String fileName = "doc_" + System.currentTimeMillis() + "_" + file.getOriginalFilename();
                    saveFile("./uploads/supplier-docs", fileName, file);
                    s.getDocumentUrls().add(fileName);
                }
            }
        }

        s.setIsActive(newStatus);
        s.setLastStatusChange(now);
        s.setStopDate(newStatus ? null : now);
        supplierRepo.save(s);
    }

    // =========================================================================
    // HÀM HỖ TRỢ (HELPERS)
    // =========================================================================
    private void saveFile(String dir, String fileName, MultipartFile file) throws IOException {
        Path uploadPath = Paths.get(dir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        try (InputStream is = file.getInputStream()) {
            Files.copy(is, uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
