package com.eyewear.shop.repository;

import com.eyewear.shop.entity.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    List<Prescription> findByUserIdOrderByCreatedAtDesc(Long userId);
}