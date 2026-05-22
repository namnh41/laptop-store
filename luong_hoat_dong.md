# Kịch Bản & Luồng Hoạt Động (Dành Cho Thuyết Trình)

Tài liệu này trình bày chi tiết luồng xử lý của 6 chức năng cốt lõi trong hệ thống **LaptopStore**. Các sơ đồ tuần tự (Sequence Diagram) dưới đây được thiết kế tối ưu để đưa lên Slide thuyết trình bảo vệ đồ án.

---

## 1. Luồng Đăng ký (Register)

Luồng này mô tả cách một khách hàng mới tạo tài khoản trên hệ thống. Mật khẩu được mã hóa một chiều để đảm bảo bảo mật.

```mermaid
sequenceDiagram
    actor User as Khách hàng
    participant FE as Frontend (VueJS)
    participant BE as Backend (Spring Boot)
    participant DB as Database (MySQL)

    User->>FE: Nhập Tên, Email, Mật khẩu
    FE->>FE: Validate form (định dạng email, độ dài pass)
    FE->>BE: POST /api/auth/register {fullName, email, password}
    
    BE->>DB: Kiểm tra Email đã tồn tại chưa?
    alt Email đã tồn tại
        DB-->>BE: True
        BE-->>FE: 400 Bad Request (Email đã được sử dụng)
        FE-->>User: Hiển thị thông báo lỗi
    else Hợp lệ
        BE->>BE: Mã hóa mật khẩu (BCrypt)
        BE->>DB: Lưu User mới vào bảng `users`
        DB-->>BE: Success
        BE->>BE: Generate JWT Access & Refresh Token
        BE-->>FE: 200 OK (Kèm Token)
        FE->>FE: Lưu Token vào Pinia Store
        FE-->>User: Chuyển hướng sang Trang chủ
    end
```

---

## 2. Luồng Đăng nhập (Login)

Đăng nhập sử dụng cơ chế bảo mật không trạng thái (Stateless) với JSON Web Token (JWT).

```mermaid
sequenceDiagram
    actor User as Người dùng
    participant FE as Frontend
    participant BE as Backend
    participant DB as Database

    User->>FE: Nhập Email & Mật khẩu
    FE->>BE: POST /api/auth/login
    
    BE->>DB: Tìm User theo Email
    DB-->>BE: Trả về thông tin User (kèm Mật khẩu đã mã hóa)
    
    BE->>BE: So sánh Mật khẩu nhập vào với DB (BCrypt.matches)
    
    alt Sai mật khẩu / Email
        BE-->>FE: 401 Unauthorized
        FE-->>User: Báo lỗi đăng nhập
    else Thành công
        BE->>BE: Tạo Access Token (15 phút) & Refresh Token (30 ngày)
        BE->>DB: Lưu Refresh Token vào bảng `refresh_tokens`
        BE-->>FE: 200 OK {accessToken, refreshToken, user}
        FE->>FE: Lưu Token vào LocalStorage
        FE-->>User: Chuyển hướng theo Role (Admin -> Dashboard, User -> Home)
    end
```

---

## 3. Luồng Đăng xuất (Logout)

Đăng xuất không chỉ xóa Token ở client mà còn vô hiệu hóa Refresh Token ở server.

```mermaid
sequenceDiagram
    actor User as Người dùng
    participant FE as Frontend
    participant BE as Backend
    participant DB as Database

    User->>FE: Bấm "Đăng xuất"
    FE->>BE: POST /api/auth/logout {refreshToken}
    
    BE->>DB: Xóa hoặc đánh dấu Refresh Token là vô hiệu hóa
    DB-->>BE: Xóa thành công
    BE-->>FE: 200 OK
    
    FE->>FE: Xóa Token khỏi LocalStorage & Pinia Store
    FE-->>User: Chuyển hướng về trang Đăng nhập
```

---

## 4. Luồng Đổi mật khẩu (Change Password)

Tính năng này yêu cầu người dùng phải đang đăng nhập.

```mermaid
sequenceDiagram
    actor User as Người dùng
    participant FE as Frontend
    participant BE as Backend
    participant DB as Database

    User->>FE: Nhập Mật khẩu cũ & Mật khẩu mới
    FE->>BE: PUT /api/users/me/password (Header: Bearer {Token})
    
    BE->>BE: JwtFilter xác thực Token -> Lấy User ID
    BE->>DB: Tìm User theo ID
    DB-->>BE: Thông tin User
    
    BE->>BE: So sánh Mật khẩu cũ với DB
    alt Không khớp
        BE-->>FE: 400 Bad Request
        FE-->>User: Báo lỗi mật khẩu cũ không đúng
    else Khớp
        BE->>BE: Mã hóa Mật khẩu mới (BCrypt)
        BE->>DB: Cập nhật Mật khẩu vào DB
        BE-->>FE: 200 OK
        FE-->>User: Báo đổi mật khẩu thành công
    end
```

---

## 5. Luồng Quản lý Khách hàng (Admin)

Chức năng dành cho Quản trị viên (Admin) để xem, phân quyền hoặc xóa tài khoản khách hàng.

```mermaid
sequenceDiagram
    actor Admin as Quản trị viên
    participant FE as Admin Dashboard
    participant BE as Backend API
    participant DB as Database

    Admin->>FE: Truy cập Trang Quản lý Khách hàng
    FE->>BE: GET /api/users (Header: Bearer {Admin Token})
    
    BE->>BE: JwtFilter -> Xác thực Token
    BE->>BE: Spring Security kiểm tra Quyền -> hasRole('ADMIN')
    
    alt Quyền bị từ chối
        BE-->>FE: 403 Forbidden
        FE-->>Admin: Hiển thị "Không có quyền"
    else Hợp lệ
        BE->>DB: Fetch danh sách Users (Phân trang & Tìm kiếm)
        DB-->>BE: Dữ liệu
        BE-->>FE: 200 OK (Danh sách Users)
        FE-->>Admin: Hiển thị lên bảng dữ liệu (Table)
    end
```

---

## 6. Luồng Quản lý Hóa đơn (Admin/Staff)

Quản trị viên hoặc Nhân viên duyệt đơn, chuyển trạng thái giao hàng từ hệ thống.

```mermaid
sequenceDiagram
    actor Admin as Quản trị viên
    participant FE as Admin Dashboard
    participant BE as Backend API
    participant DB as Database

    Admin->>FE: Xem danh sách Hóa đơn
    FE->>BE: GET /api/admin/orders
    BE->>DB: Lấy danh sách Orders
    DB-->>BE: Data
    BE-->>FE: 200 OK
    FE-->>Admin: Hiển thị bảng Hóa đơn

    Admin->>FE: Bấm duyệt đơn (Chuyển "Đang giao")
    FE->>BE: PATCH /api/orders/{id}/status {status: "SHIPPING"}
    
    BE->>DB: Cập nhật status = SHIPPING
    
    alt Có lỗi (VD: Đã hủy)
        BE-->>FE: 400 Bad Request
        FE-->>Admin: Báo lỗi "Không thể duyệt đơn đã hủy"
    else Thành công
        DB-->>BE: Success
        BE-->>FE: 200 OK
        FE-->>Admin: Cập nhật UI (Đổi màu trạng thái sang Đang giao)
    end
```
