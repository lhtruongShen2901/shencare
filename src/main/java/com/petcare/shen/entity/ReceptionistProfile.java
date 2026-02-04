package com.petcare.shen.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "ReceptionistProfiles")
public class ReceptionistProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer profileId;

    @OneToOne
    @JoinColumn(name = "UserId", nullable = false)
    private User user;

    private String degree; // Bằng cấp
    private String university;
    private String foreignLanguage; // Ngoại ngữ
    private Integer yearOfExperience;

    // Constructor, Getter, Setter (Bạn tự generate nhé)
    public ReceptionistProfile() {}
    
    public Integer getProfileId() { return profileId; }
    public void setProfileId(Integer profileId) { this.profileId = profileId; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getDegree() { return degree; }
    public void setDegree(String degree) { this.degree = degree; }
    public String getUniversity() { return university; }
    public void setUniversity(String university) { this.university = university; }
    public String getForeignLanguage() { return foreignLanguage; }
    public void setForeignLanguage(String foreignLanguage) { this.foreignLanguage = foreignLanguage; }
    public Integer getYearOfExperience() { return yearOfExperience; }
    public void setYearOfExperience(Integer yearOfExperience) { this.yearOfExperience = yearOfExperience; }
}