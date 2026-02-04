package com.petcare.shen.service.facade;

import com.petcare.shen.entity.*;
import com.petcare.shen.repository.*;
import com.petcare.shen.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ExaminationFacade {

    @Autowired
    private DoctorService doctorService;
    @Autowired
    private MedicalService medicalService;
    @Autowired
    private BillingService billingService;
    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private MedicalRecordRepository medicalRepo;
    @Autowired
    private MedicalRecordDetailRepository detailRepo;
    @Autowired
    private PrescriptionItemRepository prescriptionRepo;
    @Autowired
    private MedicineRepository medicineRepo;
    @Autowired
    private ServiceUsageRepository serviceUsageRepo;
    @Autowired
    private MedicalRecordAttachmentRepository attachmentRepo;

    @Transactional(rollbackFor = Exception.class)
    public Integer completeExamination(
            User doctor,
            Integer bookingId,
            LocalDate recheckDate,
            String doctorAdvice,
            String symptoms,
            String diagnosis,
            Double weight,
            Double temperature,
            Integer heartRate,
            String mucousMembrane,
            String crt,
            List<String> fieldNames,
            List<String> fieldValues,
            List<String> fieldUnits,
            List<Integer> medicineIds,
            List<String> medNames,
            List<String> medUnits,
            List<Integer> medQties,
            List<String> medDoses,
            List<Boolean> isPurchased,
            String deletedFileIds,
            MultipartFile[] files,
            List<String> fileDescriptions) throws Exception {

        Booking booking = doctorService.getBookingDetail(bookingId);

        MedicalRecord record = medicalRepo
                .findByBooking_BookingId(bookingId)
                .orElse(new MedicalRecord());

        record.setBooking(booking);
        record.setDoctor(doctor);
        if (record.getVisitDate() == null) {
            record.setVisitDate(LocalDateTime.now());
        }

        // 1. Basic Info
        record.setSymptoms(symptoms);
        record.setDiagnosis(diagnosis);
        record.setWeight(weight);
        record.setTemperature(temperature);
        record.setHeartRate(heartRate);
        record.setMucousMembrane(mucousMembrane);
        record.setCapillaryRefillTime(crt);
        record.setFollowUpDate(recheckDate);
        record.setDoctorNotes(doctorAdvice);

        // 2. Calculate Base Service Price
        BigDecimal price = medicalService.calculateMatchedPrice(
                booking.getService().getServiceId(),
                booking.getPet().getSpecies(),
                booking.getPet().getSex(),
                weight,
                booking.getPet().getAgeInMonths());

        record.setServicePriceAtTime(price);

        MedicalRecord saved = medicalRepo.save(record);

        // 3. Clear old details (for update scenario)
        detailRepo.deleteByMedicalRecord(saved);
        prescriptionRepo.deleteByMedicalRecord(saved);
        serviceUsageRepo.deleteByMedicalRecord(saved);

        // 4. Save Details (Physical Exam)
        if (fieldNames != null) {
            for (int i = 0; i < fieldNames.size(); i++) {
                if (fieldNames.get(i) != null && !fieldNames.get(i).isBlank()) {
                    MedicalRecordDetail d = new MedicalRecordDetail();
                    d.setMedicalRecord(saved);
                    d.setFieldName(fieldNames.get(i));
                    d.setFieldValue(fieldValues.get(i));
                    d.setUnit(fieldUnits.get(i));
                    detailRepo.save(d);
                }
            }
        }

        // 5. Save Prescriptions & Update Stock
        if (medNames != null) {
            for (int i = 0; i < medNames.size(); i++) {
                if (medNames.get(i) == null || medNames.get(i).isBlank()) {
                    continue;
                }

                PrescriptionItem item = new PrescriptionItem();
                item.setMedicalRecord(saved);
                item.setMedicineName(medNames.get(i));
                item.setQuantity(medQties.get(i));
                item.setUnit(medUnits.get(i));
                item.setDosage(medDoses.get(i));
                item.setPurchasedAtClinic(
                        isPurchased != null && i < isPurchased.size() && isPurchased.get(i));

                if (medicineIds != null && i < medicineIds.size() && medicineIds.get(i) != null) {
                    medicineRepo.findById(medicineIds.get(i)).ifPresent(med -> {
                        item.setMedicine(med);
                        Double priceUnit = "Box".equalsIgnoreCase(item.getUnit())
                                ? med.getPriceBox()
                                : "Blister".equalsIgnoreCase(item.getUnit())
                                        ? med.getPriceBlister()
                                        : med.getPricePill();

                        item.setUnitPrice(BigDecimal.valueOf(priceUnit != null ? priceUnit : 0));
                        item.calculateTotalPrice();

                        // Deduct stock if purchased at clinic
                        if (item.isPurchasedAtClinic()) {
                            inventoryService.deductStock(
                                    med.getMedicineId(),
                                    item.getQuantity(),
                                    item.getUnit(),
                                    "Prescription #" + saved.getRecordId());
                        }
                    });
                }

                if (item.getMedicine() == null) {
                    throw new IllegalArgumentException(
                            "Invalid medicine selected: " + medNames.get(i) + ". Please select from the list.");
                }

                prescriptionRepo.save(item);
            }
        }

        // 6. Handle Attachments
        if (deletedFileIds != null && !deletedFileIds.isBlank()) {
            for (String id : deletedFileIds.split(",")) {
                attachmentRepo.deleteById(Integer.parseInt(id.trim()));
            }
        }

        if (files != null && files.length > 0 && !files[0].isEmpty()) {
            doctorService.uploadAttachmentsWithDesc(saved, files, fileDescriptions);
        }

        // 7. Finalize Booking & Create Invoice
        booking.setStatus("WAITING_PAYMENT");
        // We need to save booking status update? Implicitly handled if billingService
        // creates invoice linked to booking?
        // Usually creating invoice is enough, but updating booking status is good.
        // DoctorService.getBookingDetail returns entity. If transaction is open, it
        // might auto-save or we should save it explicitly?
        // Let's assume JPA dirty checking works, or save it explicitly to be safe.
        // But billingService might rely on it.

        billingService.createInvoiceFromMedicalRecord(bookingId, doctor);

        return bookingId;
    }
}
