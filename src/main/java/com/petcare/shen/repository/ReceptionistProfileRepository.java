package com.petcare.shen.repository;

import com.petcare.shen.entity.ReceptionistProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReceptionistProfileRepository extends JpaRepository<ReceptionistProfile, Integer> {
    java.util.Optional<ReceptionistProfile> findByUser(com.petcare.shen.entity.User user);
}