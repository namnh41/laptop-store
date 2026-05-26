package com.example.demo.module.user;

import com.example.demo.common.ApiResponse;
import com.example.demo.module.user.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    // GET /users/search — POS tìm khách theo SĐT hoặc tên
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> search(
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size) {
        PageRequest pageable = PageRequest.of(page, size);
        Page<UserResponse> result = userService.search(phone, keyword, pageable)
                .map(u -> new UserResponse(u.getId(), u.getFullName(), u.getPhone(), u.getEmail()));
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // POST /users/pos — POS tạo khách mới
    @PostMapping("/pos")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<UserResponse>> createPosCustomer(
            @RequestBody CreateCustomerRequest req) {
        User user = userService.createPosCustomer(req.phone, req.fullName, req.email);
        return ResponseEntity.ok(ApiResponse.success("Tạo khách thành công",
                new UserResponse(user.getId(), user.getFullName(), user.getPhone(), user.getEmail())));
    }


    // GET /users/me  (xem profile của chính mình)
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<UserResponse>> getMe(
            @RequestAttribute User currentUser) {

        return ResponseEntity.ok(ApiResponse.success(toResponse(currentUser)));
    }

    // PUT /users/me  (cập nhật profile)
    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(
            @RequestAttribute User currentUser,
            @Valid @RequestBody UpdateProfileRequest request) {

        User updated = userService.updateProfile(currentUser.getId(), request.fullName, request.phone, request.dateOfBirth);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật thành công", toResponse(updated)));
    }

    // POST /users/me/avatar
    @PostMapping(value = "/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<UserResponse>> uploadAvatar(
            @RequestAttribute User currentUser,
            @RequestParam("file") MultipartFile file) {
        User updated = userService.updateAvatar(currentUser.getId(), file);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật ảnh đại diện thành công", toResponse(updated)));
    }

    // PUT /users/me/password
    @PutMapping("/me/password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @RequestAttribute User currentUser,
            @Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(currentUser.getId(), request.currentPassword, request.newPassword);
        return ResponseEntity.ok(ApiResponse.success("Đổi mật khẩu thành công"));
    }

    // GET /users/me/addresses
    @GetMapping("/me/addresses")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<AddressResponse>>> getAddresses(
            @RequestAttribute User currentUser) {

        List<AddressResponse> addresses = userService.getAddresses(currentUser.getId())
                .stream().map(this::toAddressResponse).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(addresses));
    }

    // POST /users/me/addresses
    @PostMapping("/me/addresses")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<AddressResponse>> addAddress(
            @RequestAttribute User currentUser,
            @Valid @RequestBody AddressRequest request) {

        UserAddress address = toAddressEntity(request);
        UserAddress saved = userService.addAddress(currentUser.getId(), address);
        return ResponseEntity.ok(ApiResponse.success("Thêm địa chỉ thành công", toAddressResponse(saved)));
    }

    // PUT /users/me/addresses/{addressId}
    @PutMapping("/me/addresses/{addressId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<AddressResponse>> updateAddress(
            @RequestAttribute User currentUser,
            @PathVariable Long addressId,
            @Valid @RequestBody AddressRequest request) {
        UserAddress updated = userService.updateAddress(currentUser.getId(), addressId, toAddressEntity(request));
        return ResponseEntity.ok(ApiResponse.success("Cập nhật địa chỉ thành công", toAddressResponse(updated)));
    }

    // PATCH /users/me/addresses/{addressId}/default
    @PatchMapping("/me/addresses/{addressId}/default")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> setDefaultAddress(
            @RequestAttribute User currentUser,
            @PathVariable Long addressId) {

        userService.setDefaultAddress(currentUser.getId(), addressId);
        return ResponseEntity.ok(ApiResponse.success("Đã đặt làm địa chỉ mặc định"));
    }

    // DELETE /users/me/addresses/{addressId}
    @DeleteMapping("/me/addresses/{addressId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(@PathVariable Long addressId) {
        userService.deleteAddress(addressId);
        return ResponseEntity.ok(ApiResponse.success("Đã xóa địa chỉ"));
    }

    // ==================== ADMIN ONLY ====================

    // GET /users  (Admin xem danh sách user)
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        List<UserResponse> users = userService.findAll()
                .stream().map(this::toResponse).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    // GET /users/customers  (Admin quản lý khách hàng)
    @GetMapping("/customers")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getCustomers(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        PageRequest pageable = PageRequest.of(page, size,
                org.springframework.data.domain.Sort.by("createdAt").descending());
        Page<UserResponse> result = userService.findCustomers(keyword, pageable)
                .map(u -> {
                    UserResponse dto = toResponse(u);
                    dto.totalOrders = userService.countOrders(u.getId());
                    dto.createdAt   = u.getCreatedAt();
                    dto.isActive    = u.getIsActive();
                    return dto;
                });
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // PATCH /users/{id}/active  (Admin khoá / mở khoá tài khoản)
    @PatchMapping("/{id}/active")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> toggleActive(@PathVariable Long id) {
        userService.toggleActive(id);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật trạng thái thành công"));
    }

    // DELETE /users/{id}  (Admin xóa user)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        userService.softDelete(id);
        return ResponseEntity.ok(ApiResponse.success("Đã xóa tài khoản"));
    }

    // ==================== STAFF MANAGEMENT ====================

    // GET /users/staff — chỉ lấy ADMIN + STAFF
    @GetMapping("/staff")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getStaff() {
        List<UserResponse> list = userService.findAll().stream()
                .filter(u -> {
                    String rn = u.getRole().getName().name();
                    return "ADMIN".equals(rn) || "STAFF".equals(rn);
                })
                .map(u -> {
                    UserResponse dto = toResponse(u);
                    dto.mustChangePassword = u.getMustChangePassword();
                    return dto;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(list));
    }

    // POST /users/staff — tạo tài khoản nhân viên/admin
    @PostMapping("/staff")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> createStaff(
            @RequestBody CreateStaffRequest req) {
        if (userService.existsByEmail(req.email))
            throw new RuntimeException("Email đã tồn tại");

        Role role = roleRepository.findByName(Role.RoleName.valueOf(req.role))
                .orElseThrow(() -> new RuntimeException("Role không hợp lệ"));

        User user = new User();
        user.setEmail(req.email);
        user.setFullName(req.fullName);
        user.setPhone(req.phone);
        user.setPasswordHash(passwordEncoder.encode(req.password));
        user.setRole(role);
        user.setMustChangePassword(true);
        User saved = userService.save(user);

        UserResponse dto = toResponse(saved);
        dto.mustChangePassword = true;
        return ResponseEntity.ok(ApiResponse.success("Tạo tài khoản thành công", dto));
    }

    // PUT /users/staff/{id} — sửa thông tin nhân viên
    @PutMapping("/staff/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> updateStaff(
            @PathVariable Long id,
            @RequestBody UpdateStaffRequest req) {
        User user = userService.findById(id);
        user.setFullName(req.fullName);
        user.setPhone(req.phone);
        if (req.role != null) {
            Role role = roleRepository.findByName(Role.RoleName.valueOf(req.role))
                    .orElseThrow(() -> new RuntimeException("Role không hợp lệ"));
            user.setRole(role);
        }
        User saved = userService.save(user);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật thành công", toResponse(saved)));
    }

    // DELETE /users/staff/{id} — chỉ xóa STAFF, không xóa ADMIN
    @DeleteMapping("/staff/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteStaff(@PathVariable Long id) {
        User user = userService.findById(id);
        if ("ADMIN".equals(user.getRole().getName().name()))
            throw new RuntimeException("Không thể xóa tài khoản ADMIN");
        userService.softDelete(id);
        return ResponseEntity.ok(ApiResponse.success("Đã xóa nhân viên"));
    }

    // POST /users/staff/{id}/reset-password — đặt lại mật khẩu, gửi email
    @PostMapping("/staff/{id}/reset-password")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> resetStaffPassword(@PathVariable Long id) {
        User user = userService.findById(id);
        String newPwd = UUID.randomUUID().toString().substring(0, 10);
        user.setPasswordHash(passwordEncoder.encode(newPwd));
        user.setMustChangePassword(true);
        userService.save(user);
        return ResponseEntity.ok(ApiResponse.success("Mật khẩu mới: " + newPwd));
    }

    // PUT /users/me/force-change-password — nhân viên đổi mật khẩu bắt buộc
    @PutMapping("/me/force-change-password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> forceChangePassword(
            @RequestAttribute User currentUser,
            @RequestBody ForceChangePasswordRequest req) {
        if (req.newPassword == null || req.newPassword.length() < 6)
            throw new RuntimeException("Mật khẩu phải có ít nhất 6 ký tự");
        if (!req.newPassword.equals(req.confirmPassword))
            throw new RuntimeException("Mật khẩu xác nhận không khớp");
        User user = userService.findById(currentUser.getId());
        user.setPasswordHash(passwordEncoder.encode(req.newPassword));
        user.setMustChangePassword(false);
        userService.save(user);
        return ResponseEntity.ok(ApiResponse.success("Đổi mật khẩu thành công"));
    }

    // ==================== MAPPER ====================

    private UserResponse toResponse(User user) {
        UserResponse dto = new UserResponse();
        dto.id          = user.getId();
        dto.email       = user.getEmail();
        dto.fullName    = user.getFullName();
        dto.phone       = user.getPhone();
        dto.avatarUrl   = user.getAvatarUrl();
        dto.role        = user.getRole().getName().name();
        dto.provider    = user.getAuthProvider().name();
        dto.dateOfBirth = user.getDateOfBirth();
        return dto;
    }

    private AddressResponse toAddressResponse(UserAddress address) {
        AddressResponse dto = new AddressResponse();
        dto.id        = address.getId();
        dto.fullName  = address.getFullName();
        dto.phone     = address.getPhone();
        dto.province  = address.getProvince();
        dto.district  = address.getDistrict();
        dto.ward      = address.getWard();
        dto.address   = address.getAddress();
        dto.isDefault = address.getIsDefault();
        return dto;
    }

    private UserAddress toAddressEntity(AddressRequest request) {
        UserAddress address = new UserAddress();
        address.setFullName(request.fullName);
        address.setPhone(request.phone);
        address.setProvince(request.province);
        address.setDistrict(request.district);
        address.setWard(request.ward);
        address.setAddress(request.address);
        address.setIsDefault(request.isDefault != null && request.isDefault);
        return address;
    }

    // ========== DTOs ==========

    @Getter @Setter
    static class UserResponse {
        public Long   id;
        public String fullName;
        public String phone;
        public String email;
        public UserResponse() {}
        public UserResponse(Long id, String fullName, String phone, String email) {
            this.id = id; this.fullName = fullName; this.phone = phone; this.email = email;
        }
        public String avatarUrl;
        public String role;
        public String provider;
        public java.time.LocalDate dateOfBirth;
        public java.time.LocalDateTime createdAt;
        public Boolean isActive;
        public Long totalOrders;
        public Boolean mustChangePassword;
    }

    @Getter @Setter
    static class CreateStaffRequest {
        public String email;
        public String fullName;
        public String phone;
        public String password;
        public String role; // ADMIN or STAFF
    }

    @Getter @Setter
    static class UpdateStaffRequest {
        public String fullName;
        public String phone;
        public String role;
    }

    @Getter @Setter
    static class ForceChangePasswordRequest {
        public String newPassword;
        public String confirmPassword;
    }

    @Getter @Setter
    static class UpdateProfileRequest {
        @NotBlank(message = "Họ tên không được để trống")
        public String fullName;
        public String phone;
        public java.time.LocalDate dateOfBirth;
    }

    @Getter @Setter
    static class ChangePasswordRequest {
        @NotBlank(message = "Mật khẩu hiện tại không được để trống")
        public String currentPassword;
        @NotBlank(message = "Mật khẩu mới không được để trống")
        public String newPassword;
    }

    @Getter @Setter
    static class AddressRequest {
        @NotBlank public String fullName;
        @NotBlank public String phone;
        @NotBlank public String province;
        @NotBlank public String district;
        @NotBlank public String ward;
        @NotBlank public String address;
        public Boolean isDefault;
    }

    @Getter @Setter
    static class CreateCustomerRequest {
        public String phone;
        public String fullName;
        public String email;
    }

    static class AddressResponse {
        public Long id;
        public String fullName;
        public String phone;
        public String province;
        public String district;
        public String ward;
        public String address;
        public Boolean isDefault;
    }
}