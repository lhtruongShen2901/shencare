package com.petcare.shen.controller;

import com.petcare.shen.entity.User;
import com.petcare.shen.repository.UserRepository;
import com.petcare.shen.util.FileUploadUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private com.petcare.shen.repository.DoctorProfileRepository doctorProfileRepo;
    @Autowired
    private com.petcare.shen.repository.ReceptionistProfileRepository receptionistProfileRepo;

    // Helper method to get logged-in user consistently
    private User getLoggedInUser(Authentication auth) {
        if (auth == null)
            return null;

        String identifier = auth.getName();
        // Handle Google Login (OAuth2)
        if (auth.getPrincipal() instanceof org.springframework.security.oauth2.core.user.OAuth2User) {
            org.springframework.security.oauth2.core.user.OAuth2User oauthUser = (org.springframework.security.oauth2.core.user.OAuth2User) auth
                    .getPrincipal();
            String email = oauthUser.getAttribute("email");
            if (email != null) {
                identifier = email;
            }
        }

        // Try finding by Email first, then Phone
        User user = userRepo.findByEmail(identifier).orElse(null);
        if (user == null) {
            user = userRepo.findByPhoneNumber(identifier).orElse(null);
        }
        return user;
    }

    @GetMapping("")
    public String showProfile(Model model, Authentication auth) {
        User user = getLoggedInUser(auth);
        if (user == null)
            return "redirect:/login";

        model.addAttribute("user", user);

        // Fetch specialized profile based on Role
        if (user.getRole() == com.petcare.shen.entity.Role.DOCTOR) {
            com.petcare.shen.entity.DoctorProfile docProfile = doctorProfileRepo.findByUser(user).orElse(null);
            model.addAttribute("doctorProfile", docProfile);
        } else if (user.getRole() == com.petcare.shen.entity.Role.RECEPTIONIST) {
            com.petcare.shen.entity.ReceptionistProfile recepProfile = receptionistProfileRepo.findByUser(user)
                    .orElse(null);
            model.addAttribute("receptionistProfile", recepProfile);
        }

        return "profile/index";
    }

    @PostMapping("/update")
    public String updateProfile(@ModelAttribute User tempUser,
            Authentication auth,
            RedirectAttributes ra) {
        User user = getLoggedInUser(auth);
        if (user == null)
            return "redirect:/login";

        // Update fields
        user.setFullName(tempUser.getFullName());
        // Careful: If they change phone number and they logged in with phone, we update
        // it in DB
        // The session relies on the old principal name until re-login, which is fine
        // for now.
        if (tempUser.getPhoneNumber() != null && !tempUser.getPhoneNumber().isEmpty()) {
            user.setPhoneNumber(tempUser.getPhoneNumber());
        }
        user.setCitizenId(tempUser.getCitizenId());

        // Save
        userRepo.save(user);

        ra.addFlashAttribute("successMessage", "Profile updated successfully!");
        return "redirect:/profile";
    }

    @PostMapping("/avatar")
    public String updateAvatar(@RequestParam("avatarItem") MultipartFile multipartFile,
            Authentication auth,
            RedirectAttributes ra) throws IOException {
        User user = getLoggedInUser(auth);
        if (user == null)
            return "redirect:/login";

        if (!multipartFile.isEmpty()) {
            String fileName = StringUtils.cleanPath(multipartFile.getOriginalFilename());
            // Use timestamp to avoid cache/overwrite issues
            String uniqueFileName = System.currentTimeMillis() + "_" + fileName;

            user.setAvatar(uniqueFileName);
            userRepo.save(user);

            // Save file
            String uploadDir = "user-photos";
            FileUploadUtil.saveFile(uploadDir, uniqueFileName, multipartFile);

            ra.addFlashAttribute("successMessage", "Avatar updated successfully!");
        } else {
            ra.addFlashAttribute("errorMessage", "Please select a valid image.");
        }

        return "redirect:/profile";
    }

    @PostMapping("/change-password")
    public String changePassword(@RequestParam("currentPassword") String currentPass,
            @RequestParam("newPassword") String newPass,
            @RequestParam("confirmPassword") String confirmPass,
            Authentication auth,
            RedirectAttributes ra) {
        User user = getLoggedInUser(auth);
        if (user == null)
            return "redirect:/login";

        if (!passwordEncoder.matches(currentPass, user.getPasswordHash())) {
            ra.addFlashAttribute("errorMessage", "Incorrect current password!");
            return "redirect:/profile";
        }

        if (!newPass.equals(confirmPass)) {
            ra.addFlashAttribute("errorMessage", "New passwords do not match!");
            return "redirect:/profile";
        }

        user.setPasswordHash(passwordEncoder.encode(newPass));
        userRepo.save(user);
        ra.addFlashAttribute("successMessage", "Password changed successfully!");

        return "redirect:/profile";
    }
}
