package com.petcare.shen.controller;

import com.petcare.shen.entity.Invoice;
import com.petcare.shen.repository.InvoiceRepository;
import com.petcare.shen.service.BillingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/payment/momo")
public class MockMoMoController {

    @Autowired
    private InvoiceRepository invoiceRepo;
    @Autowired
    private BillingService billingService;

    // 1. SIMULATE PAYMENT PAGE (FAKE QR CODE)
    @GetMapping("/simulate/{invoiceId}")
    public String simulatePayment(@PathVariable Integer invoiceId, Model model) {
        Invoice invoice = invoiceRepo.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));

        if ("PAID".equals(invoice.getStatus())) {
            return "redirect:/receptionist/bookings/list?message=AlreadyPaid";
        }

        model.addAttribute("invoice", invoice);
        model.addAttribute("amount", invoice.getTotalAmount());
        model.addAttribute("orderId", "MOMO" + System.currentTimeMillis());
        return "payment/momo-simulation";
    }

    // 2. CONFIRM PAYMENT (CALLBACK FROM FAKE APP)
    @PostMapping("/confirm")
    public String confirmPayment(@RequestParam Integer invoiceId,
            @RequestParam String transactionCode,
            RedirectAttributes redirectAttributes) {

        try {
            billingService.processPayment(invoiceId, "MOMO", transactionCode);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Thanh toán MoMo thành công! Mã GD: " + transactionCode);
            return "redirect:/receptionist/bookings/list";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi thanh toán: " + e.getMessage());
            return "redirect:/receptionist/billing/invoice/" + invoiceId; // Back to invoice if fail
        }
    }
}
