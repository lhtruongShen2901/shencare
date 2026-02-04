package com.petcare.shen.controller;

import com.petcare.shen.entity.Customer;
import com.petcare.shen.entity.MedicalRecord;
import com.petcare.shen.entity.Pet;
import com.petcare.shen.entity.Booking;
import com.petcare.shen.repository.BookingRepository;
import com.petcare.shen.repository.CustomerRepository;
import com.petcare.shen.repository.MedicalRecordRepository;
import com.petcare.shen.repository.PetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class MedicalRecordController {

    @Autowired
    private MedicalRecordRepository medicalRecordRepo;

    @Autowired
    private PetRepository petRepo;

    @Autowired
    private CustomerRepository customerRepo;

    @Autowired
    private BookingRepository bookingRepo;

    // =================================================================
    // 1. DOCTOR SIDE: Patient Records
    // =================================================================
    @PreAuthorize("hasAuthority('DOCTOR')")
    @GetMapping("/doctor/records")
    public String doctorRecordsList(Model model,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) String species) {

        PageRequest pageable = PageRequest.of(page, 20, Sort.by("createdAt").descending());

        Page<Pet> petPage;
        // Normalize species (treat empty/ALL as null)
        String filterSpecies = (species != null && !species.isBlank() && !species.equals("ALL")) ? species : null;

        petPage = petRepo.searchPetsWithFilter(keyword.trim(), filterSpecies, pageable);

        // --- NEW: Fetch Latest Visit Date for each Pet (Completed / Paid only) ---
        java.util.Map<Integer, java.time.LocalDateTime> latestVisits = new java.util.HashMap<>();
        for (Pet pet : petPage.getContent()) {
            medicalRecordRepo
                    .findTopByBooking_Pet_PetIdAndBooking_StatusOrderByVisitDateDesc(pet.getPetId(), "COMPLETED")
                    .ifPresent(record -> latestVisits.put(pet.getPetId(), record.getVisitDate()));
        }
        model.addAttribute("latestVisits", latestVisits);
        // ------------------------------------------------------------------------

        model.addAttribute("pets", petPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("species", species);
        return "doctor/records/index";
    }

    @PreAuthorize("hasAuthority('DOCTOR')")
    @GetMapping("/doctor/records/{petId}")
    public String doctorPetRecordDetail(@PathVariable Integer petId, Model model) {
        Pet pet = petRepo.findById(petId).orElseThrow(() -> new RuntimeException("Pet not found"));

        // Fetch Medical History - Only Completed
        List<MedicalRecord> history = medicalRecordRepo
                .findByBooking_Pet_PetIdAndBooking_StatusOrderByVisitDateDesc(petId, "COMPLETED");

        model.addAttribute("pet", pet);
        model.addAttribute("history", history);
        return "doctor/records/detail";
    }

    // =================================================================
    // 2. CUSTOMER SIDE: My Pets
    // =================================================================
    @PreAuthorize("hasAuthority('CUSTOMER')")
    @GetMapping("/customer/pets")
    public String customerMyPets(Model model) {
        // Logic to resolve Customer entity from SecurityContext
        // If login is phone number (which is typical for this app):
        // customerRepo.findByPhoneNumber(username)

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        // Try Phone first (as it's the default login)
        Customer c = customerRepo.findByPhoneNumber(username).orElse(null);
        if (c == null) {
            c = customerRepo.findByEmail(username).orElse(null);
        }

        if (c != null) {
            model.addAttribute("customer", c);
            model.addAttribute("pets", c.getPets());
        }

        return "customer/pets/index";
    }

    @PreAuthorize("hasAuthority('CUSTOMER')")
    @GetMapping("/customer/pets/{petId}")
    public String customerPetDetail(@PathVariable Integer petId, Model model, Authentication auth) {
        // Security Check: Ensure this pet belongs to the logged-in customer
        String identifier = auth != null ? auth.getName() : null;
        if (auth != null && auth.getPrincipal() instanceof OAuth2User oauthUser) {
            String email = oauthUser.getAttribute("email");
            if (email != null) {
                identifier = email;
            }
        }

        Customer c = identifier != null ? customerRepo.findWithPetsByEmailOrPhoneNumber(identifier).orElse(null) : null;
        if (c == null) {
            return "redirect:/login";
        }

        Pet pet = petRepo.findById(petId).orElseThrow(() -> new RuntimeException("Pet not found"));

        if (!pet.getCustomer().getCustomerId().equals(c.getCustomerId())) {
            return "redirect:/customer/pets?error=Unauthorized";
        }

        // Fetch Medical History
        List<MedicalRecord> history = medicalRecordRepo.findByBooking_Pet_PetIdOrderByVisitDateDesc(petId);

        java.time.LocalDate today = java.time.LocalDate.now();
        List<Booking> upcoming = bookingRepo.findUpcomingBookingsForPet(petId, today);
        Booking nextBooking = (upcoming != null && !upcoming.isEmpty()) ? upcoming.get(0) : null;

        model.addAttribute("pet", pet);
        model.addAttribute("customer", c);
        model.addAttribute("history", history);
        model.addAttribute("upcomingBooking", nextBooking);
        return "customer/pets/detail";
    }
}
