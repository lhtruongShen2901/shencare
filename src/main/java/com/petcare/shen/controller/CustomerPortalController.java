package com.petcare.shen.controller;

import com.petcare.shen.entity.*;
import com.petcare.shen.repository.*;
import com.petcare.shen.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.petcare.shen.dto.BookingDTO;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.validation.BindingResult;

@Controller
@RequestMapping("/portal")
@PreAuthorize("hasAuthority('CUSTOMER')")
public class CustomerPortalController {

    @Autowired
    private CustomerRepository customerRepo;
    @Autowired
    private BookingRepository bookingRepo;
    @Autowired
    private PetRepository petRepo;
    @Autowired
    private MedicalRecordRepository medicalRepo;
    @Autowired
    private PetService petService;
    @Autowired
    private BookingService bookingService;
    @Autowired
    private UserRepository userRepo;
    @Autowired
    private MedicalService medicalService;

    // --- HELPER: Get Logged-in Customer ---
    private Customer getLoggedInCustomer(Authentication auth) {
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

        // auth.getName() could be Email (if set) or Phone (if email missing)
        // We use the robust lookup method to find the customer AND fetch pets eagerly
        return customerRepo.findWithPetsByEmailOrPhoneNumber(identifier).orElse(null);
    }

    // =========================================================
    // 1. DASHBOARD / MY BOOKINGS
    // =========================================================

    @GetMapping("/my-bookings")
    public String myBookings(Model model, Authentication auth) {
        Customer customer = getLoggedInCustomer(auth);
        if (customer == null) {
            return "redirect:/profile";
        }

        List<Booking> allBookings = bookingRepo
                .findByCustomer_CustomerIdOrderByBookingDateDesc(customer.getCustomerId());

        List<Booking> upcoming = allBookings.stream()
                .filter(b -> !"COMPLETED".equals(b.getStatus()) && !"CANCELLED".equals(b.getStatus())
                        && !"REJECTED".equals(b.getStatus()))
                .collect(Collectors.toList());

        List<Booking> history = allBookings.stream()
                .filter(b -> "COMPLETED".equals(b.getStatus()) || "CANCELLED".equals(b.getStatus())
                        || "REJECTED".equals(b.getStatus()))
                .collect(Collectors.toList());

        model.addAttribute("customer", customer);
        model.addAttribute("upcomingBookings", upcoming);
        model.addAttribute("historyBookings", history);

        return "customer/portal/my-bookings";
    }

    // =========================================================
    // 1b. CREATE BOOKING
    // =========================================================
    @GetMapping("/booking/create")
    public String showCreateBooking(Model model, Authentication auth,
            @RequestParam(value = "serviceId", required = false) Integer serviceId) {
        Customer customer = getLoggedInCustomer(auth);
        if (customer == null)
            return "redirect:/login";

        BookingDTO dto = new BookingDTO();
        dto.setCustomerId(customer.getCustomerId());
        dto.setCustomerFullName(customer.getFullName());
        dto.setCustomerPhone(customer.getPhoneNumber());
        dto.setContactPhone(customer.getPhoneNumber()); // Pre-fill with profile phone
        dto.setBookingDate(LocalDate.now());
        if (serviceId != null) {
            dto.setServiceId(serviceId);
        }

        // Load Active Pets
        List<Pet> rawPets = customer.getPets();
        List<Pet> activePets = new ArrayList<>();
        if (rawPets != null) {
            rawPets.sort((p1, p2) -> p2.getPetId().compareTo(p1.getPetId()));
            Set<String> uniqueKeys = new java.util.HashSet<>();
            for (Pet p : rawPets) {
                String key = (p.getPetName() + "|" + p.getSpecies()).toLowerCase();
                if (!Boolean.TRUE.equals(p.getIsDeleted()) && !uniqueKeys.contains(key)) {
                    activePets.add(p);
                    uniqueKeys.add(key);
                }
            }
        }

        // Load Doctors & Services
        List<User> doctors = userRepo.findByRoleAndIsActiveTrue(Role.DOCTOR);

        model.addAttribute("bookingDto", dto);
        model.addAttribute("pets", activePets);
        model.addAttribute("doctors", doctors);
        model.addAttribute("services", medicalService.getActiveServices());
        model.addAttribute("categories", medicalService.getAllCategories()); // Grouping
        model.addAttribute("isEdit", false);

        return "customer/portal/booking-create";
    }

