package com.petcare.shen.dto;

import com.petcare.shen.entity.Role;
import org.springframework.web.multipart.MultipartFile;

public class UserCreateDTO {

    // --- Thông tin chung ---
    private String fullName;
    private String email;
    private String password;
    private String phoneNumber;
    private Role role;
    private String citizenId;
    private MultipartFile avatarFile; // Hứng file ảnh upload

    // --- Thông tin Bác sĩ (chỉ dùng nếu role = DOCTOR) ---
    private String licenseNumber;
    private String specialization;
    private String degree;
    private String university;
    private Integer yearOfExperience;

    // --- MỚI: Thông tin Lễ tân ---
    private String receptionDegree;      // Bằng cấp lễ tân
    private String receptionUniversity;  // Trường lễ tân
    private String foreignLanguage;      // Ngoại ngữ
    private Integer receptionExp;        // Kinh nghiệm lễ tân

    // --- Constructor Rỗng ---
    public UserCreateDTO() {
    }

    // --- Getters and Setters (Thủ công) ---
    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public MultipartFile getAvatarFile() {
        return avatarFile;
    }

    public void setAvatarFile(MultipartFile avatarFile) {
        this.avatarFile = avatarFile;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public String getDegree() {
        return degree;
    }

    public void setDegree(String degree) {
        this.degree = degree;
    }

    public String getUniversity() {
        return university;
    }

    public void setUniversity(String university) {
        this.university = university;
    }

    public Integer getYearOfExperience() {
        return yearOfExperience;
    }

    public void setYearOfExperience(Integer yearOfExperience) {
        this.yearOfExperience = yearOfExperience;
    }

    public String getCitizenId() {
        return citizenId;
    }

    public void setCitizenId(String citizenId) {
        this.citizenId = citizenId;
    }

    public String getReceptionDegree() {
        return receptionDegree;
    }

    public void setReceptionDegree(String receptionDegree) {
        this.receptionDegree = receptionDegree;
    }

    public String getReceptionUniversity() {
        return receptionUniversity;
    }

    public void setReceptionUniversity(String receptionUniversity) {
        this.receptionUniversity = receptionUniversity;
    }

    public String getForeignLanguage() {
        return foreignLanguage;
    }

    public void setForeignLanguage(String foreignLanguage) {
        this.foreignLanguage = foreignLanguage;
    }

    public Integer getReceptionExp() {
        return receptionExp;
    }

    public void setReceptionExp(Integer receptionExp) {
        this.receptionExp = receptionExp;
    }
}
