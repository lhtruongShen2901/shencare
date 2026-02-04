package com.petcare.shen.controller;

import com.petcare.shen.entity.*;
import com.petcare.shen.service.facade.ExaminationFacade;
import com.petcare.shen.repository.*;
import com.petcare.shen.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/doctor")
public class DoctorController {

    @Autowired
    private DoctorService doctorService;
    @Autowired
    private MedicalService medicalService;
    @Autowired
    private BillingService billingService;
    
    
    @Autowired
    private InventoryService inventoryService;
    @Autowired
    private ExaminationFacade examinationFacade;

    @Autowired
    private UserRepository userRepo;
    @Autowired
    private MedicalRecordRepository medicalRepo;
    @Autowired
    private MedicalRecordDetailRepository detailRepo;
    @Autowired
    private PrescriptionItemRepository prescriptionRepo;
    @Autowired
    private MedicineRepository medicineRepo;
    @Autowired
    private ServiceRepository serviceRepo;
    @Autowired
    private ServiceUsageRepository serviceUsageRepo;
    @Autowired
    private MedicalRecordAttachmentRepository attachmentRepo;
    @Autowired
    private BookingRepository bookingRepo;

    /* ================= COMMON ================= */
    private User getLoggedInDoctor(Authentication auth) {
        return auth == null ? null
                : userRepo.findByEmail(auth.getName()).orElse(null);
    }

    /* ================= DASHBOARD ================= */
    @GetMapping("/dashboard")
    public String showDashboard(Model model, Authentication auth,
            @RequestParam(required = false) LocalDate date) {

        User doctor = getLoggedInDoctor(auth);
        if (doctor == null) {
            return "redirect:/login";
        }

        if (date == null) {
            date = LocalDate.now();
        }

        model.addAttribute("waitingList",
                doctorService.getPatientsByDate(doctor.getUserId(), date));
        model.addAttribute("doctorName", doctor.getFullName());
        model.addAttribute("currentDate", date);
        model.addAttribute("nextDate", date.plusDays(1));
        model.addAttribute("prevDate", date.minusDays(1));
        model.addAttribute("isToday", date.equals(LocalDate.now()));

        return "doctor/dashboard";
    }

    /* ================= EXAMINE - SMART (NEW/EDIT MERGED) ================= */
    @GetMapping("/examine/{bookingId}")
    public String newExamination(@PathVariable Integer bookingId,
            Model model, Authentication auth) {

        User doctor = getLoggedInDoctor(auth);
        if (doctor == null) {
            return "redirect:/login";
        }

        // Direct Repo Access for stability
        Booking booking = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found with ID: " + bookingId));

        // Check for existing record
        MedicalRecord record = medicalRepo.findByBooking_BookingId(bookingId)
                .orElse(new MedicalRecord());

        if (record.getRecordId() == null) {
            record.setBooking(booking);
            record.setDoctor(doctor);
        }

        // Force Init Lazy/Proxy objects to prevent View Errors
        if (booking.getPet() != null) {
            booking.getPet().getPetName(); // Trigger load
        }
        if (booking.getCustomer() != null) {
            booking.getCustomer().getFullName(); // Trigger load
        }
        if (booking.getService() != null) {
            booking.getService().getServiceName(); // Trigger load
        }

        /* DETAILS FLATTENING */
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

        /* PRESCRIPTIONS FLATTENING */
        List<Map<String, Object>> prescriptions = new ArrayList<>();
        if (record.getPrescriptionItems() != null) {
            record.getPrescriptionItems().forEach(p -> {
                Map<String, Object> m = new HashMap<>();
                m.put("medicineId", p.getMedicine() != null ? p.getMedicine().getMedicineId() : null);
                m.put("medicineName", p.getMedicineName());
                m.put("quantity", p.getQuantity());
                m.put("unit", p.getUnit());
                m.put("dosage", p.getDosage());
                m.put("purchasedAtClinic", p.isPurchasedAtClinic());
                prescriptions.add(m);
            });
        }

        model.addAttribute("booking", booking);
        model.addAttribute("medicalRecord", record);
        model.addAttribute("details", details);
        model.addAttribute("prescriptions", prescriptions);
        model.addAttribute("attachments",
                record.getAttachments() != null ? record.getAttachments() : new ArrayList<>());

        model.addAttribute("medicineList", medicineRepo.findAllByIsActiveTrue());

        // Group Services by Category
        List<ServiceEntity> allSvc = serviceRepo.findAllByIsActiveTrue();
        Map<String, List<ServiceEntity>> servicesByCategory = allSvc.stream()
                .collect(Collectors.groupingBy(
                        s -> (s.getCategory() != null ? s.getCategory().getCategoryName() : "Khác"),
                        () -> new TreeMap<>(String.CASE_INSENSITIVE_ORDER),
                        Collectors.toList()));
        model.addAttribute("servicesByCategory", servicesByCategory);

        model.addAttribute("doctorName", doctor.getFullName());

        return "doctor/examination";
    }

