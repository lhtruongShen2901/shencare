package com.petcare.shen.repository;

import com.petcare.shen.entity.Pet;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PetRepository extends JpaRepository<Pet, Integer> {
        // Lấy tất cả thú cưng của 1 khách hàng (để hiện trong trang chi tiết khách)
        List<Pet> findByCustomer_CustomerIdAndIsDeletedFalse(Integer customerId);

        @org.springframework.data.jpa.repository.Query("SELECT p FROM Pet p WHERE p.isDeleted = false " +
                        "AND EXISTS (SELECT mr FROM MedicalRecord mr JOIN mr.booking b WHERE b.pet = p AND b.status = 'COMPLETED') "
                        +
                        "AND (" +
                        "p.petName LIKE %:keyword% OR " +
                        "p.customer.fullName LIKE %:keyword% OR " +
                        "p.customer.phoneNumber LIKE %:keyword%)")
        org.springframework.data.domain.Page<Pet> searchPets(String keyword,
                        org.springframework.data.domain.Pageable pageable);

        @org.springframework.data.jpa.repository.Query("SELECT p FROM Pet p WHERE p.isDeleted = false " +
                        "AND EXISTS (SELECT mr FROM MedicalRecord mr JOIN mr.booking b WHERE b.pet = p AND b.status = 'COMPLETED') "
                        +
                        "AND (:species IS NULL OR p.species = :species OR (:species = 'Dog' AND p.species = 'Chó') OR (:species = 'Cat' AND p.species = 'Mèo')) "
                        +
                        "AND (" +
                        "p.petName LIKE %:keyword% OR " +
                        "p.customer.fullName LIKE %:keyword% OR " +
                        "p.customer.phoneNumber LIKE %:keyword%)")
        org.springframework.data.domain.Page<Pet> searchPetsWithFilter(String keyword, String species,
                        org.springframework.data.domain.Pageable pageable);
}