package com.petcare.shen.controller;

import com.petcare.shen.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalControllerAdvice {

    @Autowired
    private UserRepository userRepo;

    @ModelAttribute
    public void addUserStats(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            String email = auth.getName();
            // Try to find in Users table (Staff)
            userRepo.findByEmail(email).ifPresent(user -> {
                model.addAttribute("currentUser", user);
            });

            // Note: Customers are in a different table.
            // If we want detailed customer info everywhere, we'd need to check CustomerRepo
            // too.
            // But main layout sidebar for generic users seems to focus on Staff/Admin
            // structure.
            // For now, only Staff (User entity) has 'avatar' field in this context.
            // (Customer entity logic is separate, focusing on staff per user request
            // context).
        }
    }
}
