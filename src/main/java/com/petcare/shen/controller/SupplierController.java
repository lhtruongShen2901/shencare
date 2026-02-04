package com.petcare.shen.controller;

import com.petcare.shen.entity.ImportBatch;
import com.petcare.shen.entity.Supplier;
import com.petcare.shen.repository.ImportBatchRepository;
import com.petcare.shen.repository.SupplierRepository;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/admin/suppliers")
public class SupplierController {

    @Autowired
    private SupplierRepository supplierRepo;

    @Autowired
    private ImportBatchRepository batchRepo;

    private final String LOGO_DIR = "./uploads/supplier-logos";
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @GetMapping
    public String listSuppliers(Model model, @RequestParam(required = false) String keyword) {
        List<Supplier> list = (keyword != null && !keyword.isEmpty())
                ? supplierRepo.searchSuppliers(keyword)
                : supplierRepo.findAll();

        model.addAttribute("suppliers", list);
        model.addAttribute("newSupplier", new Supplier());
        return "admin/supplier/list";
    }

    @PostMapping("/save")
    public String saveSupplier(@ModelAttribute Supplier supplier,
            @RequestParam(value = "logoFile", required = false) MultipartFile logoFile,
            RedirectAttributes ra) {
        try {
            LocalDateTime now = LocalDateTime.now();
            String timeStr = now.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

            if (supplier.getSupplierId() == null) {
                // --- CREATE NEW ---
                if (supplierRepo.findByTaxCode(supplier.getTaxCode()).isPresent()) {
                    throw new Exception("Tax Code [" + supplier.getTaxCode() + "] already exists!");
                }
                if (supplierRepo.findByPhoneNumber(supplier.getPhoneNumber()).isPresent()) {
                    throw new Exception("Phone Number [" + supplier.getPhoneNumber() + "] is already in use!");
                }

                supplier.setIsActive(true);
                supplier.setStartDate(now);
                supplier.setLastStatusChange(now);

                String log = "👉 [" + timeStr + "] Started cooperation.";
                if (supplier.getNote() != null && !supplier.getNote().isEmpty()) {
                    log += "\n- Note: " + supplier.getNote();
                }
                supplier.setCooperationHistory(log);

            } else {
                // --- UPDATE ---
                Supplier existing = supplierRepo.findById(supplier.getSupplierId())
                        .orElseThrow(() -> new Exception("Supplier not found!"));

                // Safely check Tax Code uniqueness
                String newTax = supplier.getTaxCode();
                String oldTax = existing.getTaxCode();
                if (newTax != null && !newTax.isEmpty()) {
                    if ((oldTax == null || !oldTax.equals(newTax))
                            && supplierRepo.findByTaxCode(newTax).isPresent()) {
                        throw new Exception("New Tax Code already exists!");
                    }
                }

                // Safely check Phone Number uniqueness
                // (Assuming phone is mandatory or at least should be unique if present)
                if (!existing.getPhoneNumber().equals(supplier.getPhoneNumber())
                        && supplierRepo.findByPhoneNumber(supplier.getPhoneNumber()).isPresent()) {
                    throw new Exception("New Phone Number already exists!");
                }

                // Keep history data
                supplier.setLogoUrl(existing.getLogoUrl());
                supplier.setIsActive(existing.getIsActive());
                supplier.setStartDate(existing.getStartDate());
                supplier.setStopDate(existing.getStopDate());
                supplier.setLastStatusChange(existing.getLastStatusChange());
                supplier.setCooperationHistory(existing.getCooperationHistory());

                // Log update if note changes
                if (supplier.getNote() != null && !supplier.getNote().trim().isEmpty()
                        && !supplier.getNote().equals(existing.getNote())) {
                    String updateLog = supplier.getCooperationHistory() + "\n📝 [" + timeStr + "] Info Update: "
                            + supplier.getNote();
                    supplier.setCooperationHistory(updateLog);
                }
            }

            // --- HANDLE LOGO & CLEANUP ---
            if (logoFile != null && !logoFile.isEmpty()) {
                Path uploadPath = Paths.get(LOGO_DIR);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                // Delete old logo
                if (supplier.getSupplierId() != null && supplier.getLogoUrl() != null) {
                    Files.deleteIfExists(uploadPath.resolve(supplier.getLogoUrl()));
                }

                String fileName = System.currentTimeMillis() + "_" + logoFile.getOriginalFilename();
                Files.copy(logoFile.getInputStream(), uploadPath.resolve(fileName),
                        StandardCopyOption.REPLACE_EXISTING);
                supplier.setLogoUrl(fileName);
            }

            supplierRepo.save(supplier);
            String action = (supplier.getSupplierId() == null) ? "Added" : "Updated";
            ra.addFlashAttribute("successMessage",
                    action + " supplier [" + supplier.getSupplierName() + "] successfully!");

        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
            ra.addFlashAttribute("newSupplier", supplier);
        }
        return "redirect:/admin/suppliers";
    }

