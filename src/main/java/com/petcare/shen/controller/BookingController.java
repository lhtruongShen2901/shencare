package com.petcare.shen.controller;

import com.petcare.shen.dto.BookingDTO;
import com.petcare.shen.entity.*;
import com.petcare.shen.repository.*;
import com.petcare.shen.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/receptionist/bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;
    @Autowired
    private MedicalService medicalService;
    @Autowired
    private CustomerService customerService;

    @Autowired
    private CustomerRepository customerRepo;
    @Autowired
    private PetRepository petRepo;
    @Autowired
    private UserRepository userRepo;
    @Autowired
    private BookingRepository bookingRepo;

    // ========================================================================
    // 1. HIỂN THỊ FORM ĐẶT LỊCH (GET) - [QUAN TRỌNG: KHÔNG ĐƯỢC XÓA]
    // ========================================================================
    @GetMapping("/create")
    public String showCreateBooking(@RequestParam(required = false) Integer customerId,
            @ModelAttribute("bookingDto") BookingDTO flashDto,
            Model model) {

        // Ưu tiên dữ liệu từ Flash Attribute (khi redirect lỗi) hoặc khởi tạo mới
        BookingDTO dto = (flashDto.getCustomerId() != null || flashDto.getCustomerPhone() != null) ? flashDto
                : new BookingDTO();

        // Nếu URL có customerId, ưu tiên set vào DTO
        if (dto.getCustomerId() == null && customerId != null) {
            dto.setCustomerId(customerId);
        }

        // Mặc định ngày giờ hiện tại
        if (dto.getBookingDate() == null) {
            dto.setBookingDate(LocalDate.now());
        }
        if (dto.getStartTime() == null) {
            dto.setStartTime(LocalTime.now().withSecond(0).withNano(0));
        }

        // Logic load thông tin khách hàng và thú cưng
        if (dto.getCustomerId() != null) {
            Customer customer = customerService.getCustomerById(dto.getCustomerId());
            if (customer != null) {
                // Điền thông tin khách vào form
                dto.setCustomerFullName(customer.getFullName());
                dto.setCustomerPhone(customer.getPhoneNumber());
                dto.setCustomerEmail(customer.getEmail());

                if (dto.getCustomerAddress() == null || dto.getCustomerAddress().isEmpty()) {
                    dto.setCustomerAddress(customer.getAddress());
                }

                // Logic hiển thị Pet (Lọc trùng lặp)
                List<Pet> rawPets = customer.getPets();
                List<Pet> activePets = new java.util.ArrayList<>();

                if (rawPets != null) {
                    // Sắp xếp ID giảm dần để lấy Pet mới nhất
                    rawPets.sort((p1, p2) -> p2.getPetId().compareTo(p1.getPetId()));
                    java.util.Set<String> uniqueKeys = new java.util.HashSet<>();

                    for (Pet p : rawPets) {
                        String key = (p.getPetName() + "|" + p.getSpecies()).toLowerCase();
                        if (!Boolean.TRUE.equals(p.getIsDeleted()) && !uniqueKeys.contains(key)) {
                            activePets.add(p);
                            uniqueKeys.add(key);
                        }
                    }
                }
                model.addAttribute("pets", activePets);
            }
        }

        // Load danh sách bổ trợ cho Dropdown
        List<User> doctors = userRepo.findAll().stream()
                .filter(u -> u.getRole() == Role.DOCTOR && Boolean.TRUE.equals(u.getIsActive()))
                .collect(Collectors.toList());

        model.addAttribute("services", medicalService.getActiveServices());
        model.addAttribute("categories", medicalService.getAllCategories());
        model.addAttribute("doctors", doctors);
        model.addAttribute("bookingDto", dto);

        return "receptionist/bookings/create";
    }

    // ========================================================================
    // 2. XỬ LÝ TẠO BOOKING (POST)
    // ========================================================================
    @PostMapping("/create")
    public String createBooking(@ModelAttribute BookingDTO dto,
            BindingResult bindingResult,
            Authentication auth,
            RedirectAttributes redirectAttributes) {

        // --- 1. VALIDATE CƠ BẢN ---
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Dữ liệu không hợp lệ! Vui lòng kiểm tra lại.");
            redirectAttributes.addFlashAttribute("bookingDto", dto);
            return "redirect:/receptionist/bookings/create";
        }

        // --- 2. VALIDATE LOGIC ĐỊA CHỈ (PICKUP & DROPOFF) ---
        String[] validLocations = { "cần thơ", "can tho", "ninh kiều", "ninh kieu", "bình thủy", "binh thuy",
                "cái răng", "cai rang" };

        // A. Kiểm tra Chiều Đón
        if (Boolean.TRUE.equals(dto.getIsPickupRequired())) {
            String address = dto.getPickupAddress();
            if (address == null || address.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Bạn chọn 'Đón thú cưng' nhưng chưa nhập địa chỉ!");
                return redirectError(redirectAttributes, dto);
            }

            boolean isValid = false;
            String addrLower = address.toLowerCase();
            for (String loc : validLocations) {
                if (addrLower.contains(loc)) {
                    isValid = true;
                    break;
                }
            }

            if (!isValid) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Địa chỉ Đón không hợp lệ! Chỉ phục vụ nội thành Cần Thơ (Ninh Kiều, Bình Thủy, Cái Răng).");
                return redirectError(redirectAttributes, dto);
            }
        }

        // B. Kiểm tra Chiều Trả Về
        if (Boolean.TRUE.equals(dto.getIsDropoffRequired())) {
            String address = dto.getDropoffAddress();
            if (address == null || address.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Bạn chọn 'Trả thú cưng' nhưng chưa nhập địa chỉ!");
                return redirectError(redirectAttributes, dto);
            }

            boolean isValid = false;
            String addrLower = address.toLowerCase();
            for (String loc : validLocations) {
                if (addrLower.contains(loc)) {
                    isValid = true;
                    break;
                }
            }

            if (!isValid) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Địa chỉ Trả về không hợp lệ! Chỉ phục vụ nội thành Cần Thơ.");
                return redirectError(redirectAttributes, dto);
            }
        }

        try {
            // --- 3. LOGIC XỬ LÝ NGƯỜI DÙNG ---
            Integer receptionistId = 1;
            if (auth != null) {
                String email = auth.getName();
                User currentUser = userRepo.findByEmail(email).orElse(null);
                if (currentUser != null) {
                    receptionistId = currentUser.getUserId();
                }
            }

            Customer finalCustomer;

            // --- 4. XỬ LÝ KHÁCH HÀNG ---
            if (dto.getCustomerId() == null) {
                Customer existingCust = customerRepo.findByPhoneNumber(dto.getCustomerPhone()).orElse(null);
                if (existingCust != null) {
                    finalCustomer = existingCust;
                } else {
                    finalCustomer = new Customer();
                    finalCustomer.setFullName(dto.getCustomerFullName());
                    finalCustomer.setPhoneNumber(dto.getCustomerPhone());
                    finalCustomer.setAddress(dto.getCustomerAddress());
                    finalCustomer.setEmail(dto.getCustomerEmail());
                    finalCustomer.setIsDeleted(false);
                    finalCustomer.setRole("CUSTOMER");
                    finalCustomer.setCreatedAt(LocalDateTime.now());
                    customerRepo.save(finalCustomer);
                }
                dto.setCustomerId(finalCustomer.getCustomerId());
            } else {
                finalCustomer = customerRepo.findById(dto.getCustomerId()).orElseThrow();
                if (dto.getCustomerAddress() != null && !dto.getCustomerAddress().trim().isEmpty()) {
                    finalCustomer.setAddress(dto.getCustomerAddress());
                    customerRepo.save(finalCustomer);
                }
            }

            // --- 5. XỬ LÝ THÚ CƯNG (CHECK TRÙNG) ---
            if (dto.getPetId() == null) {
                Pet existingPet = null;
                if (finalCustomer.getPets() != null) {
                    existingPet = finalCustomer.getPets().stream()
                            .filter(p -> p.getPetName().equalsIgnoreCase(dto.getNewPetName())
                                    && p.getSpecies().equalsIgnoreCase(dto.getNewPetSpecies())
                                    && !Boolean.TRUE.equals(p.getIsDeleted()))
                            .findFirst()
                            .orElse(null);
                }

                if (existingPet != null) {
                    dto.setPetId(existingPet.getPetId());
                } else {
                    Pet newPet = new Pet();
                    newPet.setPetName(dto.getNewPetName());
                    newPet.setSpecies(dto.getNewPetSpecies());
                    newPet.setCustomer(finalCustomer);
                    newPet.setPetCode("P" + System.currentTimeMillis());
                    newPet.setIsDeleted(false);
                    newPet.setCreatedAt(LocalDateTime.now());
                    petRepo.save(newPet);
                    dto.setPetId(newPet.getPetId());
                }
            }

            // --- 6. GỌI SERVICE ---
            bookingService.createBooking(dto, receptionistId);

            redirectAttributes.addFlashAttribute("successMessage", "Đặt lịch hẹn thành công!");
            return "redirect:/receptionist/bookings/list";

        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi hệ thống: " + e.getMessage());
            return redirectError(redirectAttributes, dto);
        }
    }

    private String redirectError(RedirectAttributes redirectAttributes, BookingDTO dto) {
        redirectAttributes.addFlashAttribute("bookingDto", dto);
        String redirectUrl = "redirect:/receptionist/bookings/create";
        if (dto.getCustomerId() != null) {
            redirectUrl += "?customerId=" + dto.getCustomerId();
        }
        return redirectUrl;
    }

    // ========================================================================
    // 3. API PHỤ TRỢ
    // ========================================================================
    @GetMapping("/check-availability")
    @ResponseBody
    public String checkAvailability(@RequestParam Integer doctorId, @RequestParam String date,
            @RequestParam String time, @RequestParam Integer serviceId) {
        try {
            boolean isBusy = bookingService.checkAvailability(doctorId, LocalDate.parse(date), LocalTime.parse(time),
                    serviceId);
            return isBusy ? "BUSY" : "OK";
        } catch (Exception e) {
            return "ERROR";
        }
    }

    @GetMapping("/api/find-customer")
    @ResponseBody
    public org.springframework.http.ResponseEntity<?> findCustomerApi(@RequestParam String phone) {
        // ... (Logic tìm khách và lọc Pet trùng lặp) ...
        Customer cust = customerRepo.findCustomerWithPets(phone.trim()).orElse(null);

        if (cust != null) {
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("customerId", cust.getCustomerId());
            response.put("fullName", cust.getFullName());
            response.put("email", cust.getEmail());
            response.put("address", cust.getAddress());

            java.util.List<java.util.Map<String, Object>> safePetList = new java.util.ArrayList<>();

            if (cust.getPets() != null) {
                cust.getPets().sort((p1, p2) -> p2.getPetId().compareTo(p1.getPetId()));
                java.util.Set<String> uniqueKeys = new java.util.HashSet<>();

                for (Pet p : cust.getPets()) {
                    boolean isActive = !Boolean.TRUE.equals(p.getIsDeleted());
                    String key = (p.getPetName() + "|" + p.getSpecies()).toLowerCase();

                    if (isActive && !uniqueKeys.contains(key)) {
                        java.util.Map<String, Object> petMap = new java.util.HashMap<>();
                        petMap.put("petId", p.getPetId());
                        petMap.put("petName", p.getPetName());
                        petMap.put("species", p.getSpecies());
                        petMap.put("avatarUrl", p.getAvatarUrl());

                        // [NEW] Additional Info for Popup
                        petMap.put("breed", p.getBreed());
                        petMap.put("sex", p.getSex());
                        petMap.put("weight", p.getCurrentWeight());
                        petMap.put("color", p.getColor());
                        petMap.put("isSterilized", p.getIsSterilized());
                        petMap.put("age", p.getAgeInMonths()); // Ensure Pet entity has getAgeInMonths()

                        safePetList.add(petMap);
                        uniqueKeys.add(key);
                    }
                }
            }
            response.put("pets", safePetList);
            return org.springframework.http.ResponseEntity.ok(response);
        } else {
            return org.springframework.http.ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/api/doctor-schedule")
    @ResponseBody
    public java.util.Map<String, Object> getDoctorSchedule(@RequestParam Integer doctorId, @RequestParam String date,
            @RequestParam(defaultValue = "30") Integer duration) {
        LocalDate localDate = LocalDate.parse(date);
        List<Booking> busyBookings = bookingService.getBookingsByDoctorAndDate(doctorId, localDate);
        List<java.util.Map<String, String>> busySlots = new java.util.ArrayList<>();
        for (Booking b : busyBookings) {
            // [NEW] Fixed: Exclude COMPLETED, REJECTED and check for Real-time
            boolean isFinished = "COMPLETED".equals(b.getStatus())
                    || "CANCELLED".equals(b.getStatus())
                    || "NO_SHOW".equals(b.getStatus())
                    || "REJECTED".equals(b.getStatus());

            // If today, hide past bookings (EndTime < Now)
            boolean isPastToday = localDate.equals(LocalDate.now()) && b.getEndTime().isBefore(LocalTime.now());

            if (!isFinished && !isPastToday) {
                java.util.Map<String, String> slot = new java.util.HashMap<>();
                slot.put("start", b.getStartTime().toString());
                slot.put("end", b.getEndTime().toString());
                slot.put("customer", b.getCustomer().getFullName());
                slot.put("status", b.getStatus());
                busySlots.add(slot);
            }
        }
        List<String> freeSlots = bookingService.getAvailableTimeSlots(doctorId, localDate, duration);
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("busySlots", busySlots);
        response.put("freeSlots", freeSlots);
        return response;
    }

    // ========================================================================
    // 5. CÁC TRANG KHÁC (List, Edit, Cancel...)
    // ========================================================================
    @GetMapping("/list")
    public String listBookings(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String view,
            Model model) {

        // Mặc định là ngày hôm nay nếu không chọn ngày
        LocalDate searchDate = (date != null && !date.isEmpty()) ? LocalDate.parse(date) : LocalDate.now();
        String searchKw = (keyword != null) ? keyword : "";

        // 1. Lấy danh sách booking theo ngày đã chọn (Strict Date Filter)
        List<Booking> bookings = bookingRepo.searchDailyBookings(searchDate, searchKw);

        // 2. Lấy thống kê cho các thẻ Stats Card
        java.util.Map<String, Object> stats = bookingService.getDailyStats(searchDate);
        model.addAllAttributes(stats);

        // 3. Lấy dữ liệu riêng cho các Tab khác (Cũng lọc theo ngày)
        List<Booking> emergencyBookings = bookingRepo.findByBookingDateAndIsEmergencyTrue(searchDate);

        // [FIX] Chỉ load task vận chuyển của ngày đó (Tránh hiện task cũ làm rối)
        List<Booking> pickupTasks = bookingRepo.findPickupTasksByDate(searchDate);

        model.addAttribute("bookings", bookings);
        model.addAttribute("emergencyBookings", emergencyBookings);
        model.addAttribute("pickupTasks", pickupTasks);
        model.addAttribute("searchDate", searchDate);
        model.addAttribute("keyword", searchKw);
        model.addAttribute("drivers", bookingService.getAvailableDrivers());
        model.addAttribute("view", view); // Pass view mode to template

        return "receptionist/bookings/list";
    }

    @GetMapping("/cancel/{id}")
    public String cancelBooking(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            bookingService.cancelBooking(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã hủy lịch hẹn thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/receptionist/bookings/list";
    }

    @PostMapping("/logistics/assign")
    public String assignDriver(@RequestParam Integer bookingId, @RequestParam Integer staffId,
            RedirectAttributes redirectAttributes) {
        try {
            bookingService.assignDriver(bookingId, staffId);
            redirectAttributes.addFlashAttribute("successMessage", "Đã phân công nhân viên thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi phân công: " + e.getMessage());
        }
        return "redirect:/receptionist/bookings/list";
    }

    @PostMapping("/logistics/update-status")
    public String updateDriverStatus(@RequestParam Integer bookingId, @RequestParam String status) {
        bookingService.updatePickupStatus(bookingId, status);
        return "redirect:/receptionist/bookings/list";
    }

    @PostMapping("/update-workflow-status")
    public String updateWorkflowStatus(@RequestParam Integer bookingId, @RequestParam String status,
            RedirectAttributes redirectAttributes) {
        try {
            Booking b = bookingRepo.findById(bookingId).orElseThrow();
            b.setStatus(status);
            bookingRepo.save(b);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật trạng thái thành công.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: " + e.getMessage());
        }
        return "redirect:/receptionist/bookings/list";
    }

    @GetMapping("/edit/{id}")
    public String showEditBooking(@PathVariable Integer id, Model model, Authentication auth) {
        Booking booking = bookingService.getBookingById(id);
        BookingDTO dto = new BookingDTO();
        dto.setBookingId(booking.getBookingId());
        dto.setCustomerId(booking.getCustomer().getCustomerId());
        dto.setCustomerFullName(booking.getCustomer().getFullName());
        dto.setCustomerPhone(booking.getCustomer().getPhoneNumber());
        dto.setPetId(booking.getPet().getPetId());
        if (booking.getDoctor() != null) {
            dto.setDoctorId(booking.getDoctor().getUserId());
        }
        dto.setServiceId(booking.getService().getServiceId());
        dto.setBookingDate(booking.getBookingDate());
        dto.setStartTime(booking.getStartTime());
        dto.setNote(booking.getNote());
        dto.setIsEmergency(booking.getIsEmergency());

        dto.setIsPickupRequired(booking.getIsPickupRequired());
        dto.setPickupAddress(booking.getPickupAddress());
        dto.setIsDropoffRequired(booking.getIsDropoffRequired());
        dto.setDropoffAddress(booking.getDropoffAddress());
        dto.setStatus(booking.getStatus());

        // 1. Load danh sách Bác sĩ
        List<User> doctors = userRepo.findAll().stream()
                .filter(u -> u.getRole() == Role.DOCTOR && Boolean.TRUE.equals(u.getIsActive()))
                .collect(Collectors.toList());

        // 2. Load danh sách Pet của khách (để đổi nếu chọn sai)
        List<Pet> rawPets = booking.getCustomer().getPets();
        List<Pet> activePets = new java.util.ArrayList<>();
        if (rawPets != null) {
            rawPets.sort((p1, p2) -> p2.getPetId().compareTo(p1.getPetId()));
            java.util.Set<String> uniqueKeys = new java.util.HashSet<>();
            for (Pet p : rawPets) {
                String key = (p.getPetName() + "|" + p.getSpecies()).toLowerCase();
                if (!Boolean.TRUE.equals(p.getIsDeleted()) && !uniqueKeys.contains(key)) {
                    activePets.add(p);
                    uniqueKeys.add(key);
                }
            }
        }

        // 3. [NEW] Lấy thông tin User hiện tại để hiển thị Avatar
        if (auth != null) {
            User currentUser = userRepo.findByEmail(auth.getName()).orElse(null);
            model.addAttribute("currentUser", currentUser);
        }

        model.addAttribute("bookingDto", dto);
        model.addAttribute("doctors", doctors);
        model.addAttribute("services", medicalService.getActiveServices());
        model.addAttribute("pets", activePets); // Gửi list Pet sang View
        model.addAttribute("categories", medicalService.getAllCategories()); // [FIX] Added categories like in Create

        return "receptionist/bookings/edit";
    }

    @PostMapping("/update")
    public String updateBooking(@ModelAttribute BookingDTO dto, RedirectAttributes redirectAttributes) {
        try {
            bookingService.updateBookingInfo(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật lịch hẹn thành công!");
            return "redirect:/receptionist/bookings/list";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi cập nhật: " + e.getMessage());
            return "redirect:/receptionist/bookings/edit/" + dto.getBookingId();
        }
    }
}