    /* ================= EXAMINE - EDIT ================= */
    @GetMapping("/examine/edit/{recordId}")
    public String editExamination(@PathVariable Integer recordId,
            Model model, Authentication auth) {

        User doctor = getLoggedInDoctor(auth);
        if (doctor == null) {
            return "redirect:/login";
        }

        MedicalRecord record = medicalRepo.findById(recordId)
                .orElseThrow(() -> new RuntimeException("Medical record not found"));

        Booking booking = record.getBooking();

        model.addAttribute("booking", booking);
        model.addAttribute("medicalRecord", record);
        model.addAttribute("doctorName", doctor.getFullName());

        /* DETAILS PHẲNG */
        List<Map<String, String>> details = new ArrayList<>();
        record.getDetails().forEach(d -> {
            Map<String, String> m = new HashMap<>();
            m.put("fieldName", d.getFieldName());
            m.put("fieldValue", d.getFieldValue());
            m.put("unit", d.getUnit());
            details.add(m);
        });

        /* PRESCRIPTIONS PHẲNG */
        List<Map<String, Object>> prescriptions = new ArrayList<>();
        record.getPrescriptionItems().forEach(p -> {
            Map<String, Object> m = new HashMap<>();
            m.put("medicineId",
                    p.getMedicine() != null ? p.getMedicine().getMedicineId() : null);
            m.put("medicineName", p.getMedicineName());
            m.put("quantity", p.getQuantity());
            m.put("unit", p.getUnit());
            m.put("dosage", p.getDosage());
            m.put("purchasedAtClinic", p.isPurchasedAtClinic());
            prescriptions.add(m);
        });

        model.addAttribute("details", details);
        model.addAttribute("prescriptions", prescriptions);
        model.addAttribute("attachments", record.getAttachments());

        model.addAttribute("medicineList", medicineRepo.findAllByIsActiveTrue());
        model.addAttribute("allServices", serviceRepo.findAllByIsActiveTrue());

        return "doctor/examination";
    }

    /* ================= COMPLETE EXAM ================= */
    /* ================= COMPLETE EXAM ================= */
    /* ================= COMPLETE EXAM ================= */
    @PostMapping("/complete-exam")
    public String completeExamination(
            @RequestParam Integer bookingId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate recheckDate,
            @RequestParam(required = false) String doctorAdvice,
            @RequestParam(required = false) String symptoms,
            @RequestParam(required = false) String diagnosis,
            @RequestParam(required = false) Double weight,
            @RequestParam(required = false) Double temperature,
            @RequestParam(required = false) Integer heartRate,
            @RequestParam(required = false) String mucousMembrane,
            @RequestParam(required = false) String crt,
            @RequestParam(required = false) List<Integer> selectedServiceIds,
            @RequestParam(required = false) List<String> fieldNames,
            @RequestParam(required = false) List<String> fieldValues,
            @RequestParam(required = false) List<String> fieldUnits,
            @RequestParam(required = false) List<Integer> medicineIds,
            @RequestParam(required = false) List<String> medNames,
            @RequestParam(required = false) List<String> medUnits,
            @RequestParam(required = false) List<Integer> medQties,
            @RequestParam(required = false) List<String> medDoses,
            @RequestParam(required = false) List<Boolean> isPurchased,
            @RequestParam(required = false) String deletedFileIds,
            @RequestParam(required = false) MultipartFile[] files,
            @RequestParam(required = false) List<String> fileDescriptions,
            Authentication auth,
            RedirectAttributes redirectAttributes) {

        try {
            User doctor = getLoggedInDoctor(auth);

            examinationFacade.completeExamination(
                    doctor, bookingId, recheckDate, doctorAdvice, symptoms, diagnosis,
                    weight, temperature, heartRate, mucousMembrane, crt,
                    fieldNames, fieldValues, fieldUnits,
                    medicineIds, medNames, medUnits, medQties, medDoses, isPurchased,
                    deletedFileIds, files, fileDescriptions);

            redirectAttributes.addFlashAttribute("successMessage", "Examination completed successfully!");
            return "redirect:/doctor/record/detail/" + bookingId;

        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMessage", "Error completing exam: " + e.getMessage());
            return "redirect:/doctor/examine/" + bookingId;
        }
    }

    /* ================= RECORD DETAIL ================= */
    @GetMapping("/record/detail/{bookingId}")
    public String showRecordDetail(@PathVariable Integer bookingId,
            Model model, Authentication auth) {

        User doctor = getLoggedInDoctor(auth);

        MedicalRecord record = medicalRepo.findByBooking_BookingId(bookingId)
                .orElseThrow(() -> new RuntimeException("Medical record not found"));

        model.addAttribute("record", record);
        model.addAttribute("booking", record.getBooking());
        model.addAttribute("doctor", doctor);

        return "doctor/record-detail";
    }

    /* ================= API ================= */
    @GetMapping("/api/calculate-price")
    @ResponseBody
    public ResponseEntity<BigDecimal> calculatePrice(
            @RequestParam Integer serviceId,
            @RequestParam String petType,
            @RequestParam String gender,
            @RequestParam Double weight,
            @RequestParam Integer ageMonths) {

        return ResponseEntity.ok(
                medicalService.calculateMatchedPrice(
                        serviceId, petType, gender, weight, ageMonths));
    }
}
