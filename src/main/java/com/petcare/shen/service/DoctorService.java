package com.petcare.shen.service;

import com.petcare.shen.entity.*;
import com.petcare.shen.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class DoctorService {

    @Autowired private BookingRepository bookingRepo;
    @Autowired private MedicalRecordRepository medicalRepo;
    @Autowired private MedicalRecordAttachmentRepository attachmentRepo;
    @Autowired private InventoryService inventoryService; 

    // ==================================================================
    // 1. DATA QUERY METHODS (READ-ONLY)
    // ==================================================================

    @Transactional(readOnly = true)
    public List<Booking> getWaitingPatients(Integer doctorId) {
        return bookingRepo.findWaitingPatients(doctorId, LocalDate.now());
    }

    @Transactional(readOnly = true)
    public Booking getBookingDetail(Integer bookingId) {
        return bookingRepo.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking record not found!"));
    }

    @Transactional(readOnly = true)
    public List<Booking> getPetHistory(Integer petId) {
        return bookingRepo.findPetMedicalHistory(petId);
    }
    
    @Transactional(readOnly = true)
    public MedicalRecord getMedicalRecordByBooking(Integer bookingId) {
        return medicalRepo.findByBooking_BookingId(bookingId).orElse(null);
    }
    
    @Transactional(readOnly = true)
    public List<Booking> getPatientsByDate(Integer doctorId, LocalDate date) {
        return bookingRepo.findByDoctor_UserIdAndBookingDateOrderByStartTimeAsc(doctorId, date);
    }

    // ==================================================================
    // 2. EXAMINATION COMPLETION LOGIC
    // ==================================================================
    
    /**
     * Updates booking status to WAITING_PAYMENT and saves medical record data.
     */
    @Transactional(rollbackFor = Exception.class)
    public void completeExamination(Integer bookingId, MedicalRecord recordData) {
        Booking booking = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking does not exist!"));

        // Transition status so Receptionist can process billing
        booking.setStatus("WAITING_PAYMENT");
        bookingRepo.save(booking);

        recordData.setBooking(booking);
        
        // Ensure VisitDate is recorded
        if (recordData.getVisitDate() == null) {
            recordData.setVisitDate(LocalDateTime.now());
        }

        medicalRepo.save(recordData);
    }

    /**
     * Explicitly save booking for status transitions managed by controller.
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveBooking(Booking booking) {
        bookingRepo.save(booking);
    }

    // ==================================================================
    // 3. ATTACHMENT UPLOAD HANDLING
    // ==================================================================
    
    @Transactional(rollbackFor = Exception.class)
    public void uploadAttachmentsWithDesc(MedicalRecord record, MultipartFile[] files, List<String> descriptions) throws IOException {
        String uploadDir = "uploads/medical-records/"; 
        Path uploadPath = Paths.get(uploadDir);
        
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        for (int i = 0; i < files.length; i++) {
            MultipartFile file = files[i];
            if (file == null || file.isEmpty()) continue;

            // Clean filename to prevent OS-level errors
            String cleanFileName = file.getOriginalFilename().replaceAll("[^a-zA-Z0-9\\.\\-]", "_");
            String fileName = System.currentTimeMillis() + "_" + cleanFileName;
            
            Files.copy(file.getInputStream(), uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);

            // Save to MedicalRecordAttachments table
            MedicalRecordAttachment attachment = new MedicalRecordAttachment();
            attachment.setMedicalRecord(record);
            attachment.setFilePath(fileName);
            attachment.setFileType(file.getContentType());
            
            // Sync descriptions from form
            if (descriptions != null && i < descriptions.size()) {
                attachment.setDescription(descriptions.get(i));
            }
            
            attachmentRepo.save(attachment);
        }
    }
}