package com.petcare.shen.controller;

import com.petcare.shen.dto.CustomerDTO;
import com.petcare.shen.dto.PetDTO;
import com.petcare.shen.entity.Booking;
import com.petcare.shen.entity.Customer;
import com.petcare.shen.entity.Pet;
import com.petcare.shen.repository.BookingRepository;
import com.petcare.shen.service.CustomerService;
import com.petcare.shen.service.PetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import org.springframework.data.domain.Sort;

@Controller
@RequestMapping("/receptionist/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;
    @Autowired
    private PetService petService;
    @Autowired
    private BookingRepository bookingRepo;

    // =========================================================
    // 1. DANH SÁCH & TÌM KIẾM (ĐÃ CẬP NHẬT SORT)
    // =========================================================
    @GetMapping
    public String listCustomers(Model model,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "") String keyword) {

        // [CẬP NHẬT] Thêm Sort.by(DESC, "customerId") để khách mới nhất (Google/Tạo
        // tay) hiện lên đầu
        Page<Customer> customerPage = customerService.searchCustomers(
                keyword,
                PageRequest.of(page, 10, Sort.by(Sort.Direction.DESC, "customerId")));

        model.addAttribute("customers", customerPage);
        model.addAttribute("keyword", keyword);

        // Gợi ý tạo mới nếu tìm SĐT không thấy (Logic này của bạn rất hay, giữ nguyên!)
        if (customerPage.isEmpty() && keyword.matches("\\d+") && keyword.length() >= 9) {
            model.addAttribute("newPhoneNumber", keyword);
        }
        return "receptionist/customers/list";
    }

    // =========================================================
    // 2. TẠO KHÁCH HÀNG MỚI
    // =========================================================
    @GetMapping("/create")
    public String showCreateForm(Model model, @RequestParam(required = false) String phone) {
        CustomerDTO dto = new CustomerDTO();
        if (phone != null) {
            dto.setPhoneNumber(phone);
        }
        model.addAttribute("customerDto", dto);
        return "receptionist/customers/create";
    }

    @PostMapping("/create")
    public String createCustomer(@ModelAttribute CustomerDTO dto, RedirectAttributes redirectAttributes) {
        try {
            Customer c = customerService.createCustomer(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Profile created: " + c.getFullName());
            return "redirect:/receptionist/customers/detail/" + c.getCustomerId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/receptionist/customers/create";
        }
    }

    // =========================================================
    // 3. CHI TIẾT KHÁCH HÀNG (DASHBOARD) - [ĐÃ SỬA LỌC PET]
    // =========================================================
    @GetMapping("/detail/{id}")
    public String showCustomerDetail(@PathVariable Integer id, Model model) {
        try {
            // 1. Lấy thông tin khách
            Customer customer = customerService.getCustomerById(id);

            // 2. Lấy lịch sử đặt hẹn
            List<Booking> bookingHistory = bookingRepo.findByCustomer_CustomerIdOrderByBookingDateDesc(id);

            // --- 3. [QUAN TRỌNG] LỌC DANH SÁCH THÚ CƯNG ---
            // Mục đích: Chỉ hiển thị 1 con pet duy nhất cho mỗi Tên + Loài (Loại bỏ pet
            // rác/trùng lặp)
            List<Pet> rawPets = customer.getPets();
            List<Pet> activePets = new java.util.ArrayList<>();

            if (rawPets != null) {
                // Sắp xếp ID giảm dần (để lấy con mới nhất)
                rawPets.sort((p1, p2) -> p2.getPetId().compareTo(p1.getPetId()));

                java.util.Set<String> uniqueKeys = new java.util.HashSet<>();

                for (Pet p : rawPets) {
                    // Tạo khóa duy nhất: tên + loài (Ví dụ: "Mimi|Chó")
                    String key = (p.getPetName() + "|" + p.getSpecies()).toLowerCase();

                    // Chỉ lấy nếu chưa bị xóa AND chưa có trong danh sách hiển thị
                    boolean isNotDeleted = !Boolean.TRUE.equals(p.getIsDeleted());

                    if (isNotDeleted && !uniqueKeys.contains(key)) {
                        activePets.add(p);
                        uniqueKeys.add(key); // Đánh dấu đã lấy
                    }
                }
            }
            // ---------------------------------------------------

            // 4. Thống kê
            long totalBookings = bookingHistory.size();
            long cancelCount = bookingHistory.stream()
                    .filter(b -> "CANCELLED".equals(b.getStatus())).count();

            // 5. Đẩy dữ liệu ra View
            model.addAttribute("customer", customer);
            model.addAttribute("bookings", bookingHistory);
            model.addAttribute("activePets", activePets); // <--- SỬ DỤNG DANH SÁCH ĐÃ LỌC NÀY

            model.addAttribute("totalBookings", totalBookings);
            model.addAttribute("cancelCount", cancelCount);

            // DTO cho Modal thêm mới
            PetDTO petDto = new PetDTO();
            petDto.setCustomerId(id);
            model.addAttribute("petDto", petDto);

            return "receptionist/customers/detail";
        } catch (Exception e) {
            e.printStackTrace(); // Nên in lỗi ra để debug nếu có vấn đề
            return "redirect:/receptionist/customers";
        }
    }

    // =========================================================
    // 4. SỬA & XÓA KHÁCH HÀNG
    // =========================================================
    @GetMapping("/edit/{id}")
    public String showEditCustomer(@PathVariable Integer id, Model model) {
        Customer c = customerService.getCustomerById(id);
        CustomerDTO dto = new CustomerDTO();
        dto.setFullName(c.getFullName());
        dto.setPhoneNumber(c.getPhoneNumber());
        dto.setEmail(c.getEmail());
        dto.setAddress(c.getAddress());
        dto.setNotes(c.getNotes());
        dto.setAvatar(c.getAvatar()); // Pass current avatar logic

        model.addAttribute("customer", c);
        model.addAttribute("customerDto", dto);
        return "receptionist/customers/edit-customer";
    }

    @PostMapping("/update/{id}")
    public String updateCustomer(@PathVariable Integer id, @ModelAttribute CustomerDTO dto,
            RedirectAttributes redirectAttributes) {
        try {
            customerService.updateCustomer(id, dto);
            redirectAttributes.addFlashAttribute("successMessage", "Update successful!");
            return "redirect:/receptionist/customers/detail/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/receptionist/customers/edit/" + id;
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteCustomer(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        customerService.deleteCustomer(id);
        redirectAttributes.addFlashAttribute("successMessage", "Customer profile deleted.");
        return "redirect:/receptionist/customers";
    }

    // =========================================================
    // 5. QUẢN LÝ THÚ CƯNG (ADD/EDIT/DELETE)
    // =========================================================
    @PostMapping("/add-pet")
    public String addPet(@ModelAttribute PetDTO petDto, RedirectAttributes redirectAttributes) {
        if (petDto.getCustomerId() == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: Owner not identified!");
            return "redirect:/receptionist/customers";
        }
        try {
            // Lưu Pet (Có thể thêm logic upload ảnh ở đây nếu cần, hiện tại dùng service cơ
            // bản)
            petService.addPet(petDto);
            redirectAttributes.addFlashAttribute("successMessage", "Pet added successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/receptionist/customers/detail/" + petDto.getCustomerId();
    }

    @GetMapping("/pet/edit/{petId}")
    public String showEditPet(@PathVariable Integer petId, Model model) {
        Pet p = petService.getPetById(petId);
        PetDTO dto = new PetDTO();
        // Map data... (Có thể dùng Mapper cho gọn)
        dto.setPetName(p.getPetName());
        dto.setSpecies(p.getSpecies());
        dto.setBreed(p.getBreed());
        dto.setSex(p.getSex());
        dto.setCurrentWeight(p.getCurrentWeight());
        dto.setDateOfBirth(p.getDateOfBirth());
        dto.setMicrochipNo(p.getMicrochipNo());
        dto.setIsSterilized(p.getIsSterilized());
        dto.setTemperament(p.getTemperament());
        dto.setAllergyDetails(p.getAllergyDetails());
        dto.setColor(p.getColor());
        dto.setChronicConditions(p.getChronicConditions());

        model.addAttribute("pet", p);
        model.addAttribute("petDto", dto);
        return "receptionist/customers/edit-pet";
    }

    @PostMapping("/pet/update/{petId}")
    public String updatePet(@PathVariable Integer petId, @ModelAttribute PetDTO dto,
            RedirectAttributes redirectAttributes) {
        try {
            petService.updatePet(petId, dto);
            Pet p = petService.getPetById(petId);
            redirectAttributes.addFlashAttribute("successMessage", "Pet updated successfully!");
            return "redirect:/receptionist/customers/detail/" + p.getCustomer().getCustomerId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/receptionist/customers/pet/edit/" + petId;
        }
    }

    @PostMapping("/pet/delete/{petId}")
    public String deletePet(@PathVariable Integer petId, RedirectAttributes redirectAttributes) {
        Pet p = petService.getPetById(petId);
        Integer ownerId = p.getCustomer().getCustomerId();
        petService.deletePet(petId);
        redirectAttributes.addFlashAttribute("successMessage", "Pet deleted.");
        return "redirect:/receptionist/customers/detail/" + ownerId;
    }
}
