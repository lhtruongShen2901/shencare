package com.petcare.shen.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.hibernate.annotations.Where;

@Entity
@Table(name = "Pets")
// @Where(clause = "IsDeleted = 0") -- MOVED to manual query filtering as this
// breaks historical Bookings
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PetId")
    private Integer petId;

    // Quan hệ N-1: Thú cưng thuộc về 1 khách hàng
    @ManyToOne
    @JoinColumn(name = "CustomerId", nullable = false)
    private Customer customer;

    @Column(name = "PetCode", length = 20, unique = true)
    private String petCode; // Mã định danh (VD: PET-2025-001)

    @Column(name = "PetName", nullable = false, length = 100)
    private String petName;

    @Column(name = "Species", nullable = false, length = 50)
    private String species; // Dog, Cat...

    @Column(name = "Breed", length = 100)
    private String breed; // Giống (Poodle...)

    @Column(name = "Sex", length = 1)
    private String sex; // M, F, U

    @Column(name = "MicrochipNo", length = 50)
    private String microchipNo;

    @Column(name = "DateOfBirth")
    private LocalDate dateOfBirth;

    @Column(name = "CurrentWeight")
    private Double currentWeight;

    @Column(name = "IsSterilized")
    private Boolean isSterilized = false;

    @Column(name = "Temperament", length = 50)
    private String temperament; // Gentle, Aggressive...

    @Column(name = "AllergyDetails", columnDefinition = "NVARCHAR(MAX)")
    private String allergyDetails;

    @Column(name = "AvatarUrl")
    private String avatarUrl;

    @Column(name = "IsDeleted")
    private Boolean isDeleted = false;

    @Column(name = "CreatedAt")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "Color", length = 50)
    private String color;

    @Column(name = "ChronicConditions", columnDefinition = "NVARCHAR(MAX)")
    private String chronicConditions;

    public Pet() {
    }

    // --- Getters & Setters ---
    public Integer getPetId() {
        return petId;
    }

    public void setPetId(Integer petId) {
        this.petId = petId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public String getPetCode() {
        return petCode;
    }

    public void setPetCode(String petCode) {
        this.petCode = petCode;
    }

    public String getPetName() {
        return petName;
    }

    public void setPetName(String petName) {
        this.petName = petName;
    }

    public String getSpecies() {
        return species;
    }

    public void setSpecies(String species) {
        this.species = species;
    }

    public String getBreed() {
        return breed;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }

    public String getSex() {
        return sex;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    public String getMicrochipNo() {
        return microchipNo;
    }

    public void setMicrochipNo(String microchipNo) {
        this.microchipNo = microchipNo;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public Double getCurrentWeight() {
        return currentWeight;
    }

    public void setCurrentWeight(Double currentWeight) {
        this.currentWeight = currentWeight;
    }

    public Boolean getIsSterilized() {
        return isSterilized;
    }

    public void setIsSterilized(Boolean isSterilized) {
        this.isSterilized = isSterilized;
    }

    public String getTemperament() {
        return temperament;
    }

    public void setTemperament(String temperament) {
        this.temperament = temperament;
    }

    public String getAllergyDetails() {
        return allergyDetails;
    }

    public void setAllergyDetails(String allergyDetails) {
        this.allergyDetails = allergyDetails;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public Boolean getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getChronicConditions() {
        return chronicConditions;
    }

    public void setChronicConditions(String chronicConditions) {
        this.chronicConditions = chronicConditions;
    }

    public Integer getAgeInMonths() {
        if (this.dateOfBirth == null)
            return 0;
        return (int) java.time.temporal.ChronoUnit.MONTHS.between(
                this.dateOfBirth, java.time.LocalDate.now());
    }
}
