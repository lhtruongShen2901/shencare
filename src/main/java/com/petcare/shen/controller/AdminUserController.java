package com.petcare.shen.controller;

import com.petcare.shen.dto.UserCreateDTO;
import com.petcare.shen.entity.DoctorProfile;
import com.petcare.shen.entity.ReceptionistProfile;
import com.petcare.shen.entity.Role;
import com.petcare.shen.entity.User;
import com.petcare.shen.repository.DoctorProfileRepository;
import com.petcare.shen.repository.ReceptionistProfileRepository;
import com.petcare.shen.repository.UserRepository;
import com.petcare.shen.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private UserService userService;

    @Autowired
    private DoctorProfileRepository doctorRepo;

    @Autowired
    private ReceptionistProfileRepository receptionRepo;

    // --- 1. Trang Danh Sách Nhân Sự (Đã cập nhật lọc Trạng Thái) ---
    @GetMapping
    public String listUsers(Model model,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) Boolean isActive) { // Nhận thêm tham số

        // Thống kê nhanh (Giữ nguyên)
        long doctorCount = userRepo.countByRole(Role.DOCTOR);
        long receptionCount = userRepo.countByRole(Role.RECEPTIONIST);
        long adminCount = userRepo.countByRole(Role.ADMIN);

        // Gọi hàm search mới có thêm isActive
        Page<User> userPage = userRepo.searchStaff(keyword, role, isActive, PageRequest.of(page, 10));

        model.addAttribute("users", userPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedRole", role);
        model.addAttribute("selectedStatus", isActive); // Để giữ trạng thái dropdown

        model.addAttribute("doctorCount", doctorCount);
        model.addAttribute("receptionCount", receptionCount);
        model.addAttribute("adminCount", adminCount);

        return "admin/users/list";
    }

    // --- 2. Trang Tạo Mới (Form) ---
    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("userDto", new UserCreateDTO());
        return "admin/users/create";
    }

    // --- 3. Xử lý logic Tạo Mới (ĐÃ CẬP NHẬT: GIỮ FORM KHI LỖI) ---
    @PostMapping("/create")
    public String createUser(@ModelAttribute UserCreateDTO userDto,
            Model model, // Thêm Model để đẩy dữ liệu lại view
            RedirectAttributes redirectAttributes) {
        try {
            userService.createUser(userDto);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Staff " + userDto.getFullName() + " added successfully!");
            return "redirect:/admin/users";
        } catch (Exception e) {
            e.printStackTrace();
            // LỖI: Không redirect mà trả về trang cũ để giữ dữ liệu
            model.addAttribute("errorMessage", "Error creating account: " + e.getMessage());
            model.addAttribute("userDto", userDto); // Trả lại dữ liệu user vừa nhập để fill vào form
            return "admin/users/create";
        }
    }

    // --- 4. Trang Chỉnh Sửa (Edit Form) - ĐÃ CẬP NHẬT ---
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Integer id, Model model) {
        // 1. Lấy User
        User user = userService.getUserById(id);

        // 2. Map dữ liệu từ User Entity sang DTO để hiển thị lên Form
        UserCreateDTO dto = new UserCreateDTO();
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setCitizenId(user.getCitizenId());
        dto.setRole(user.getRole());
        // Password để trống, chỉ nhập khi muốn đổi

        // 3. Map dữ liệu Profile chuyên môn (Nếu có)
        if (user.getRole() == Role.DOCTOR) {
            // Tìm profile bác sĩ (Giả sử bạn đã thêm method findByUserId trong Repo hoặc
            // dùng logic tương đương)
            // Ở đây mình dùng cách stream đơn giản nếu chưa có quan hệ 1-1 trong Entity
            DoctorProfile dp = doctorRepo.findAll().stream()
                    .filter(p -> p.getUser().getUserId().equals(id)).findFirst().orElse(null);

            if (dp != null) {
                dto.setLicenseNumber(dp.getLicenseNumber());
                dto.setSpecialization(dp.getSpecialization());
                dto.setDegree(dp.getDegree());
                dto.setUniversity(dp.getUniversity());
                dto.setYearOfExperience(dp.getYearOfExperience());
            }
        } else if (user.getRole() == Role.RECEPTIONIST) {
            ReceptionistProfile rp = receptionRepo.findAll().stream()
                    .filter(p -> p.getUser().getUserId().equals(id)).findFirst().orElse(null);

            if (rp != null) {
                dto.setReceptionDegree(rp.getDegree());
                dto.setReceptionUniversity(rp.getUniversity());
                dto.setForeignLanguage(rp.getForeignLanguage());
                dto.setReceptionExp(rp.getYearOfExperience());
            }
        }

        // 4. Đẩy dữ liệu ra View
        model.addAttribute("user", user); // Để hiển thị thông tin readonly (Avatar cũ, ID...)
        model.addAttribute("userDto", dto); // Để bind vào Form input
        model.addAttribute("logs", userService.getAuditLogs(id)); // Lịch sử thay đổi

        return "admin/users/edit";
    }

    // --- 5. Xử lý Cập Nhật ---
    @PostMapping("/update/{id}")
    public String updateUser(@PathVariable Integer id, @ModelAttribute UserCreateDTO dto,
            RedirectAttributes redirectAttributes) {
        try {
            String adminEmail = "admin@system"; // Sau này lấy từ session
            userService.updateUser(id, dto, adminEmail);

            redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully!");
            return "redirect:/admin/users";
        } catch (Exception e) {
            e.printStackTrace();
            // QUAN TRỌNG: Trả về errorMessage để hiển thị alert đỏ ở trang edit
            redirectAttributes.addFlashAttribute("errorMessage", "Update failed: " + e.getMessage());
            // Quay lại đúng trang edit của user đó
            return "redirect:/admin/users/edit/" + id;
        }
    }

    // --- 6. Xử lý Xóa Tài Khoản ---
    @PostMapping("/delete/{id}")
    public String deleteUser(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            userService.deleteUser(id, "admin@system");
            redirectAttributes.addFlashAttribute("successMessage", "Staff deleted permanently!");
            return "redirect:/admin/users";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cannot delete: " + e.getMessage());
            return "redirect:/admin/users";
        }
    }

    // --- 7. API Khóa Nhanh Tài Khoản ---
    @GetMapping("/lock/{id}")
    public String lockUser(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            userService.toggleUserStatus(id);
            redirectAttributes.addFlashAttribute("successMessage", "Account status updated!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/users";
    }
}
