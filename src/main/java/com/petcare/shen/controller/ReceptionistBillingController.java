package com.petcare.shen.controller;

import com.petcare.shen.entity.Invoice;
import com.petcare.shen.entity.Invoice;
// import com.petcare.shen.entity.User; // Removed
import com.petcare.shen.repository.InvoiceRepository;
import com.petcare.shen.repository.InvoiceRepository;
import com.petcare.shen.service.BillingService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@Controller
@RequestMapping("/receptionist/billing")
public class ReceptionistBillingController {

    @Autowired
    private BillingService billingService;
    @Autowired
    private InvoiceRepository invoiceRepo;
    @Autowired
    private com.petcare.shen.repository.MedicalRecordRepository medicalRepo;

    // 1. VIEW INVOICE
    @GetMapping("/invoice/{bookingId}")
    public String showInvoice(@PathVariable Integer bookingId, Model model) {
        // Step 1: Check existence & Create/Update Logic
        Invoice invoice = invoiceRepo.findByBooking_BookingId(bookingId).orElse(null);

        if (invoice == null) {
            // Create new if not exists
            invoice = billingService.createInvoiceFromMedicalRecord(bookingId, null);
        } else {
            // Recalculate to ensure prices are up-to-date
            billingService.recalculateInvoiceTotal(invoice);
        }

        // Step 2: FETCH FULL GRAPH for View (Fix LazyInitException)
        // We re-fetch the invoice with all detached/lazy entities initialized
        invoice = invoiceRepo.findInvoiceWithDetails(bookingId)
                .orElse(invoice); // Fallback to current if fetch fails (rare)

        // Step 3: FETCH MEDICAL RECORD MANUALLY (Since Booking -> MedicalRecord is not
        // bidirectional)
        com.petcare.shen.entity.MedicalRecord record = medicalRepo.findByBooking_BookingId(bookingId).orElse(null);

        model.addAttribute("invoice", invoice);
        model.addAttribute("booking", invoice.getBooking());
        model.addAttribute("medicalRecord", record); // Add this for View to access details

        return "receptionist/billing/invoice";
    }

    // 2. UPDATE ITEM (Ajax or Form)
    @PostMapping("/update-item")
    public String updatePrescriptionItem(
            @RequestParam Integer bookingId,
            @RequestParam Integer itemId,
            @RequestParam Integer quantity,
            @RequestParam(required = false) Boolean purchasedAtClinic) {

        Boolean isPurchased = (purchasedAtClinic != null);
        billingService.updatePrescriptionItem(itemId, quantity, isPurchased);

        return "redirect:/receptionist/billing/invoice/" + bookingId;
    }

    // 3. PAY CASH
    // 3. PAY CASH
    @PostMapping("/pay")
    public String payCash(@RequestParam Integer invoiceId, @RequestParam String method,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        try {
            // Generate transaction code: CASH_TIMESTAMP
            String transCode = "CASH_" + System.currentTimeMillis();
            billingService.processPayment(invoiceId, "CASH", transCode);
            redirectAttributes.addFlashAttribute("successMessage", "Thanh toán thành công! (Tiền mặt)");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi thanh toán: " + e.getMessage());
            // If failed, redirect back to the invoice page so they can retry or see status
            return "redirect:/receptionist/billing/invoice/" + getBookingIdFromInvoice(invoiceId);
        }

        // Redirect back to booking list or show success
        return "redirect:/receptionist/bookings/list?paymentSuccess=true";
    }

    private Integer getBookingIdFromInvoice(Integer invoiceId) {
        Invoice invoice = invoiceRepo.findById(invoiceId).orElse(null);
        if (invoice != null && invoice.getBooking() != null) {
            return invoice.getBooking().getBookingId();
        }
        return null; // Handle null safety
    }

    @Autowired
    private com.petcare.shen.service.MoMoService moMoService;

    // 4. MOMO PAY (Try Real API -> Fallback Mock)
    @GetMapping("/momo-pay/{invoiceId}")
    public String momoPay(@PathVariable Integer invoiceId) {
        Invoice invoice = invoiceRepo.findById(invoiceId).orElse(null);
        if (invoice == null)
            return "redirect:/receptionist/bookings/list";

        String orderId = "INV" + invoiceId + "_" + System.currentTimeMillis();
        String orderInfo = "Thanh toan hoa don #" + invoiceId;
        String amount = String.valueOf(invoice.getTotalAmount().longValue());

        // TRY REAL MOMO
        String payUrl = moMoService.createPayment(orderId, orderInfo, amount);
        if (payUrl != null) {
            return "redirect:" + payUrl;
        }

        // FALLBACK MOCK
        return "redirect:/payment/momo/simulate/" + invoiceId;
    }

