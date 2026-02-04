package com.petcare.shen.controller;

import com.petcare.shen.dto.ServiceCategoryDTO;
import com.petcare.shen.entity.ServiceCategory;
import com.petcare.shen.service.MedicalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/categories")
public class AdminCategoryController {

    @Autowired
    private MedicalService medicalService;

    // 1. Danh sách & Tìm kiếm
    @GetMapping
    public String listCategories(Model model,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "true") Boolean status) { // Mặc định là Tab Đang hoạt động (true)

        model.addAttribute("categories", medicalService.searchCategories(keyword, status));
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentStatus", status); // Để giữ trạng thái Tab active
        return "admin/categories/list";
    }

    // 2. Form Thêm mới
    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("categoryDto", new ServiceCategoryDTO()); // Dùng DTO
        return "admin/categories/form";
    }

    // 3. Form Chỉnh sửa
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Integer id, Model model) {
        try {
            ServiceCategory cat = medicalService.getCategoryById(id);

            // Map Entity -> DTO để hiển thị lên form
            ServiceCategoryDTO dto = new ServiceCategoryDTO();
            dto.setCategoryId(cat.getCategoryId());
            dto.setCategoryName(cat.getCategoryName());
            dto.setDescription(cat.getDescription());
            dto.setDetailedInfo(cat.getDetailedInfo());
            dto.setIsActive(cat.getIsActive());
            // (Không map imageFile vì đó là input, nhưng cần gửi object entity để lấy URL
            // ảnh cũ hiển thị)

            model.addAttribute("categoryDto", dto);
            model.addAttribute("currentImage", cat.getImageUrl()); // Gửi thêm URL ảnh cũ

            return "admin/categories/form";
        } catch (Exception e) {
            return "redirect:/admin/categories";
        }
    }

    // 4. Lưu dữ liệu (Nhận DTO)
    @PostMapping("/save")
    public String saveCategory(@ModelAttribute ServiceCategoryDTO dto, RedirectAttributes redirectAttributes) {
        try {
            medicalService.saveCategory(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Category saved successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/admin/categories";
    }

    // 1. Toggle Trạng Thái
    @PostMapping("/toggle/{id}")
    public String toggleStatus(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            medicalService.toggleCategoryStatus(id);
            redirectAttributes.addFlashAttribute("successMessage", "Category status updated.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/categories";
    }

    // 2. Xóa Vĩnh Viễn
    @PostMapping("/delete/{id}")
    public String deleteCategory(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            medicalService.deleteCategoryPermanently(id);
            redirectAttributes.addFlashAttribute("successMessage", "Category deleted permanently.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/categories";
    }
}
