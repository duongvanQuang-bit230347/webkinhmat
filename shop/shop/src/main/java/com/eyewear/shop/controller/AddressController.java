package com.eyewear.shop.controller;

import com.eyewear.shop.dto.AddressDTO;
import com.eyewear.shop.entity.Address;
import com.eyewear.shop.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {
    private final AddressService addressService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Address>> getMyAddresses(@PathVariable Long userId) {
        return ResponseEntity.ok(addressService.getUserAddresses(userId));
    }

    @PostMapping("/user/{userId}")
    public ResponseEntity<Address> addAddress(@PathVariable Long userId, @RequestBody AddressDTO dto) {
        return ResponseEntity.ok(addressService.createAddress(userId, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAddress(@PathVariable Long id) {
        addressService.deleteAddress(id);
        return ResponseEntity.ok("Xóa địa chỉ thành công!");
    }

    @PatchMapping("/{id}/default/user/{userId}")
    public ResponseEntity<Address> setDefaultAddress(@PathVariable Long id, @PathVariable Long userId) {
        return ResponseEntity.ok(addressService.setDefault(userId, id));
    }
}