    @GetMapping("/booking/edit/{id}")
    public String showEditBooking(@PathVariable Integer id, Model model, Authentication auth,
            RedirectAttributes redirectAttributes) {
        Customer customer = getLoggedInCustomer(auth);
        if (customer == null) {
            return "redirect:/login";
        }

        Booking booking = bookingRepo.findById(id).orElse(null);
        if (booking == null || booking.getCustomer() == null
                || !booking.getCustomer().getCustomerId().equals(customer.getCustomerId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Unauthorized action.");
            return "redirect:/portal/my-bookings";
        }

        if ("COMPLETED".equals(booking.getStatus()) || "CANCELLED".equals(booking.getStatus())
                || "REJECTED".equals(booking.getStatus())) {
            redirectAttributes.addFlashAttribute("errorMessage", "This booking can no longer be edited.");
            return "redirect:/portal/my-bookings";
        }

        BookingDTO dto = new BookingDTO();
        dto.setBookingId(booking.getBookingId());
        dto.setStatus(booking.getStatus());
        dto.setCustomerId(customer.getCustomerId());
        dto.setCustomerFullName(customer.getFullName());
        dto.setCustomerPhone(customer.getPhoneNumber());
        dto.setPetId(booking.getPet() != null ? booking.getPet().getPetId() : null);
        dto.setDoctorId(booking.getDoctor() != null ? booking.getDoctor().getUserId() : null);
        dto.setServiceId(booking.getService() != null ? booking.getService().getServiceId() : null);
        dto.setBookingDate(booking.getBookingDate());
        dto.setStartTime(booking.getStartTime());
        dto.setNote(booking.getNote());
        dto.setIsEmergency(booking.getIsEmergency());
        dto.setIsPickupRequired(booking.getIsPickupRequired());
        dto.setPickupAddress(booking.getPickupAddress());
        dto.setIsDropoffRequired(booking.getIsDropoffRequired());
        dto.setDropoffAddress(booking.getDropoffAddress());

        List<Pet> rawPets = customer.getPets();
        List<Pet> activePets = new ArrayList<>();
        if (rawPets != null) {
            rawPets.sort((p1, p2) -> p2.getPetId().compareTo(p1.getPetId()));
            Set<String> uniqueKeys = new java.util.HashSet<>();
            for (Pet p : rawPets) {
                String key = (p.getPetName() + "|" + p.getSpecies()).toLowerCase();
                if (!Boolean.TRUE.equals(p.getIsDeleted()) && !uniqueKeys.contains(key)) {
                    activePets.add(p);
                    uniqueKeys.add(key);
                }
            }
        }

        List<User> doctors = userRepo.findByRoleAndIsActiveTrue(Role.DOCTOR);

        model.addAttribute("bookingDto", dto);
        model.addAttribute("pets", activePets);
        model.addAttribute("doctors", doctors);
        model.addAttribute("services", medicalService.getActiveServices());
        model.addAttribute("categories", medicalService.getAllCategories());
        model.addAttribute("isEdit", true);

        return "customer/portal/booking-create";
    }

    @PostMapping("/booking/create")
    public String createBooking(@ModelAttribute BookingDTO dto, BindingResult bindingResult,
            Authentication auth, RedirectAttributes redirectAttributes) {
        Customer customer = getLoggedInCustomer(auth);
        if (customer == null)
            return "redirect:/login";

        dto.setCustomerId(customer.getCustomerId()); // Security enforcement

        try {
            // Self-service: pass null as receptionistId
            bookingService.createBooking(dto, null);
            redirectAttributes.addFlashAttribute("successMessage", "Appointment booked successfully!");
            return "redirect:/portal/my-bookings";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/portal/booking/create";
        }
    }

    @PostMapping("/booking/update")
    public String updateBooking(@ModelAttribute BookingDTO dto, Authentication auth,
            RedirectAttributes redirectAttributes) {
        Customer customer = getLoggedInCustomer(auth);
        if (customer == null) {
            return "redirect:/login";
        }

        Booking booking = bookingRepo.findById(dto.getBookingId()).orElse(null);
        if (booking == null || booking.getCustomer() == null
                || !booking.getCustomer().getCustomerId().equals(customer.getCustomerId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Unauthorized action.");
            return "redirect:/portal/my-bookings";
        }

        dto.setCustomerId(customer.getCustomerId());

        try {
            bookingService.updateBookingInfo(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Booking updated successfully!");
            return "redirect:/portal/my-bookings";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/portal/booking/edit/" + dto.getBookingId();
        }
    }

    @PostMapping("/booking/cancel/{id}")
    public String cancelBooking(@PathVariable Integer id, Authentication auth, RedirectAttributes redirectAttributes) {
        Customer customer = getLoggedInCustomer(auth);
        Booking b = bookingRepo.findById(id).orElse(null);

        if (b == null || !b.getCustomer().getCustomerId().equals(customer.getCustomerId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Unauthorized action.");
            return "redirect:/portal/my-bookings";
        }

        try {
            bookingService.cancelBooking(id);
            redirectAttributes.addFlashAttribute("successMessage", "Booking cancelled.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/portal/my-bookings";
    }

    // =========================================================
    // 2. MY PETS
    // =========================================================
    @GetMapping("/my-pets")
    public String myPets(Model model, Authentication auth) {
        Customer customer = getLoggedInCustomer(auth);
        if (customer == null)
            return "redirect:/profile";

        // Use Repository to fetch fresh list (bypassing potentially stale session
        // cache)
        List<Pet> rawPets = petRepo.findByCustomer_CustomerIdAndIsDeletedFalse(customer.getCustomerId());

        List<Pet> activePets = new ArrayList<>();

        if (rawPets != null) {
            // Deduplicate logic (same as CustomerController)
            rawPets.sort((p1, p2) -> p2.getPetId().compareTo(p1.getPetId()));
            Set<String> uniqueKeys = new java.util.HashSet<>();
            for (Pet p : rawPets) {
                String key = (p.getPetName() + "|" + p.getSpecies()).toLowerCase();
                if (!Boolean.TRUE.equals(p.getIsDeleted()) && !uniqueKeys.contains(key)) {
                    activePets.add(p);
                    uniqueKeys.add(key);
                }
            }
        }

        java.time.LocalDate today = java.time.LocalDate.now();
        List<Booking> upcoming = bookingRepo.findUpcomingBookingsForCustomer(customer.getCustomerId(), today);
        Booking nextBooking = (upcoming != null && !upcoming.isEmpty()) ? upcoming.get(0) : null;

        model.addAttribute("pets", activePets);
        model.addAttribute("upcomingBooking", nextBooking);
        model.addAttribute("petDto", new com.petcare.shen.dto.PetDTO());
        return "customer/portal/my-pets";
    }

    @GetMapping("/pets/{petId}")
    public String viewPetProfile(@PathVariable Integer petId, Model model, Authentication auth) {
        Customer customer = getLoggedInCustomer(auth);
        if (customer == null) {
            return "redirect:/login";
        }

        Pet pet = petRepo.findById(petId).orElse(null);
        if (pet == null || !pet.getCustomer().getCustomerId().equals(customer.getCustomerId())) {
            return "redirect:/portal/my-pets";
        }

        List<MedicalRecord> history = medicalRepo
                .findByBooking_Pet_PetIdAndBooking_StatusOrderByVisitDateDesc(petId, "COMPLETED");

        java.time.LocalDate today = java.time.LocalDate.now();
        List<Booking> upcoming = bookingRepo.findUpcomingBookingsForPet(petId, today);
        Booking nextBooking = (upcoming != null && !upcoming.isEmpty()) ? upcoming.get(0) : null;

        model.addAttribute("pet", pet);
        model.addAttribute("customer", customer);
        model.addAttribute("history", history);
        model.addAttribute("upcomingBooking", nextBooking);

        return "customer/pets/detail";
    }

    // =========================================================
    // 3. MEDICAL RECORD DETAIL (READ ONLY)
    // =========================================================
    @GetMapping("/record/{bookingId}")
    public String viewRecord(@PathVariable Integer bookingId, Model model, Authentication auth) {
        Customer customer = getLoggedInCustomer(auth);
        if (customer == null)
            return "redirect:/login";

        MedicalRecord record = medicalRepo.findByBooking_BookingId(bookingId)
                .orElseThrow(() -> new RuntimeException("Record not found"));

        // SECURITY CHECK: Ensure this record belongs to the logged-in customer
        if (!record.getBooking().getCustomer().getCustomerId().equals(customer.getCustomerId())) {
            return "redirect:/access-denied";
        }

        // Prepare Data for View (Flattening Details similar to Doctor View)
        List<Map<String, String>> details = new ArrayList<>();
        if (record.getDetails() != null) {
            record.getDetails().forEach(d -> {
                Map<String, String> m = new HashMap<>();
                m.put("fieldName", d.getFieldName());
                m.put("fieldValue", d.getFieldValue());
                m.put("unit", d.getUnit());
                details.add(m);
            });
        }

        List<Map<String, Object>> prescriptions = new ArrayList<>();
        if (record.getPrescriptionItems() != null) {
            record.getPrescriptionItems().forEach(p -> {
                Map<String, Object> m = new HashMap<>();
                m.put("medicineName", p.getMedicineName());
                m.put("quantity", p.getQuantity());
                m.put("unit", p.getUnit());
                m.put("dosage", p.getDosage());
                prescriptions.add(m);
            });
        }

        model.addAttribute("record", record);
        model.addAttribute("booking", record.getBooking());
        model.addAttribute("details", details);
        model.addAttribute("prescriptions", prescriptions);

        return "customer/portal/medical-record-view";
    }
    // =========================================================
    // 4. PET MANAGEMENT (ADD / UPDATE / DELETE)
    // =========================================================

    @PostMapping("/pet/add")
    public String addPet(@ModelAttribute com.petcare.shen.dto.PetDTO petDto, Authentication auth,
            RedirectAttributes redirectAttributes) {
        Customer customer = getLoggedInCustomer(auth);
        if (customer == null)
            return "redirect:/login";

        try {
            // Force Customer ID to be the logged-in user (Security)
            petDto.setCustomerId(customer.getCustomerId());

            // Delegate to PetService (handles upload & saving)
            // Note: We might need to handle exception if service expects something else
            petService.addPet(petDto);

            redirectAttributes.addFlashAttribute("successMessage", "Pet added successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/portal/my-pets";
    }

    @PostMapping("/pet/update")
    public String updatePet(@ModelAttribute com.petcare.shen.dto.PetDTO petDto,
            @RequestParam("petId") Integer petId,
            @RequestParam(value = "redirectUrl", required = false) String redirectUrl,
            Authentication auth, RedirectAttributes redirectAttributes) {
        Customer customer = getLoggedInCustomer(auth);

        // Security Check: Verify Pet belongs to Customer
        Pet existingPet = petRepo.findById(petId).orElse(null);
        if (existingPet == null || !existingPet.getCustomer().getCustomerId().equals(customer.getCustomerId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "You do not have permission to edit this pet.");
            return "redirect:/portal/my-pets";
        }

        try {
            petService.updatePet(petId, petDto);
            redirectAttributes.addFlashAttribute("successMessage", "Update successful!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }

        return "redirect:" + (redirectUrl != null && !redirectUrl.isBlank() ? redirectUrl : "/portal/my-pets");
    }

    @PostMapping("/pet/delete/{petId}")
    public String deletePet(@PathVariable Integer petId, Authentication auth, RedirectAttributes redirectAttributes) {
        Customer customer = getLoggedInCustomer(auth);

        Pet existingPet = petRepo.findById(petId).orElse(null);
        if (existingPet == null || !existingPet.getCustomer().getCustomerId().equals(customer.getCustomerId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "You do not have permission to delete this pet.");
            return "redirect:/portal/my-pets";
        }

        try {
            petService.deletePet(petId); // Soft delete
            redirectAttributes.addFlashAttribute("successMessage", "Pet deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/portal/my-pets";
    }
}
