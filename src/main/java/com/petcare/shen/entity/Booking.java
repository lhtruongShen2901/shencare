package com.petcare.shen.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "Bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "BookingId")
    private Integer bookingId;

    // --- CÁC KHÓA NGOẠI (JOIN) ---
    @ManyToOne
    @JoinColumn(name = "CustomerId", nullable = false)
    private Customer customer;

    @ManyToOne
    @JoinColumn(name = "PetId", nullable = false)
    private Pet pet;

    @ManyToOne
    @JoinColumn(name = "ServiceId", nullable = false)
    private ServiceEntity service; // MedicalService dùng field này

    @ManyToOne
    @JoinColumn(name = "DoctorId", nullable = true)
    private User doctor;

    // --- THÔNG TIN CƠ BẢN ---
    @Column(name = "BookingDate", nullable = false)
    private LocalDate bookingDate;

    @Column(name = "SlotTime") // Để nullable vì giờ dùng StartTime
    private String slotTime;

    @Column(name = "Note", columnDefinition = "NVARCHAR(MAX)")
    private String note;

    @Column(name = "Status")
    private String status = "CONFIRMED"; // CONFIRMED, COMPLETED, CANCELLED, NO_SHOW

    @Column(name = "CreatedAt")
    private LocalDateTime createdAt = LocalDateTime.now();

    // --- THÊM MỚI: CHIỀU TRẢ VỀ ---
    @Column(name = "IsDropoffRequired")
    private Boolean isDropoffRequired = false;

    @Column(name = "DropoffAddress")
    private String dropoffAddress;

    // Map sang User để hiện tên Lễ tân (nếu cần), hoặc để Integer như cũ cũng được
    // Ở đây mình để User để tiện truy vấn
    @ManyToOne
    @JoinColumn(name = "CreatedBy")
    private User createdBy;

    // --- [TASK 4] TIME-BASED & PRIORITY ---
    @Column(name = "StartTime")
    private LocalTime startTime;

    @Column(name = "EndTime")
    private LocalTime endTime;

    @Column(name = "IsEmergency")
    private Boolean isEmergency = false;

    // --- [TASK 4] PET PICKUP (LOGISTICS) ---
    @Column(name = "IsPickupRequired")
    private Boolean isPickupRequired = false;

    @Column(name = "PickupAddress")
    private String pickupAddress;

    @Column(name = "PickupStatus")
    private String pickupStatus; // PENDING, ASSIGNED, PICKED_UP...

    @ManyToOne
    @JoinColumn(name = "PickupStaffId")
    private User pickupStaff;

    // =========================================================
    // GETTER & SETTER
    // =========================================================
    public Integer getBookingId() {
        return bookingId;
    }

    public void setBookingId(Integer bookingId) {
        this.bookingId = bookingId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Pet getPet() {
        return pet;
    }

    public void setPet(Pet pet) {
        this.pet = pet;
    }

    public ServiceEntity getService() {
        return service;
    }

    public void setService(ServiceEntity service) {
        this.service = service;
    }

    public User getDoctor() {
        return doctor;
    }

    public void setDoctor(User doctor) {
        this.doctor = doctor;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(LocalDate bookingDate) {
        this.bookingDate = bookingDate;
    }

    public String getSlotTime() {
        return slotTime;
    }

    public void setSlotTime(String slotTime) {
        this.slotTime = slotTime;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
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

    public String getPickupStatus() {
        return pickupStatus;
    }

    public void setPickupStatus(String pickupStatus) {
        this.pickupStatus = pickupStatus;
    }

    public User getPickupStaff() {
        return pickupStaff;
    }

    public void setPickupStaff(User pickupStaff) {
        this.pickupStaff = pickupStaff;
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

}
