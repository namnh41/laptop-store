# Luồng Hoạt Động Của Hệ Thống LaptopStore

Tài liệu này mô tả chi tiết các luồng hoạt động chính trong hệ thống **LaptopStore** phục vụ cho việc nghiên cứu và bảo vệ đồ án.

---

## 1. Luồng Xác Thực (Authentication Flow)

Hệ thống sử dụng cơ chế xác thực không trạng thái (Stateless Authentication) dựa trên **JWT (JSON Web Token)**.

### Sơ đồ Đăng nhập
```mermaid
sequenceDiagram
    actor User as Khách hàng
    participant FE as Frontend (VueJS)
    participant BE as Backend (Spring Boot)
    participant DB as Database (MySQL)

    User->>FE: Nhập Email & Mật khẩu
    FE->>BE: POST /api/auth/login {email, password}
    BE->>DB: Truy vấn User theo email
    DB-->>BE: Trả về thông tin User (kèm Hash Password)
    
    alt Sai mật khẩu
        BE-->>FE: 400 Bad Request (Email/Pass sai)
        FE-->>User: Hiển thị thông báo lỗi
    else Đúng mật khẩu
        BE->>BE: Generate Access Token & Refresh Token (JWT)
        BE-->>FE: 200 OK {accessToken, refreshToken, user}
        FE->>FE: Lưu Token vào LocalStorage / Pinia Store
        FE-->>User: Chuyển hướng về Trang chủ / Dashboard
    end
```

### Cơ chế phân quyền (Authorization)
- Token sẽ chứa các payload (claims) như `email`, `role`, và `type` (access/refresh).
- Tại mỗi API cần bảo mật, Spring Security (thông qua `JwtAuthenticationFilter`) sẽ đánh chặn request, kiểm tra Access Token trong header `Authorization: Bearer <token>`.
- Nếu Token hợp lệ, phân quyền được thiết lập cho context hiện tại. Ngược lại trả về `401 Unauthorized`.

---

## 2. Luồng Đặt Hàng & Quản Lý Hóa Đơn (Order Flow)

Luồng này mô tả quá trình từ lúc khách hàng thêm sản phẩm vào giỏ hàng đến khi đơn hàng được giao thành công.

### Sơ đồ Đặt hàng
```mermaid
sequenceDiagram
    actor User as Khách hàng
    participant FE as Frontend (VueJS)
    participant BE as Backend (Spring Boot)
    participant DB as Database (MySQL)

    User->>FE: Bấm "Thêm vào giỏ"
    FE->>BE: POST /api/cart/items (Gửi Product Variant ID)
    BE->>DB: Kiểm tra số lượng tồn kho (Stock)
    DB-->>BE: Tồn kho hợp lệ
    BE->>DB: Lưu Item vào Giỏ hàng
    BE-->>FE: 200 OK (Cập nhật giỏ hàng thành công)

    User->>FE: Tiến hành Thanh toán (Checkout)
    FE->>BE: POST /api/orders (Gửi Thông tin nhận hàng, Phương thức TT)
    
    BE->>DB: Trừ tồn kho & Chuyển Item sang Order Item
    BE->>DB: Tạo Order mới (Status = PENDING)
    BE->>DB: Xóa Giỏ hàng
    BE-->>FE: 200 OK (Mã đơn hàng)
    FE-->>User: Hiển thị Đặt hàng thành công
```

### Vòng đời của Đơn hàng (Order Lifecycle)
```mermaid
stateDiagram-v2
    [*] --> PENDING: Đặt hàng thành công
    PENDING --> CONFIRMED: Admin Duyệt đơn
    PENDING --> CANCELLED: Khách/Admin Hủy
    CONFIRMED --> SHIPPING: Bắt đầu giao hàng
    SHIPPING --> DELIVERED: Đã giao tới khách
    DELIVERED --> COMPLETED: Khách xác nhận
    DELIVERED --> RETURNED: Khách hoàn trả
```

---

## 3. Luồng Quản Trị Hệ Thống (Admin Flow)

Dành cho Admin hoặc Nhân viên (Staff) quản lý dữ liệu.

### Sơ đồ Quản lý Khách hàng / Đơn hàng
```mermaid
sequenceDiagram
    actor Admin as Quản trị viên
    participant FE as Admin Dashboard (VueJS)
    participant BE as Backend API (Spring Boot)
    participant DB as Database

    Admin->>FE: Truy cập Trang Quản lý Đơn hàng
    FE->>BE: GET /api/admin/orders (Kèm Token Admin)
    BE->>BE: Xác thực & Phân quyền (Role = ADMIN/STAFF)
    BE->>DB: Fetch danh sách Order
    DB-->>BE: List Orders
    BE-->>FE: 200 OK
    FE-->>Admin: Hiển thị Bảng dữ liệu

    Admin->>FE: Bấm "Xác nhận Đơn" (Cập nhật trạng thái)
    FE->>BE: PUT /api/admin/orders/{id}/status {status: CONFIRMED}
    BE->>DB: Update trạng thái = CONFIRMED
    DB-->>BE: Success
    BE-->>FE: 200 OK
    FE-->>Admin: Thông báo thành công & Tải lại bảng
```

> [!TIP]
> Các API quản trị được bảo vệ bằng `@PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")`. Nếu user thông thường cố gắng gọi các API này, hệ thống sẽ trả về mã lỗi `403 Forbidden`.