    @PostMapping("/toggle/{id}")
    public String toggleStatus(
            @PathVariable Integer id,
            @RequestParam("reason") String reason, // Reason from Modal
            @RequestParam("docFiles") MultipartFile[] docFiles, // Multiple doc files
            RedirectAttributes ra) {
        try {
            Supplier s = supplierRepo.findById(id).orElseThrow(() -> new Exception("Supplier not found!"));
            LocalDateTime now = LocalDateTime.now();
            String timeStr = now.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

            boolean newStatus = !s.getIsActive();
            s.setIsActive(newStatus);
            s.setLastStatusChange(now);

            // 1. Log cycle with REASON
            String statusIcon = newStatus ? "✅ RESUMED" : "🚫 SUSPENDED";
            String historyEntry = String.format("\n%s [%s]\n👉 Reason: %s", statusIcon, timeStr, reason);

            String oldHistory = s.getCooperationHistory() != null ? s.getCooperationHistory() : "";
            s.setCooperationHistory(oldHistory + historyEntry);

            // 2. Handle Document Uploads
            if (docFiles != null && docFiles.length > 0) {
                Path uploadPath = Paths.get("./uploads/supplier-docs");
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                for (MultipartFile file : docFiles) {
                    if (!file.isEmpty()) {
                        String fileName = "doc_" + System.currentTimeMillis() + "_" + file.getOriginalFilename();
                        try (InputStream inputStream = file.getInputStream()) {
                            Files.copy(inputStream, uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
                            s.getDocumentUrls().add(fileName); // Add to Entity list
                        }
                    }
                }
            }

            s.setStopDate(newStatus ? null : now);
            supplierRepo.save(s);

            String msg = newStatus ? "Resumed cooperation with " : "Suspended cooperation with ";
            ra.addFlashAttribute("successMessage", msg + s.getSupplierName());

        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/admin/suppliers";
    }

    @GetMapping("/api/details/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getSupplierDetails(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        try {
            // Use findById and check existence
            Supplier s = supplierRepo.findById(id)
                    .orElseThrow(() -> new Exception("Supplier does not exist in the system!"));

            // 1. Basic Flat Data
            response.put("status", "success");
            response.put("name", s.getSupplierName());
            response.put("taxCode", s.getTaxCode() != null ? s.getTaxCode() : "N/A");
            response.put("phone", s.getPhoneNumber() != null ? s.getPhoneNumber() : "N/A");
            response.put("email", s.getEmail() != null ? s.getEmail() : "N/A");
            response.put("isActive", s.getIsActive());
            response.put("historyLog",
                    s.getCooperationHistory() != null ? s.getCooperationHistory() : "No cooperation history yet.");

            // 2. Xử lý Chứng từ (Ép kiểu sang ArrayList thuần túy để tránh lỗi Lazy
            // Loading/Proxy)
            List<String> images = new ArrayList<>();
            try {
                if (s.getDocumentUrls() != null) {
                    // Kích hoạt load dữ liệu và copy sang danh sách mới
                    images.addAll(s.getDocumentUrls());
                }
            } catch (org.hibernate.LazyInitializationException e) {
                // Backup nếu lỗi Lazy Loading xảy ra ngoài dự kiến
                System.err.println("Lazy Load Error: " + e.getMessage());
            }
            response.put("documentUrls", images);

            // 3. Tính toán và lấy lịch sử lô hàng
            List<ImportBatch> history = batchRepo.findBySupplier_SupplierIdOrderByImportDateDesc(id);

            double totalSpend = history.stream()
                    .mapToDouble(b -> b.getImportPriceTotal() != null ? b.getImportPriceTotal() : 0.0)
                    .sum();

            response.put("totalSpend", totalSpend);
            response.put("totalOrders", history.size());

            // 4. Map thủ công đơn hàng (Triệt tiêu hoàn toàn quan hệ hai chiều)
            List<Map<String, Object>> orderList = history.stream().map(batch -> {
                Map<String, Object> m = new HashMap<>();
                m.put("batchNumber", batch.getBatchNumber());
                m.put("date", batch.getImportDate() != null
                        ? new java.text.SimpleDateFormat("dd/MM/yyyy").format(batch.getImportDate())
                        : "N/A");
                m.put("total", batch.getImportPriceTotal() != null ? batch.getImportPriceTotal() : 0.0);
                return m;
            }).collect(Collectors.toList());

            response.put("orders", orderList);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            // Log error detailed
            e.printStackTrace();
            response.put("status", "error");
            response.put("message", "Processing Error: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
