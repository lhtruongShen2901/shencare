package com.petcare.shen.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.format.annotation.DateTimeFormat;

import com.petcare.shen.repository.BookingRepository;
import com.petcare.shen.repository.CustomerRepository;
import com.petcare.shen.repository.InvoiceRepository;
import com.petcare.shen.repository.UserRepository;
import com.petcare.shen.entity.Role;
import com.petcare.shen.entity.Booking;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.PageRequest;

@Controller
public class PageController {

    @Autowired
    private InvoiceRepository invoiceRepo;
    @Autowired
    private BookingRepository bookingRepo;
    @Autowired
    private UserRepository userRepo;
    @Autowired
    private CustomerRepository customerRepo;

    // --- Public Pages ---

    // ĐÃ XÓA /login và /register ở đây để tránh xung đột với AuthController

    @GetMapping("/")
    public String showHomePage() {
        // Nếu bạn chưa có file home.html, có thể trỏ tạm về login
        // return "common/login";
        return "public/home"; // Cần tạo file templates/public/home.html
    }

    @GetMapping("/about")
    public String showAboutPage() {
        return "public/about";
    }

    @GetMapping("/contact")
    public String showContactPage() {
        return "public/contact";
    }

    @GetMapping("/access-denied")
    public String showAccessDenied() {
        return "error/403";
    }

    // --- Role-based Dashboards ---

    @GetMapping("/admin/dashboard")
    public String showAdminDashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Model model) {

        if (date == null) {
            date = LocalDate.now();
        }

        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);

        model.addAttribute("currentDate", date);

        // 1. Revenue Today
        BigDecimal todayRevenue = invoiceRepo.findTotalRevenueInRange(startOfDay, endOfDay);
        model.addAttribute("todayRevenue", todayRevenue != null ? todayRevenue : BigDecimal.ZERO);

        // 2. Active Doctors (Total docs for now)
        long activeDoctors = userRepo.countByRole(Role.DOCTOR);
        model.addAttribute("activeDoctors", activeDoctors);

        // 3. New Bookings (Created on that day)
        long newBookings = bookingRepo.countByCreatedAtBetween(startOfDay, endOfDay);
        model.addAttribute("newBookings", newBookings);

        // 4. New Customers (Created on that day)
        long newCustomers = customerRepo.countByCreatedAtBetween(startOfDay, endOfDay);
        model.addAttribute("newCustomers", newCustomers);

        // 5. Recent Activity
        List<Booking> recentBookings = bookingRepo.findTop5RecentBookings(PageRequest.of(0, 5));
        model.addAttribute("recentBookings", recentBookings);

        return "admin/dashboard"; // Trỏ tới templates/admin/dashboard.html
    }

    // @GetMapping("/doctor/dashboard")
    // public String showDoctorDashboard() {
    // return "doctor/dashboard";
    // }

    @Autowired
    private com.petcare.shen.service.MedicalService medicalService;

    // --- HELPER: Get Logged-in Customer ---
    private com.petcare.shen.entity.Customer getLoggedInCustomer(
            org.springframework.security.core.Authentication auth) {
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
        return customerRepo.findWithPetsByEmailOrPhoneNumber(identifier).orElse(null);
    }

    @GetMapping("/portal/dashboard")
    public String publicServiceDashboard(Model model, org.springframework.security.core.Authentication auth) {
        com.petcare.shen.entity.Customer customer = getLoggedInCustomer(auth);

        // If customer is logged in, add to model. If not, it will be null (handled by
        // view).
        if (customer != null) {
            model.addAttribute("customer", customer);
        }

        model.addAttribute("services", medicalService.getActiveServices());
        model.addAttribute("categories", medicalService.getAllCategories());

        return "customer/portal/dashboard";
    }

    @GetMapping("/receptionist/dashboard")
    public String showReceptionistDashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Model model) {

        if (date == null) {
            date = LocalDate.now();
        }
        model.addAttribute("currentDate", date);

        // 1. Fetch Appointments for the selected date
        // Note: Generic method findByBookingDateOrderByStartTimeAsc must exist in
        // BookingRepository
        List<Booking> dayBookings = bookingRepo.findByBookingDateOrderByStartTimeAsc(date);
        model.addAttribute("bookings", dayBookings);

        // 2. Counts for Tabs/Pills
        long countBooked = dayBookings.stream()
                .filter(b -> "BOOKED".equals(b.getStatus()) || "CONFIRMED".equals(b.getStatus())).count();
        long countCheckIn = dayBookings.stream()
                .filter(b -> "CHECKED_IN".equals(b.getStatus()) || "IN_PROGRESS".equals(b.getStatus())).count();
        long countCompleted = dayBookings.stream().filter(b -> "COMPLETED".equals(b.getStatus())).count();

        model.addAttribute("countBooked", countBooked);
        model.addAttribute("countCheckIn", countCheckIn);
        model.addAttribute("countCompleted", countCompleted);

        return "receptionist/dashboard";
    }
}