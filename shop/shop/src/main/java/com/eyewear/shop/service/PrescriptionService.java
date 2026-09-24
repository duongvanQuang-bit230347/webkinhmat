package com.eyewear.shop.service;

import com.eyewear.shop.dto.PrescriptionDTO;
import com.eyewear.shop.entity.Prescription;
import com.eyewear.shop.entity.User;
import com.eyewear.shop.repository.PrescriptionRepository;
import com.eyewear.shop.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PrescriptionService {
    private final PrescriptionRepository prescriptionRepo;
    private final UserRepository userRepo;

    public List<Prescription> getUserPrescriptions(Long userId) {
        return prescriptionRepo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Prescription addPrescription(Long userId, PrescriptionDTO dto) {
        User user = userRepo.findById(userId).orElseThrow();
        Prescription p = Prescription.builder()
                .user(user)
                .recordName(dto.getRecordName())
                .leftEyeSph(dto.getLeftEyeSph())
                .leftEyeCyl(dto.getLeftEyeCyl())
                .leftEyeAxis(dto.getLeftEyeAxis())
                .rightEyeSph(dto.getRightEyeSph())
                .rightEyeCyl(dto.getRightEyeCyl())
                .rightEyeAxis(dto.getRightEyeAxis())
                .pd(dto.getPd())
                .build();
        return prescriptionRepo.save(p);
    }

    public void deletePrescription(Long id) {
        prescriptionRepo.deleteById(id);
    }
}