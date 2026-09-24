package com.eyewear.shop.controller;

import com.eyewear.shop.dto.PrescriptionDTO;
import com.eyewear.shop.entity.Prescription;
import com.eyewear.shop.service.PrescriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/prescriptions")
@RequiredArgsConstructor
public class PrescriptionController {
    private final PrescriptionService prescriptionService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Prescription>> getMyPrescriptions(@PathVariable Long userId) {
        return ResponseEntity.ok(prescriptionService.getUserPrescriptions(userId));
    }

    @PostMapping("/user/{userId}")
    public ResponseEntity<Prescription> addPrescription(@PathVariable Long userId, @RequestBody PrescriptionDTO dto) {
        return ResponseEntity.ok(prescriptionService.addPrescription(userId, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePrescription(@PathVariable Long id) {
        prescriptionService.deletePrescription(id);
        return ResponseEntity.ok("Xóa sổ độ kính thành công!");
    }
}