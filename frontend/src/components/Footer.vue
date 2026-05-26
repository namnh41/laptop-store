<!-- src/components/Footer.vue -->
<template>
    <footer class="brix-footer mt-5">
        <div class="container py-5">
            <div class="row g-4">

                <!-- Col 1: Thương hiệu -->
                <div class="col-lg-3 col-md-6">
                    <div class="footer-logo mb-3">
                        <img src="/logo.svg" alt="BRIX" style="height: 36px; filter: brightness(0) invert(1)">
                    </div>
                    <p class="footer-desc">
                        Chuyên cung cấp laptop chính hãng với giá tốt nhất thị trường.
                        Cam kết 100% hàng xịn, bảo hành toàn quốc.
                    </p>
                    <div class="footer-contact mt-3">
                        <div class="d-flex align-items-center gap-2 mb-2">
                            <span class="footer-icon">📞</span>
                            <span>1800 6789 (Miễn phí)</span>
                        </div>
                        <div class="d-flex align-items-center gap-2 mb-2">
                            <span class="footer-icon">📧</span>
                            <span>support@brix.vn</span>
                        </div>
                        <div class="d-flex align-items-center gap-2">
                            <span class="footer-icon">📍</span>
                            <span>123 Giải Phóng, Đống Đa, Hà Nội</span>
                        </div>
                    </div>
                </div>

                <!-- Col 2: Sản phẩm -->
                <div class="col-lg-2 col-md-6">
                    <h6 class="footer-heading">Sản phẩm</h6>
                    <ul class="footer-links">
                        <li><RouterLink to="/laptops?categoryId=1">Laptop Gaming</RouterLink></li>
                        <li><RouterLink to="/laptops?categoryId=2">Laptop Văn Phòng</RouterLink></li>
                        <li><RouterLink to="/laptops?categoryId=3">Đồ Họa - Kỹ Thuật</RouterLink></li>
                        <li><RouterLink to="/laptops?categoryId=4">Học Sinh - Sinh Viên</RouterLink></li>
                        <li><RouterLink to="/laptops?categoryId=5">Ultrabook</RouterLink></li>
                        <li><RouterLink to="/laptops">Tất cả sản phẩm</RouterLink></li>
                    </ul>
                </div>

                <!-- Col 3: Thương hiệu -->
                <div class="col-lg-2 col-md-6">
                    <h6 class="footer-heading">Thương hiệu</h6>
                    <ul class="footer-links">
                        <li><RouterLink to="/laptops?keyword=Dell">Dell</RouterLink></li>
                        <li><RouterLink to="/laptops?keyword=Apple">Apple (MacBook)</RouterLink></li>
                        <li><RouterLink to="/laptops?keyword=Asus">Asus</RouterLink></li>
                        <li><RouterLink to="/laptops?keyword=HP">HP</RouterLink></li>
                        <li><RouterLink to="/laptops?keyword=Lenovo">Lenovo</RouterLink></li>
                        <li><RouterLink to="/laptops?keyword=Acer">Acer</RouterLink></li>
                    </ul>
                </div>

                <!-- Col 4: Chính sách -->
                <div class="col-lg-2 col-md-6">
                    <h6 class="footer-heading">Chính sách</h6>
                    <ul class="footer-links">
                        <li><a href="#">Chính sách bảo hành</a></li>
                        <li><a href="#">Chính sách đổi trả</a></li>
                        <li><a href="#">Chính sách vận chuyển</a></li>
                        <li><a href="#">Chính sách bảo mật</a></li>
                        <li><a href="#">Điều khoản sử dụng</a></li>
                    </ul>
                </div>

                <!-- Col 5: Hỗ trợ + Thanh toán -->
                <div class="col-lg-3 col-md-6">
                    <h6 class="footer-heading">Phương thức thanh toán</h6>
                    <div class="payment-icons mb-4">
                        <div class="payment-badge">VNPay</div>
                        <div class="payment-badge">Visa</div>
                        <div class="payment-badge">Mastercard</div>
                        <div class="payment-badge">JCB</div>
                        <div class="payment-badge">COD</div>
                        <div class="payment-badge">Momo</div>
                    </div>

                    <h6 class="footer-heading">Hỗ trợ</h6>
                    <ul class="footer-links">
                        <li><a href="#">Hướng dẫn mua hàng</a></li>
                        <li><a href="#">Tra cứu đơn hàng</a></li>
                        <li><a href="#">Hỗ trợ kỹ thuật</a></li>
                    </ul>
                </div>
            </div>
        </div>

        <!-- Bottom bar -->
        <div class="footer-bottom">
            <div class="container">
                <div class="d-flex flex-wrap align-items-center justify-content-between gap-3 py-3">
                    <p class="mb-0 footer-copyright">
                        © 2026 BRIX Laptop Store. All rights reserved.
                    </p>
                    <div class="d-flex align-items-center gap-3">
                        <div class="boct-badge" title="Đã đăng ký Bộ Công Thương">
                            <span class="boct-text">Đã thông báo<br>Bộ Công Thương</span>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </footer>
</template>

<style scoped>
.brix-footer {
    background: #0f172a;
    color: #94a3b8;
    border-top: 1px solid #1e293b;
}

.footer-heading {
    color: #e2e8f0;
    font-size: 13px;
    font-weight: 700;
    text-transform: uppercase;
    letter-spacing: 0.06em;
    margin-bottom: 14px;
}

.footer-desc {
    font-size: 13px;
    line-height: 1.7;
    color: #64748b;
}

.footer-contact span {
    font-size: 13px;
}

.footer-icon {
    font-size: 14px;
    width: 20px;
    text-align: center;
    flex-shrink: 0;
}

.footer-links {
    list-style: none;
    padding: 0;
    margin: 0;
}

.footer-links li {
    margin-bottom: 8px;
}

.footer-links a {
    color: #64748b;
    text-decoration: none;
    font-size: 13px;
    transition: color 0.15s;
}

.footer-links a:hover {
    color: #60a5fa;
}

.payment-icons {
    display: flex;
    flex-wrap: wrap;
    gap: 6px;
}

.payment-badge {
    background: #1e293b;
    border: 1px solid #334155;
    border-radius: 6px;
    padding: 4px 10px;
    font-size: 11px;
    font-weight: 600;
    color: #94a3b8;
}

.footer-bottom {
    border-top: 1px solid #1e293b;
    background: #080e1a;
}

.footer-copyright {
    font-size: 12px;
    color: #475569;
}

.boct-badge {
    border: 1px solid #334155;
    border-radius: 8px;
    padding: 6px 12px;
    background: #1e293b;
}

.boct-text {
    font-size: 10px;
    color: #64748b;
    text-align: center;
    line-height: 1.4;
    display: block;
}
</style>
