package com.example.demo.module.user;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserAddressRepository userAddressRepository;
    private final com.example.demo.module.user.RoleRepository roleRepository;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;
    private final com.example.demo.module.order.OrderRepository orderRepository;

    @Value("${app.upload.dir:./uploads}")
    private String uploadDir;

    // ==================== USER ====================

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public List<User> findStaff() {
        return userRepository.findByRoleNames(
                java.util.List.of(Role.RoleName.ADMIN, Role.RoleName.STAFF));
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
    public User updateProfile(Long userId, String fullName, String phone, java.time.LocalDate dateOfBirth) {
        User user = findById(userId);
        user.setFullName(fullName);
        user.setPhone(phone);
        user.setDateOfBirth(dateOfBirth);
        return userRepository.save(user);
    }

    @Transactional
    public void changePassword(Long userId, String currentPassword, String newPassword) {
        User user = findById(userId);
        if (user.getPasswordHash() == null) {
            throw new RuntimeException("Tài khoản đăng nhập qua Google không thể đổi mật khẩu");
        }
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new RuntimeException("Mật khẩu hiện tại không đúng");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    @Transactional
    public User updateAvatar(Long userId, MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new RuntimeException("Chỉ chấp nhận file ảnh");
        }
        String ext = contentType.contains("png") ? ".png" : contentType.contains("gif") ? ".gif" : ".jpg";
        String filename = UUID.randomUUID() + ext;
        try {
            Path dir = Paths.get(uploadDir, "avatars");
            Files.createDirectories(dir);
            Files.write(dir.resolve(filename), file.getBytes());
        } catch (IOException e) {
            throw new RuntimeException("Lưu ảnh thất bại: " + e.getMessage());
        }
        User user = findById(userId);
        user.setAvatarUrl("/uploads/avatars/" + filename);
        return userRepository.save(user);
    }

    @Transactional
    public void softDelete(Long userId) {
        User user = findById(userId);
        user.setDeletedAt(java.time.LocalDateTime.now());
        user.setIsActive(false);
        userRepository.save(user);
    }

    // ==================== CUSTOMERS ====================

    public Page<User> findCustomers(String keyword, Pageable pageable) {
        return userRepository.findCustomers(keyword, pageable);
    }

    public long countOrders(Long userId) {
        return orderRepository.countByUserId(userId);
    }

    public java.math.BigDecimal totalSpent(Long userId) {
        return orderRepository.sumTotalByUserId(userId);
    }

    @Transactional
    public void toggleActive(Long userId) {
        User user = findById(userId);
        user.setIsActive(!Boolean.TRUE.equals(user.getIsActive()));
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
    public UserAddress updateAddress(Long userId, Long addressId, UserAddress newData) {
        UserAddress address = userAddressRepository.findById(addressId)
                .orElseThrow(() -> new RuntimeException("Địa chỉ không tồn tại: " + addressId));
        if (!address.getUser().getId().equals(userId))
            throw new RuntimeException("Bạn không có quyền chỉnh sửa địa chỉ này");
        if (Boolean.TRUE.equals(newData.getIsDefault()))
            clearDefaultAddress(userId);
        address.setFullName(newData.getFullName());
        address.setPhone(newData.getPhone());
        address.setProvince(newData.getProvince());
        address.setDistrict(newData.getDistrict());
        address.setWard(newData.getWard());
        address.setAddress(newData.getAddress());
        if (newData.getIsDefault() != null) address.setIsDefault(newData.getIsDefault());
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