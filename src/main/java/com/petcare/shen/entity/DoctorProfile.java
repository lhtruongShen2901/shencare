package com.petcare.shen.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "DoctorProfiles")
public class DoctorProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ProfileId")
    private Integer profileId;

    // Quan hệ 1-1 với Users
    @OneToOne
    @JoinColumn(name = "UserId", nullable = false, unique = true)
    private User user;

    @Column(name = "LicenseNumber", nullable = false, length = 50)
    private String licenseNumber; // Số chứng chỉ hành nghề

    @Column(name = "Specialization", nullable = false, length = 100)
    private String specialization; // Chuyên khoa

    @Column(name = "Degree", nullable = false, length = 100)
    private String degree; // Bằng cấp

    @Column(name = "University", length = 150)
    private String university; // Trường đào tạo

    @Column(name = "YearOfExperience")
    private Integer yearOfExperience;

    // Constructor rỗng
    public DoctorProfile() {
    }

    // --- Getters and Setters (đầy đủ để UserService gọi) ---

    public Integer getProfileId() { return profileId; }
    public void setProfileId(Integer profileId) { this.profileId = profileId; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public String getDegree() { return degree; }
    public void setDegree(String degree) { this.degree = degree; }

    public String getUniversity() { return university; }
    public void setUniversity(String university) { this.university = university; }

    public Integer getYearOfExperience() { return yearOfExperience; }
    public void setYearOfExperience(Integer yearOfExperience) { this.yearOfExperience = yearOfExperience; }
}