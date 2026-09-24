package com.eyewear.shop.service;

import com.eyewear.shop.dto.UserDTO.*;
import com.eyewear.shop.entity.User;
import com.eyewear.shop.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    public User getProfile(Long userId) {
        return userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
    }

    public User updateProfile(Long userId, ProfileRequest req) {
        User user = getProfile(userId);
        if (req.getFullName() != null) user.setFullName(req.getFullName());
        if (req.getPhone() != null) user.setPhone(req.getPhone());
        if (req.getAddress() != null) user.setAddress(req.getAddress());
        return userRepo.save(user);
    }

    public void changePassword(Long userId, ChangePasswordRequest req) {
        User user = getProfile(userId);
        if (!passwordEncoder.matches(req.getOldPassword(), user.getPassword())) {
            throw new RuntimeException("Mật khẩu cũ không chính xác!");
        }
        user.setPassword(passwordEncoder.encode(req.getNewPassword()));
        userRepo.save(user);
    }

    // --- Chức năng của Admin ---
    public List<User> getAllUsers() {
        return userRepo.findAll();
    }

    public User toggleStatus(Long id) {
        User user = getProfile(id);
        user.setIsActive(!user.getIsActive());
        return userRepo.save(user);
    }
}