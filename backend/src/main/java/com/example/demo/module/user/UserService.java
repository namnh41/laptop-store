package com.example.demo.module.user;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserAddressRepository userAddressRepository;
    private final com.example.demo.module.user.RoleRepository roleRepository;

    // ==================== USER ====================

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User không tồn tại: " + id));
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User không tồn tại: " + email));
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Transactional
    public User save(User user) {
        return userRepository.save(user);
    }

    @Transactional
    public User updateProfile(Long userId, String fullName, String phone) {
        User user = findById(userId);
        user.setFullName(fullName);
        user.setPhone(phone);
        return userRepository.save(user);
    }

    @Transactional
    public void softDelete(Long userId) {
        User user = findById(userId);
        user.setDeletedAt(java.time.LocalDateTime.now());
        user.setIsActive(false);
        userRepository.save(user);
    }

    // ==================== POS ====================

    public Page<User> search(String phone, String keyword, Pageable pageable) {
        return userRepository.searchUsers(phone, keyword, pageable);
    }

    @Transactional
    public User createPosCustomer(String phone, String fullName, String email) {
        if (userRepository.existsByPhone(phone))
            throw new RuntimeException("SĐT " + phone + " đã tồn tại");

        User user = new User();
        user.setPhone(phone);
        user.setFullName(fullName);
        // Email null nếu không nhập để tránh duplicate constraint
        user.setEmail(email != null && !email.isBlank() ? email : null);
        user.setIsActive(true);
        Role customerRole = roleRepository.findByName(Role.RoleName.CUSTOMER)
                .orElseThrow(() -> new RuntimeException("Role CUSTOMER không tồn tại"));
        user.setRole(customerRole);
        return userRepository.save(user);
    }

    // ==================== ADDRESS ====================

    public List<UserAddress> getAddresses(Long userId) {
        return userAddressRepository.findByUserId(userId);
    }

    @Transactional
    public UserAddress addAddress(Long userId, UserAddress address) {
        User user = findById(userId);
        address.setUser(user);

        // Nếu là địa chỉ mặc định, bỏ mặc định của các địa chỉ cũ
        if (Boolean.TRUE.equals(address.getIsDefault())) {
            clearDefaultAddress(userId);
        }

        return userAddressRepository.save(address);
    }

    @Transactional
    public UserAddress setDefaultAddress(Long userId, Long addressId) {
        clearDefaultAddress(userId);

        UserAddress address = userAddressRepository.findById(addressId)
                .orElseThrow(() -> new RuntimeException("Địa chỉ không tồn tại: " + addressId));
        address.setIsDefault(true);
        return userAddressRepository.save(address);
    }

    @Transactional
    public void deleteAddress(Long addressId) {
        userAddressRepository.deleteById(addressId);
    }

    // ==================== PRIVATE ====================

    private void clearDefaultAddress(Long userId) {
        userAddressRepository.findByUserIdAndIsDefaultTrue(userId)
                .ifPresent(addr -> {
                    addr.setIsDefault(false);
                    userAddressRepository.save(addr);
                });
    }
}