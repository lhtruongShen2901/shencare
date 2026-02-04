package com.petcare.shen.controller;

import com.petcare.shen.dto.ServiceDTO;
import com.petcare.shen.entity.ServiceEntity;
import com.petcare.shen.entity.ServicePrice;
import com.petcare.shen.service.MedicalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/services")
public class AdminServiceController {

    @Autowired
    private MedicalService medicalService;

    // 1. Danh sách dịch vụ
    @GetMapping
    public String listServices(Model model,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "true") Boolean status) {

        model.addAttribute("services", medicalService.searchServices(keyword, status));
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentStatus", status);
        return "admin/services/list";
    }

    // 2. Form Tạo mới
    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("serviceDto", new ServiceDTO());
        model.addAttribute("categories", medicalService.getAllCategories());
        return "admin/services/form";
    }

    // 3. Form Chỉnh sửa (ĐÃ CẬP NHẬT LOGIC MAPPING GIÁ LINH HOẠT)
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Integer id, Model model) {
        try {
            ServiceEntity service = medicalService.getServiceById(id);

            // Map dữ liệu cơ bản
            ServiceDTO dto = new ServiceDTO();
            dto.setServiceId(service.getServiceId());
            dto.setServiceName(service.getServiceName());
            dto.setPrice(service.getPrice()); // Giá mặc định
            dto.setDurationMinutes(service.getDurationMinutes());
            dto.setDescription(service.getDescription());
            dto.setDetailedDescription(service.getDetailedDescription());
            dto.setPreRequisites(service.getPreRequisites());
            dto.setIsActive(service.getIsActive());
            dto.setFormTemplate(service.getFormTemplate());

            if (service.getCategory() != null) {
                dto.setCategoryId(service.getCategory().getCategoryId());
            }

            // =========================================================
            // CẬP NHẬT MỚI: Mapping danh sách giá linh hoạt từ Entity sang DTO
            // =========================================================
            if (service.getPriceList() != null && !service.getPriceList().isEmpty()) {
                List<ServiceDTO.ServicePriceDTO> priceDtos = service.getPriceList().stream().map(sp -> {
                    ServiceDTO.ServicePriceDTO spDto = new ServiceDTO.ServicePriceDTO();
                    spDto.setPriceId(sp.getPriceId());
                    spDto.setPetType(sp.getPetType());
                    spDto.setGender(sp.getGender());
                    spDto.setMinWeight(sp.getMinWeight());
                    spDto.setMaxWeight(sp.getMaxWeight());
                    spDto.setMinAgeMonths(sp.getMinAgeMonths());
                    spDto.setMaxAgeMonths(sp.getMaxAgeMonths());
                    spDto.setCalculatedPrice(sp.getCalculatedPrice());
                    spDto.setDescription(sp.getDescription());
                    return spDto;
                }).collect(Collectors.toList());

                dto.setPrices(priceDtos);
            }

            model.addAttribute("serviceDto", dto);
            model.addAttribute("currentImage", service.getImageUrl());
            model.addAttribute("categories", medicalService.getAllCategories());

            return "admin/services/form";
        } catch (Exception e) {
            return "redirect:/admin/services";
        }
    }

    // 4. Lưu dữ liệu (Thêm mới hoặc Cập nhật)
    @PostMapping("/save")
    public String saveService(@ModelAttribute ServiceDTO dto, RedirectAttributes redirectAttributes) {
        try {
            medicalService.saveService(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Service saved successfully!");
        } catch (Exception e) {
            String msg = e.getMessage();
            if (msg != null && msg.startsWith("DUPLICATE_NAME:")) {
                String serviceName = msg.split(":")[1];
                // Thay vì errorMessage (Đỏ), chúng ta dùng warningMessage (Vàng)
                redirectAttributes.addFlashAttribute("warningMessage",
                        "Warning: Service '" + serviceName
                                + "' already exists. Please check the list to avoid duplicates!");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Error: " + msg);
            }
        }
        return "redirect:/admin/services";
    }

    // 5. Các phương thức hỗ trợ khác (Toggle, Delete)
    @PostMapping("/toggle/{id}")
    public String toggleService(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            medicalService.toggleServiceStatus(id);
            redirectAttributes.addFlashAttribute("successMessage", "Service status updated.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/services";
    }

    @PostMapping("/delete/{id}")
    public String deleteService(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            medicalService.deleteServicePermanently(id);
            redirectAttributes.addFlashAttribute("successMessage", "Service deleted permanently.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "CANNOT DELETE: " + e.getMessage());
        }
        return "redirect:/admin/services";
    }

    @GetMapping("/api/check-name")
    @ResponseBody
    public java.util.Map<String, Boolean> checkName(@RequestParam String name,
            @RequestParam(required = false) Integer excludeId) {
        boolean exists = false;
        try {
            ServiceEntity existing = medicalService.getServiceByName(name); // Giả định service có hàm này
            if (existing != null) {
                if (excludeId == null || !existing.getServiceId().equals(excludeId)) {
                    exists = true;
                }
            }
        } catch (Exception e) {
            /* ignore */ }

        java.util.Map<String, Boolean> response = new java.util.HashMap<>();
        response.put("exists", exists);
        return response;
    }
}
