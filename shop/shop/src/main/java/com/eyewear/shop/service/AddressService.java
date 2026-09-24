package com.eyewear.shop.service;

import com.eyewear.shop.dto.AddressDTO;
import com.eyewear.shop.entity.Address;
import com.eyewear.shop.entity.User;
import com.eyewear.shop.repository.AddressRepository;
import com.eyewear.shop.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressService {
    private final AddressRepository addressRepo;
    private final UserRepository userRepo;

    public List<Address> getUserAddresses(Long userId) {
        return addressRepo.findByUserIdOrderByIdDesc(userId);
    }

    public Address createAddress(Long userId, AddressDTO dto) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));

        // Nếu là địa chỉ mặc định, reset các địa chỉ cũ
        if (dto.getIsDefault() != null && dto.getIsDefault()) {
            resetDefaultAddresses(userId);
        }

        Address address = Address.builder()
                .user(user)
                .receiverName(dto.getReceiverName())
                .phone(dto.getPhone())
                .fullAddress(dto.getFullAddress())
                .isDefault(dto.getIsDefault() != null ? dto.getIsDefault() : false)
                .build();
        return addressRepo.save(address);
    }

    public void deleteAddress(Long id) {
        addressRepo.deleteById(id);
    }

    public Address setDefault(Long userId, Long addressId) {
        resetDefaultAddresses(userId);

        Address address = addressRepo.findById(addressId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy địa chỉ"));
        address.setIsDefault(true);
        return addressRepo.save(address);
    }

    private void resetDefaultAddresses(Long userId) {
        List<Address> addresses = getUserAddresses(userId);
        for (Address addr : addresses) {
            addr.setIsDefault(false);
            addressRepo.save(addr);
        }
    }
}