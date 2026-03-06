<!-- src/components/Footer.vue -->
<template>
    <footer class="bg-dark text-light mt-5 py-4">
        <div class="container">
            <div class="row">
                <div class="col-md-4 mb-3">
                    <h5 class="fw-bold text-white">🖥️ Brix</h5>
                    <p class="text-light opacity-75 small">Chuyên cung cấp laptop chính hãng, giá tốt nhất thị trường.
                    </p>
                </div>
                <div class="col-md-4 mb-3">
                    <h6 class="fw-bold text-white">Danh mục</h6>
                    <ul class="list-unstyled small">
                        <li>
                            <RouterLink class="text-light opacity-75 text-decoration-none" to="/laptops?categoryId=1">
                                Laptop Gaming</RouterLink>
                        </li>
                        <li>
                            <RouterLink class="text-light opacity-75 text-decoration-none" to="/laptops?categoryId=2">
                                Laptop Văn Phòng</RouterLink>
                        </li>
                        <li>
                            <RouterLink class="text-light opacity-75 text-decoration-none" to="/laptops?categoryId=3">
                                Laptop Đồ Họa</RouterLink>
                        </li>
                    </ul>
                </div>
                <div class="col-md-4 mb-3">
                    <h6 class="fw-bold text-white">Liên hệ</h6>
                    <ul class="list-unstyled small text-light opacity-75">
                        <li>📞 0912 345 678</li>
                        <li>📧 support@laptopBrix.vn</li>
                        <li>📍 Hà Nội, Việt Nam</li>
                    </ul>
                </div>
            </div>
            <hr class="border-secondary">
            <p class="text-center text-light opacity-50 small mb-0">
                © 2026 LaptopStore. All rights reserved.
            </p>
        </div>
    </footer>
</template>