package com.petcare.shen.controller;

import com.petcare.shen.entity.*;
import com.petcare.shen.repository.*;
import com.petcare.shen.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/inventory")
public class InventoryController {

    @Autowired
    private MedicineRepository medicineRepo;
    @Autowired
    private SupplierRepository supplierRepo;
    @Autowired
    private ImportBatchRepository batchRepo;
    @Autowired
    private InventoryService inventoryService;
    @Autowired
    private MedicineCategoryRepository categoryRepo;
    @Autowired
    private StockLogRepository stockLogRepo;

    private final String UPLOAD_DIR = "./uploads/product-photos";

    @GetMapping
    public String listInventory(Model model) {
        model.addAttribute("medicines", medicineRepo.findAll());
        model.addAttribute("activeSuppliers", supplierRepo.findByIsActiveTrue());
        model.addAttribute("categories", categoryRepo.findAll());
        model.addAttribute("latestLogs", stockLogRepo.findTop10ByOrderByCreatedAtDesc());

        model.addAttribute("newMedicine", new Medicine());
        model.addAttribute("importBatch", new ImportBatch());

        return "admin/inventory/list";
    }

    @PostMapping("/create")
    public String createMedicine(@ModelAttribute Medicine medicine,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestParam(value = "categoryId", required = false) Integer categoryId,
            RedirectAttributes ra) {
        try {
            if (categoryId != null) {
                categoryRepo.findById(categoryId).ifPresent(medicine::setCategory);
            }
            if (imageFile != null && !imageFile.isEmpty()) {
                medicine.setImageUrl(saveImage(imageFile, null));
            }

            medicine.setStockQuantity(0);
            medicine.setIsActive(true);

            medicineRepo.save(medicine);
            ra.addFlashAttribute("successMessage", "Medicine created successfully: " + medicine.getMedicineName());
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", "Creation failed: " + e.getMessage());
        }
        return "redirect:/admin/inventory";
    }

    @PostMapping("/import")
    public String importMedicine(@ModelAttribute ImportBatch batch,
            @RequestParam Integer medicineId,
            @RequestParam Integer supplierId,
            RedirectAttributes ra) {
        try {
            Medicine med = medicineRepo.findById(medicineId).orElseThrow();
            Supplier sup = supplierRepo.findById(supplierId).orElseThrow();

            batch.setMedicine(med);
            batch.setSupplier(sup);

            inventoryService.importMedicine(batch);

            ra.addFlashAttribute("successMessage", "Stock imported successfully!");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", "Import failed: " + e.getMessage());
        }
        return "redirect:/admin/inventory";
    }

    @PostMapping("/update")
    public String updateMedicine(@ModelAttribute Medicine medicine,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestParam(value = "categoryId", required = false) Integer categoryId,
            RedirectAttributes ra) {
        try {
            Medicine currentMed = medicineRepo.findById(medicine.getMedicineId()).orElseThrow();

            if (imageFile != null && !imageFile.isEmpty()) {
                currentMed.setImageUrl(saveImage(imageFile, currentMed.getImageUrl()));
            }

            // Standardized English fields mapping
            currentMed.setMedicineName(medicine.getMedicineName());
            currentMed.setGenericName(medicine.getGenericName());
            currentMed.setConcentration(medicine.getConcentration());
            currentMed.setRegistrationNumber(medicine.getRegistrationNumber());
            currentMed.setSkuCode(medicine.getSkuCode());

            // Unit and Factors (Updated to English Names)
            currentMed.setUnitBox(medicine.getUnitBox());
            currentMed.setUnitBlister(medicine.getUnitBlister());
            currentMed.setUnitPill(medicine.getUnitPill());
            currentMed.setFactorBoxToBlister(medicine.getFactorBoxToBlister());
            currentMed.setFactorBlisterToPill(medicine.getFactorBlisterToPill());

            // Pricing
            currentMed.setPriceBox(medicine.getPriceBox());
            currentMed.setPriceBlister(medicine.getPriceBlister());
            currentMed.setPricePill(medicine.getPricePill());
            currentMed.setMinStockLevel(medicine.getMinStockLevel());

            if (categoryId != null) {
                categoryRepo.findById(categoryId).ifPresent(currentMed::setCategory);
            }

            medicineRepo.save(currentMed);
            ra.addFlashAttribute("successMessage", "Medicine profile updated!");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", "Update failed: " + e.getMessage());
        }
        return "redirect:/admin/inventory";
    }

    // 1. API for Batches (Eye Icon) - Fixed Circular/Lazy Load with Data Mapping
    @GetMapping("/api/batches/{medicineId}")
    @ResponseBody
    public ResponseEntity<?> getBatchesByMedicine(@PathVariable Integer medicineId) {
        try {
            List<ImportBatch> batches = batchRepo.findByMedicine_MedicineIdOrderByExpiryDateAsc(medicineId);
            List<Map<String, Object>> flatData = batches.stream().map(b -> {
                Map<String, Object> m = new HashMap<>();
                m.put("batchNumber", b.getBatchNumber());
                m.put("expiryDate", b.getExpiryDate());
                m.put("remainingQuantity", b.getRemainingQuantity());
                m.put("shelfLocation", b.getShelfLocation() != null ? b.getShelfLocation() : "Unknown");
                return m;
            }).collect(Collectors.toList());
            return ResponseEntity.ok(flatData);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }

    // 2. API for Details (Edit Icon)
    @GetMapping("/api/details/{id}")
    @ResponseBody
    public ResponseEntity<Medicine> getMedicineDetails(@PathVariable Integer id) {
        return medicineRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/toggle-status/{id}")
    public String toggleStatus(@PathVariable Integer id, RedirectAttributes ra) {
        try {
            Medicine med = medicineRepo.findById(id).orElseThrow();
            med.setIsActive(!med.getIsActive());
            medicineRepo.save(med);
            ra.addFlashAttribute("successMessage", "Status toggled!");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/admin/inventory";
    }

    private String saveImage(MultipartFile file, String oldFileName) throws IOException {
        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) Files.createDirectories(uploadPath);
        if (oldFileName != null) Files.deleteIfExists(uploadPath.resolve(oldFileName));

        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Files.copy(file.getInputStream(), uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
        return fileName;
    }

    @PostMapping("/category/create")
    public String createCategory(@RequestParam String categoryName, RedirectAttributes ra) {
        try {
            MedicineCategory cat = new MedicineCategory();
            cat.setCategoryName(categoryName);
            categoryRepo.save(cat);
            ra.addFlashAttribute("successMessage", "Category added!");
        } catch (Exception e) { ra.addFlashAttribute("errorMessage", e.getMessage()); }
        return "redirect:/admin/inventory";
    }

    @PostMapping("/category/update")
    public String updateCategory(@RequestParam Integer categoryId, @RequestParam String categoryName, RedirectAttributes ra) {
        try {
            MedicineCategory cat = categoryRepo.findById(categoryId).orElseThrow();
            cat.setCategoryName(categoryName);
            categoryRepo.save(cat);
            ra.addFlashAttribute("successMessage", "Category updated!");
        } catch (Exception e) { ra.addFlashAttribute("errorMessage", e.getMessage()); }
        return "redirect:/admin/inventory";
    }

    @GetMapping("/category/delete/{id}")
    public String deleteCategory(@PathVariable Integer id, RedirectAttributes ra) {
        try {
            categoryRepo.deleteById(id);
            ra.addFlashAttribute("successMessage", "Category deleted!");
        } catch (Exception e) { ra.addFlashAttribute("errorMessage", "Cannot delete category with medicines!"); }
        return "redirect:/admin/inventory";
    }
}