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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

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

        User updated = userService.updateProfile(currentUser.getId(), request.fullName, request.phone);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật thành công", toResponse(updated)));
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

    // DELETE /users/{id}  (Admin xóa user)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        userService.softDelete(id);
        return ResponseEntity.ok(ApiResponse.success("Đã xóa tài khoản"));
    }

    // ==================== MAPPER ====================

    private UserResponse toResponse(User user) {
        UserResponse dto = new UserResponse();
        dto.id        = user.getId();
        dto.email     = user.getEmail();
        dto.fullName  = user.getFullName();
        dto.phone     = user.getPhone();
        dto.avatarUrl = user.getAvatarUrl();
        dto.role      = user.getRole().getName().name();
        dto.provider  = user.getAuthProvider().name();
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
    }

    @Getter @Setter
    static class UpdateProfileRequest {
        @NotBlank(message = "Họ tên không được để trống")
        public String fullName;
        public String phone;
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