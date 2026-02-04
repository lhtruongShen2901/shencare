package com.petcare.shen.dto;

public class CustomerDTO {

    private Integer customerId; // Dùng khi update
    private String fullName;
    private String phoneNumber;
    private String email;
    private String address;
    private String notes;

    // Avatar fields
    private String avatar;
    private org.springframework.web.multipart.MultipartFile avatarFile;

    public CustomerDTO() {
    }

    // Getters & Setters
    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public org.springframework.web.multipart.MultipartFile getAvatarFile() {
        return avatarFile;
    }

    public void setAvatarFile(org.springframework.web.multipart.MultipartFile avatarFile) {
        this.avatarFile = avatarFile;
    }
}
