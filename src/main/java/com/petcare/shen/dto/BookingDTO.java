package com.petcare.shen.dto;

import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.time.LocalTime;

public class BookingDTO {

    // --- 0. ID & Status (QUAN TRỌNG CHO CHỨC NĂNG EDIT) ---
    private Integer bookingId; // Dùng khi Edit
    private String status; // Dùng để giữ trạng thái khi Edit

    // --- 1. ID Tham chiếu (Logic cũ) ---
    private Integer customerId;
    private Integer petId;
    private Integer serviceId;
    private Integer doctorId;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate bookingDate;

    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime startTime;

    private String note;

    // --- 2. Logic Priority & Pickup ---
    private Boolean isEmergency = false;
    private Boolean isPickupRequired = false;
    private String pickupAddress;

    private Boolean isDropoffRequired = false;
    private String dropoffAddress;

    // =================================================================
    // --- 3. Dành cho nhập liệu Khách hàng & Pet Mới ---
    // =================================================================
    private String customerFullName;
    private String customerPhone;
    private String customerEmail;
    private String customerAddress;

    private String newPetName;
    private String newPetSpecies;

    // --- 4. Bổ sung từ yêu cầu mới ---
    private String contactPhone; // Số điện thoại liên hệ cho booking này (có thể khác profile)
    private Double petWeight; // Cân nặng hiện tại (Optional)

    public BookingDTO() {
    }

    // =================================================================
    // GETTERS & SETTERS FULL
    // =================================================================
    public Integer getBookingId() {
        return bookingId;
    }

    public void setBookingId(Integer bookingId) {
        this.bookingId = bookingId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public Integer getPetId() {
        return petId;
    }

    public void setPetId(Integer petId) {
        this.petId = petId;
    }

    public Integer getServiceId() {
        return serviceId;
    }

    public void setServiceId(Integer serviceId) {
        this.serviceId = serviceId;
    }

    public Integer getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Integer doctorId) {
        this.doctorId = doctorId;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(LocalDate bookingDate) {
        this.bookingDate = bookingDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Boolean getIsEmergency() {
        return isEmergency;
    }

    public void setIsEmergency(Boolean isEmergency) {
        this.isEmergency = isEmergency;
    }

    public Boolean getIsPickupRequired() {
        return isPickupRequired;
    }

    public void setIsPickupRequired(Boolean pickupRequired) {
        isPickupRequired = pickupRequired;
    }

    public String getPickupAddress() {
        return pickupAddress;
    }

    public void setPickupAddress(String pickupAddress) {
        this.pickupAddress = pickupAddress;
    }

    public String getCustomerFullName() {
        return customerFullName;
    }

    public void setCustomerFullName(String customerFullName) {
        this.customerFullName = customerFullName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getCustomerAddress() {
        return customerAddress;
    }

    public void setCustomerAddress(String customerAddress) {
        this.customerAddress = customerAddress;
    }

    public String getNewPetName() {
        return newPetName;
    }

    public void setNewPetName(String newPetName) {
        this.newPetName = newPetName;
    }

    public String getNewPetSpecies() {
        return newPetSpecies;
    }

    public void setNewPetSpecies(String newPetSpecies) {
        this.newPetSpecies = newPetSpecies;
    }

    public Boolean getIsDropoffRequired() {
        return isDropoffRequired;
    }

    public void setIsDropoffRequired(Boolean isDropoffRequired) {
        this.isDropoffRequired = isDropoffRequired;
    }

    public String getDropoffAddress() {
        return dropoffAddress;
    }

    public void setDropoffAddress(String dropoffAddress) {
        this.dropoffAddress = dropoffAddress;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public Double getPetWeight() {
        return petWeight;
    }

    public void setPetWeight(Double petWeight) {
        this.petWeight = petWeight;
    }
}
