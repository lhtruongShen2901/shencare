package com.petcare.shen.controller;

import com.petcare.shen.dto.RegisterRequest; // Đã import đúng file bạn có
import com.petcare.shen.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    // --- LOGIN ---
    @GetMapping("/login")
    public String loginPage() {
        return "common/login"; 
    }

    // --- REGISTER ---
    @GetMapping("/register")
    public String registerPage(Model model) {
        // Gửi object rỗng để form binding
        model.addAttribute("user", new RegisterRequest());
        return "public/register"; 
    }

    @PostMapping("/register")
    public String processRegister(@ModelAttribute("user") RegisterRequest request, Model model) {
        try {
            // Gọi service đăng ký
            userService.registerCustomer(request);
            
            // Thành công -> Về trang login
            return "redirect:/login?success";
            
        } catch (RuntimeException e) {
            // LỖI (Trùng SĐT, Email...) -> Ở lại trang đăng ký
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("user", request); // Giữ lại thông tin khách vừa nhập
            return "public/register"; 
        }
    }
}