    // 5. MOMO RETURN RESULT (Callback from Real MoMo)
    @GetMapping("/pay/momo-result")
    public String momoReturn(
            @RequestParam Map<String, String> items,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {

        // Check errorCode or resultCode (MoMo sometimes uses resultCode)
        String errorCode = items.get("errorCode");
        if (errorCode == null) {
            errorCode = items.get("resultCode");
        }

        String orderId = items.get("orderId");
        String transId = items.get("transId");

        if ("0".equals(errorCode)) {
            // Success
            // Parse Invoice ID from Order ID (INV123_timestamp)
            try {
                if (orderId != null) {
                    String[] parts = orderId.split("_");
                    if (parts.length > 0) {
                        String invoiceIdStr = parts[0].replace("INV", "");
                        Integer invoiceId = Integer.parseInt(invoiceIdStr);

                        billingService.processPayment(invoiceId, "MOMO", transId);
                        redirectAttributes.addFlashAttribute("successMessage",
                                "Thanh toán MoMo thành công! Mã GD: " + transId);
                    } else {
                        throw new RuntimeException("Invalid Order ID format: " + orderId);
                    }
                } else {
                    throw new RuntimeException("OrderId is null");
                }
            } catch (Exception e) {
                redirectAttributes.addFlashAttribute("errorMessage", "Lỗi xử lý kết quả: " + e.getMessage());
            }
        } else {
            // Cancel or Fail
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Giao dịch thất bại hoặc bị hủy. Mã lỗi: " + errorCode);
        }

        return "redirect:/receptionist/bookings/list";
    }

    // 7. [NEW] ADD SERVICE TO INVOICE
    @PostMapping("/add-service")
    public String addService(@RequestParam Integer bookingId, @RequestParam Integer serviceId,
            @RequestParam Integer invoiceId) {
        billingService.addServiceToInvoice(invoiceId, serviceId);
        return "redirect:/receptionist/billing/invoice/" + bookingId;
    }

    // 8. [NEW] REMOVE SERVICE FROM INVOICE
    @PostMapping("/remove-service")
    public String removeService(@RequestParam Integer bookingId, @RequestParam Integer usageId,
            @RequestParam Integer invoiceId) {
        billingService.removeServiceFromInvoice(invoiceId, usageId);
        return "redirect:/receptionist/billing/invoice/" + bookingId;
    }

    // 9. [NEW] ADD MEDICINE TO INVOICE
    @PostMapping("/add-medicine")
    public String addMedicine(@RequestParam Integer bookingId, @RequestParam Integer medicineId,
            @RequestParam Integer invoiceId) {
        billingService.addMedicineToInvoice(invoiceId, medicineId);
        return "redirect:/receptionist/billing/invoice/" + bookingId;
    }

    // 10. [NEW] REMOVE MEDICINE FROM INVOICE
    @PostMapping("/remove-item")
    public String removeMedicine(@RequestParam Integer bookingId, @RequestParam Integer itemId,
            @RequestParam Integer invoiceId) {
        billingService.removeMedicineFromInvoice(invoiceId, itemId);
        return "redirect:/receptionist/billing/invoice/" + bookingId;
    }

    // --- CẤU HÌNH DATA CHO VIEW (Modal Search) ---
    @Autowired
    private com.petcare.shen.repository.ServiceRepository serviceRepo;
    @Autowired
    private com.petcare.shen.repository.MedicineRepository medicineRepo;

    @ModelAttribute("allServices")
    public java.util.List<com.petcare.shen.entity.ServiceEntity> allServices() {
        return serviceRepo.findAll(); // Có thể tối ưu bằng cách chỉ lấy Active
    }

    @ModelAttribute("allMedicines")
    public java.util.List<com.petcare.shen.entity.Medicine> allMedicines() {
        return medicineRepo.findAll(); // Có thể tối ưu
    }

}
