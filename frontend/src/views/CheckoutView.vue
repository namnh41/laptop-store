<!-- src/views/CheckoutView.vue -->
<template>
    <div class="container py-4">
        <h3 class="fw-bold mb-4">📦 Đặt hàng</h3>

        <!-- Không có sản phẩm -->
        <div v-if="!checkoutItems.length" class="text-center py-5">
            <div class="fs-1">🛒</div>
            <h5>Không có sản phẩm nào</h5>
            <RouterLink to="/laptops" class="btn btn-primary mt-2">Tiếp tục mua sắm</RouterLink>
        </div>

        <div v-else class="row g-4">

            <!-- Form thông tin giao hàng -->
            <div class="col-lg-7">

                <!-- Thông tin người nhận -->
                <div class="card border-0 shadow-sm p-4 mb-3">
                    <h5 class="fw-bold mb-3">📍 Thông tin giao hàng</h5>

                    <!-- ===== ĐỊA CHỈ ĐÃ LƯU (logged-in) ===== -->
                    <div v-if="authStore.isLoggedIn" class="mb-3">
                        <div class="d-flex justify-content-between align-items-center mb-2">
                            <span class="small fw-semibold text-secondary">📋 Địa chỉ đã lưu</span>
                            <button class="btn btn-link btn-sm p-0 text-primary text-decoration-none small"
                                @click="showAddrPanel = !showAddrPanel">
                                {{ showAddrPanel ? 'Thu gọn ▴' : (addresses.length ? `${addresses.length} địa chỉ ▾` :
                                '+ Thêm địa chỉ ▾') }}
                            </button>
                        </div>

                        <!-- Panel quản lý địa chỉ -->
                        <div v-if="showAddrPanel" class="addr-panel mb-3">

                            <!-- Danh sách địa chỉ -->
                            <div v-for="addr in addresses" :key="addr.id" class="addr-card"
                                :class="{ 'addr-selected': selectedAddrId === addr.id }" @click="applyAddress(addr)">
                                <div class="d-flex justify-content-between align-items-start gap-2">
                                    <div class="flex-grow-1 min-w-0">
                                        <div class="fw-semibold small">{{ addr.fullName }} · {{ addr.phone }}</div>
                                        <div class="text-muted" style="font-size:0.8rem">
                                            {{ addr.address }}, {{ addr.ward }}, {{ addr.district }}, {{ addr.province
                                            }}
                                        </div>
                                        <span v-if="addr.isDefault" class="badge bg-primary mt-1"
                                            style="font-size:0.62rem">Mặc định</span>
                                    </div>
                                    <div class="d-flex gap-1 flex-shrink-0" @click.stop>
                                        <button class="btn btn-outline-secondary btn-sm addr-action-btn"
                                            @click="startEditAddr(addr)">Sửa</button>
                                        <button v-if="!addr.isDefault"
                                            class="btn btn-outline-primary btn-sm addr-action-btn"
                                            @click="setDefaultAddr(addr.id)">Mặc định</button>
                                        <button class="btn btn-outline-danger btn-sm addr-action-btn"
                                            @click="deleteAddr(addr.id)">Xóa</button>
                                    </div>
                                </div>
                            </div>

                            <button class="btn btn-outline-primary btn-sm w-100 mt-2" @click="startAddAddr">+ Thêm địa
                                chỉ mới</button>
                        </div>

                        <!-- Hiển thị địa chỉ đang được chọn -->
                        <div v-if="selectedAddrId && !showAddrPanel" class="addr-selected-preview mb-3">
                            <div class="d-flex justify-content-between align-items-center">
                                <div>
                                    <span class="fw-semibold small">{{ form.recipientName }}</span>
                                    <span class="text-muted small ms-2">{{ form.recipientPhone }}</span>
                                    <div class="text-muted small">{{ form.province }}, {{ form.district }}, {{ form.ward
                                        }}</div>
                                </div>
                                <button class="btn btn-link btn-sm p-0 text-primary small"
                                    @click="showAddrPanel = true">Thay đổi</button>
                            </div>
                        </div>
                    </div>

                    <div class="mb-3">
                        <label class="form-label fw-bold">Họ tên người nhận *</label>
                        <input v-model="form.recipientName" type="text" class="form-control"
                            :class="{ 'is-invalid': errors.recipientName }" placeholder="Nguyễn Văn A">
                        <div class="invalid-feedback">{{ errors.recipientName }}</div>
                    </div>

                    <div class="mb-3">
                        <label class="form-label fw-bold">Số điện thoại *</label>
                        <input v-model="form.recipientPhone" type="tel" class="form-control"
                            :class="{ 'is-invalid': errors.recipientPhone }" placeholder="0912 345 678" maxlength="10"
                            @input="form.recipientPhone = form.recipientPhone.replace(/\D/g, '')">
                        <div class="invalid-feedback">{{ errors.recipientPhone }}</div>
                    </div>

                    <div class="row g-2 mb-3">
                        <div class="col-md-4">
                            <label class="form-label fw-bold">Tỉnh/Thành phố *</label>
                            <select v-model="provinceCode" class="form-select"
                                :class="{ 'is-invalid': errors.province }" @change="onProvinceChange">
                                <option value="">-- Chọn tỉnh/thành --</option>
                                <option v-for="p in provinces" :key="p.Id" :value="p.Id">{{ p.Name }}</option>
                            </select>
                            <div class="invalid-feedback">{{ errors.province }}</div>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label fw-bold">Quận/Huyện *</label>
                            <select v-model="districtCode" class="form-select"
                                :class="{ 'is-invalid': errors.district }" @change="onDistrictChange"
                                :disabled="!districts.length">
                                <option value="">-- Chọn quận/huyện --</option>
                                <option v-for="d in districts" :key="d.Id" :value="d.Id">{{ d.Name }}</option>
                            </select>
                            <div class="invalid-feedback">{{ errors.district }}</div>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label fw-bold">Phường/Xã *</label>
                            <select v-model="wardCode" class="form-select" :class="{ 'is-invalid': errors.ward }"
                                @change="onWardChange" :disabled="!wards.length">
                                <option value="">-- Chọn phường/xã --</option>
                                <option v-for="w in wards" :key="w.Id" :value="w.Id">{{ w.Name }}</option>
                            </select>
                            <div class="invalid-feedback">{{ errors.ward }}</div>
                        </div>
                    </div>

                    <div class="mb-3">
                        <label class="form-label fw-bold">Địa chỉ cụ thể *</label>
                        <input v-model="form.address" type="text" class="form-control"
                            :class="{ 'is-invalid': errors.address }" placeholder="123 Nguyễn Trãi">
                        <div class="invalid-feedback">{{ errors.address }}</div>
                    </div>

                    <div class="mb-0">
                        <label class="form-label fw-bold">Ghi chú</label>
                        <textarea v-model="form.note" class="form-control" rows="2"
                            placeholder="Giao giờ hành chính, gọi trước khi giao..."></textarea>
                    </div>
                </div>

                <!-- Hình thức vận chuyển -->
                <div class="card border-0 shadow-sm p-4 mb-3">
                    <h5 class="fw-bold mb-3">🚚 Hình thức vận chuyển</h5>
                    <div class="row g-2">
                        <div class="col-6">
                            <div class="form-check border rounded p-3"
                                :class="{ 'border-primary bg-primary bg-opacity-10': shippingMethod === 'STANDARD' }"
                                @click="shippingMethod = 'STANDARD'" style="cursor:pointer">
                                <input class="form-check-input" type="radio" value="STANDARD" v-model="shippingMethod">
                                <label class="form-check-label fw-bold" style="cursor:pointer">
                                    📦 Giao tiêu chuẩn
                                </label>
                                <p class="text-muted small mb-0 mt-1">50.000₫ · 3 ngày</p>
                            </div>
                        </div>
                        <div class="col-6">
                            <div class="form-check border rounded p-3" :class="{
                                'border-primary bg-primary bg-opacity-10': shippingMethod === 'EXPRESS',
                                'opacity-50': !isHanoi
                            }" @click="isHanoi && (shippingMethod = 'EXPRESS')"
                                :style="isHanoi ? 'cursor:pointer' : 'cursor:not-allowed'">
                                <input class="form-check-input" type="radio" value="EXPRESS" v-model="shippingMethod"
                                    :disabled="!isHanoi">
                                <label class="form-check-label fw-bold"
                                    :style="isHanoi ? 'cursor:pointer' : 'cursor:not-allowed'">
                                    ⚡ Giao hỏa tốc
                                </label>
                                <p class="text-muted small mb-0 mt-1">
                                    100.000₫ · 2 giờ
                                    <span v-if="!isHanoi" class="text-danger d-block" style="font-size:0.7rem">Chỉ áp
                                        dụng tại Hà Nội</span>
                                </p>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Phương thức thanh toán -->
                <div class="card border-0 shadow-sm p-4">
                    <h5 class="fw-bold mb-3">💳 Phương thức thanh toán</h5>
                    <div class="row g-2">
                        <div v-for="method in paymentMethods" :key="method.value" class="col-6">
                            <div class="form-check border rounded p-3 cursor-pointer"
                                :class="{ 'border-primary bg-primary bg-opacity-10': form.paymentMethod === method.value }"
                                @click="form.paymentMethod = method.value" style="cursor: pointer">
                                <input class="form-check-input" type="radio" :value="method.value"
                                    v-model="form.paymentMethod">
                                <label class="form-check-label fw-bold" style="cursor: pointer">
                                    {{ method.icon }} {{ method.label }}
                                </label>
                                <p class="text-muted small mb-0 mt-1">{{ method.desc }}</p>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Tóm tắt đơn hàng -->
            <div class="col-lg-5">
                <div class="card border-0 shadow-sm p-4 sticky-top" style="top: 70px">
                    <h5 class="fw-bold mb-3">🧾 Đơn hàng của bạn</h5>

                    <!-- Badge mua ngay
                    <div v-if="isBuyNow" class="badge bg-danger mb-3">⚡ Mua ngay</div> -->

                    <!-- Danh sách sản phẩm -->
                    <div v-for="item in checkoutItems" :key="item.variantId" class="mb-3 pb-2 border-bottom">
                        <div class="d-flex gap-3">
                            <img :src="item.thumbnail || '/placeholder.jpg'" class="rounded"
                                style="width:60px; height:50px; object-fit:cover; flex-shrink:0">
                            <div class="flex-grow-1">
                                <p class="mb-0 fw-bold small">{{ item.laptopName }}</p>
                                <p class="text-muted mb-0" style="font-size: 0.75rem">{{ item.variantInfo }}</p>
                                <p class="mb-0 small">{{ formatPrice(item.unitPrice) }} × {{ item.quantity }}</p>
                            </div>
                            <span class="fw-bold text-danger small">{{ formatPrice(item.subtotal) }}</span>
                        </div>
                        <!-- Gói bảo hành -->
                        <div class="mt-2 ms-1">
                            <span class="text-muted" style="font-size:0.72rem">🛡️ Bảo hành:</span>
                            <div class="btn-group btn-group-sm ms-1" role="group">
                                <button v-for="opt in [
                                    { months: 6, label: '6 tháng' },
                                    { months: 12, label: '12 tháng' },
                                    { months: 24, label: '24 tháng' }
                                ]" :key="opt.months" class="btn"
                                    :class="getWarrantyMonths(item.variantId) === opt.months ? 'btn-primary' : 'btn-outline-secondary'"
                                    style="font-size:0.78rem; padding:5px 12px"
                                    @click="setWarranty(item.variantId, opt.months)">
                                    {{ opt.label }}
                                </button>
                            </div>
                        </div>
                    </div>

                    <hr>

                    <!-- Mã giảm giá -->
                    <div class="mb-3">

                        <!-- Đang áp dụng -->
                        <div v-if="couponResult"
                            class="d-flex align-items-center justify-content-between px-3 py-2 rounded border border-success bg-success bg-opacity-10">
                            <div class="small">
                                <span class="me-1">🏷️</span>
                                <span class="badge bg-success me-1">{{ appliedCouponCode }}</span>
                                <span class="text-success fw-bold">Tiết kiệm {{ formatPrice(discountAmount) }}</span>
                            </div>
                            <button class="btn btn-sm btn-link text-danger p-0 text-decoration-none fw-bold"
                                @click="removeCoupon">✕</button>
                        </div>

                        <!-- Chưa áp dụng -->
                        <div v-else>
                            <!-- Thanh toggle -->
                            <div class="d-flex align-items-center justify-content-between px-3 py-2 border rounded"
                                :class="showCouponList ? 'rounded-bottom-0 border-primary' : ''"
                                style="cursor:pointer;user-select:none" @click="showCouponList = !showCouponList">
                                <div class="small">
                                    <span class="me-1">🏷️</span>
                                    <span v-if="bestCouponCode && !showCouponList" class="text-primary">
                                        Đề xuất: <strong>{{ bestCouponCode }}</strong>
                                        · tiết kiệm <strong>{{ formatPrice(calcEstimatedDiscount(bestCouponEntry))
                                            }}</strong>
                                    </span>
                                    <span v-else class="text-muted">Chọn hoặc nhập mã giảm giá</span>
                                </div>
                                <span class="text-muted small">{{ showCouponList ? '▴' : '▾' }}</span>
                            </div>

                            <!-- Panel xổ xuống -->
                            <div v-if="showCouponList" class="border border-top-0 border-primary rounded-bottom p-2"
                                style="margin-top:-1px">

                                <!-- Input nhập mã -->
                                <div class="input-group input-group-sm mb-2">
                                    <input v-model="couponInput" type="text" class="form-control"
                                        placeholder="Nhập mã giảm giá..." @keydown.enter="validateCoupon"
                                        style="text-transform:uppercase" autofocus>
                                    <button class="btn btn-primary" @click="validateCoupon"
                                        :disabled="couponLoading || !couponInput.trim()">
                                        <span v-if="couponLoading" class="spinner-border spinner-border-sm"
                                            style="width:12px;height:12px"></span>
                                        <span v-else>Áp dụng</span>
                                    </button>
                                </div>
                                <div v-if="couponError" class="text-danger small mb-2">{{ couponError }}</div>

                                <!-- Danh sách mã của user -->
                                <div v-if="authStore.isLoggedIn && myCoupons.length">
                                    <p class="small text-muted mb-1 fw-bold">Mã của bạn ({{ myCoupons.length }}):</p>
                                    <div style="max-height:200px;overflow-y:auto" class="d-flex flex-column gap-1">
                                        <div v-for="uc in sortedCoupons" :key="uc.id" class="border rounded px-2 py-2"
                                            :class="isCouponApplicable(uc) ? 'border-secondary-subtle' : 'border-secondary-subtle bg-light opacity-60'">
                                            <div class="d-flex align-items-center justify-content-between gap-2">
                                                <div class="flex-grow-1 min-w-0">
                                                    <!-- Dòng 1: code + badge + giảm -->
                                                    <div class="d-flex align-items-center gap-1 flex-wrap mb-1">
                                                        <span class="badge bg-primary" style="font-size:.67rem">{{
                                                            uc.code }}</span>
                                                        <span v-if="uc.code === bestCouponCode"
                                                            class="badge bg-warning text-dark"
                                                            style="font-size:.62rem">⭐ Tốt nhất</span>
                                                        <span class="fw-bold text-danger" style="font-size:.72rem">
                                                            {{ uc.discountType === 'PERCENT'
                                                                ? `-${uc.discountValue}%`
                                                                : `-${formatPrice(uc.discountValue)}` }}
                                                            <span v-if="uc.discountType === 'PERCENT' && uc.maxDiscount"
                                                                class="fw-normal text-muted">
                                                                (tối đa {{ formatPrice(uc.maxDiscount) }})
                                                            </span>
                                                        </span>
                                                    </div>
                                                    <!-- Dòng 2: mô tả + điều kiện -->
                                                    <div class="text-muted" style="font-size:.68rem">
                                                        <span class="text-truncate d-inline-block"
                                                            style="max-width:180px;vertical-align:bottom">{{
                                                                uc.description }}</span>
                                                        <span v-if="uc.minOrderAmount"> · Tối thiểu {{
                                                            formatPrice(uc.minOrderAmount) }}</span>
                                                        <span v-if="uc.endDate"> · HSD {{ formatDateShort(uc.endDate)
                                                            }}</span>
                                                    </div>
                                                </div>
                                                <!-- Nút chọn hoặc trạng thái -->
                                                <div class="flex-shrink-0">
                                                    <button v-if="isCouponApplicable(uc)"
                                                        class="btn btn-sm btn-outline-primary py-0 px-2"
                                                        style="font-size:.72rem;white-space:nowrap"
                                                        @click.stop="selectMyCoupon(uc.code)">
                                                        Chọn
                                                    </button>
                                                    <span v-else class="text-secondary"
                                                        style="font-size:.67rem;white-space:nowrap">
                                                        Không đủ điều kiện
                                                    </span>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                </div>

                            </div>
                        </div>
                    </div>

                    <div class="d-flex justify-content-between mb-2">
                        <span class="text-muted">Tạm tính</span>
                        <span>{{ formatPrice(checkoutTotal) }}</span>
                    </div>
                    <div v-if="warrantyTotal > 0" class="d-flex justify-content-between mb-2">
                        <span class="text-muted">Phí bảo hành</span>
                        <span class="text-primary">{{ formatPrice(warrantyTotal) }}</span>
                    </div>
                    <div class="d-flex justify-content-between mb-2">
                        <span class="text-muted">Phí vận chuyển
                            <small class="text-secondary">({{ shippingMethod === 'EXPRESS' ? 'Hỏa tốc' : 'Tiêu chuẩn'
                                }})</small>
                        </span>
                        <span>{{ formatPrice(shippingFee) }}</span>
                    </div>
                    <div v-if="discountAmount > 0" class="d-flex justify-content-between mb-2 text-success">
                        <span>Giảm giá ({{ appliedCouponCode }})</span>
                        <span>-{{ formatPrice(discountAmount) }}</span>
                    </div>
                    <hr>
                    <div class="d-flex justify-content-between mb-4">
                        <span class="fw-bold fs-5">Tổng cộng</span>
                        <span class="fw-bold fs-5 text-danger">{{ formatPrice(finalTotal) }}</span>
                    </div>

                    <!-- Lỗi -->
                    <div v-if="orderError" class="alert alert-danger py-2 small">
                        {{ orderError }}
                    </div>

                    <!-- Nút đặt hàng -->
                    <button class="btn btn-primary w-100 btn-lg" @click="submitOrder" :disabled="submitting">
                        <span v-if="submitting" class="spinner-border spinner-border-sm me-2"></span>
                        {{ submitting ? 'Đang xử lý...'
                            : form.paymentMethod === 'VNPAY'
                                ? '💳 Thanh toán VNPay'
                                : '✅ Xác nhận đặt hàng' }}
                    </button>

                    <RouterLink v-if="isBuyNow" to="/laptops" class="btn btn-outline-secondary w-100 mt-2">
                        ← Tiếp tục mua sắm
                    </RouterLink>
                    <RouterLink v-else to="/cart" class="btn btn-outline-secondary w-100 mt-2">
                        ← Quay lại giỏ hàng
                    </RouterLink>
                </div>
            </div>
        </div>

        <!-- Banner đơn VNPay chưa thanh toán -->
        <div v-if="pendingVnpayOrder" class="alert mb-4"
            :class="pendingCountdown <= 0 ? 'alert-secondary' : 'alert-warning'">
            <div class="d-flex align-items-center justify-content-between flex-wrap gap-2">
                <div>
                    <strong>⚠️ Bạn có đơn hàng #{{ pendingVnpayOrder.orderCode }} chưa thanh toán</strong>
                    <div class="small text-muted mt-1">
                        Tạo lúc {{ formatDate(pendingVnpayOrder.createdAt) }} &nbsp;·&nbsp;
                        <span v-if="pendingCountdown > 0" class="fw-bold text-danger">
                            ⏱ Còn {{ formatCountdown(pendingCountdown) }}
                        </span>
                        <span v-else class="fw-bold text-secondary">Đã hết thời hạn thanh toán</span>
                    </div>
                </div>
                <div class="d-flex gap-2">
                    <button class="btn btn-sm btn-primary" @click="retryVnpay"
                        :disabled="submitting || pendingCountdown <= 0">
                        💳 Thanh toán lại
                    </button>
                    <button class="btn btn-sm btn-outline-danger" @click="cancelPendingVnpay">
                        Hủy đơn
                    </button>
                </div>
            </div>
        </div>

        <!-- Modal đặt hàng thành công -->
        <div v-if="successOrder" class="modal d-block" style="background: rgba(0,0,0,0.5)">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content border-0 shadow">
                    <div class="modal-body text-center p-5">
                        <div class="fs-1 mb-3">🎉</div>
                        <h4 class="fw-bold text-success">Đặt hàng thành công!</h4>
                        <p class="text-muted">Mã đơn hàng của bạn:</p>
                        <h5 class="fw-bold text-primary">{{ successOrder.orderCode }}</h5>
                        <p class="text-muted small mt-2">
                            Chúng tôi sẽ liên hệ xác nhận đơn hàng trong thời gian sớm nhất.
                        </p>
                        <div class="d-flex gap-2 justify-content-center mt-3">
                            <RouterLink to="/orders" class="btn btn-primary">
                                Xem đơn hàng
                            </RouterLink>
                            <RouterLink to="/" class="btn btn-outline-secondary">
                                Về trang chủ
                            </RouterLink>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- ===== MODAL THÊM/SỬA ĐỊA CHỈ ===== -->
    <div class="modal fade" id="addrModal" tabindex="-1" ref="addrModalRef">
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title fw-bold">
                        {{ addrFormMode === 'add' ? '✚ Thêm địa chỉ mới' : '✎ Sửa địa chỉ' }}
                    </h5>
                    <button type="button" class="btn-close" @click="cancelAddrForm"></button>
                </div>
                <div class="modal-body">
                    <div class="row g-3">
                        <div class="col-6">
                            <label class="form-label fw-semibold small">Họ tên *</label>
                            <input v-model="addrForm.fullName" type="text" class="form-control"
                                placeholder="Họ tên người nhận">
                        </div>
                        <div class="col-6">
                            <label class="form-label fw-semibold small">Số điện thoại *</label>
                            <input v-model="addrForm.phone" type="text" class="form-control" placeholder="0xxxxxxxxx"
                                maxlength="10" @input="addrForm.phone = addrForm.phone.replace(/\D/g, '')">
                        </div>
                        <div class="col-12">
                            <label class="form-label fw-semibold small">Tỉnh/Thành phố *</label>
                            <select v-model="addrProvinceCode" class="form-select" @change="onAddrProvinceChange">
                                <option value="">-- Chọn tỉnh/thành --</option>
                                <option v-for="p in provinces" :key="p.Id" :value="p.Id">{{ p.Name }}</option>
                            </select>
                        </div>
                        <div class="col-6">
                            <label class="form-label fw-semibold small">Quận/Huyện *</label>
                            <select v-model="addrDistrictCode" class="form-select" @change="onAddrDistrictChange"
                                :disabled="!addrDistricts.length">
                                <option value="">-- Chọn quận/huyện --</option>
                                <option v-for="d in addrDistricts" :key="d.Id" :value="d.Id">{{ d.Name }}</option>
                            </select>
                        </div>
                        <div class="col-6">
                            <label class="form-label fw-semibold small">Phường/Xã *</label>
                            <select v-model="addrWardCode" class="form-select" @change="onAddrWardChange"
                                :disabled="!addrWards.length">
                                <option value="">-- Chọn phường/xã --</option>
                                <option v-for="w in addrWards" :key="w.Id" :value="w.Id">{{ w.Name }}</option>
                            </select>
                        </div>
                        <div class="col-12">
                            <label class="form-label fw-semibold small">Địa chỉ cụ thể *</label>
                            <input v-model="addrForm.address" type="text" class="form-control"
                                placeholder="Số nhà, tên đường">
                        </div>
                        <div class="col-12">
                            <div class="form-check">
                                <input type="checkbox" class="form-check-input" id="addrIsDefault"
                                    v-model="addrForm.isDefault">
                                <label class="form-check-label" for="addrIsDefault">Đặt làm địa chỉ mặc định</label>
                            </div>
                        </div>
                        <div v-if="addrFormError" class="col-12">
                            <div class="alert alert-danger py-2 mb-0">{{ addrFormError }}</div>
                        </div>
                    </div>
                </div>
                <div class="modal-footer">
                    <button class="btn btn-outline-secondary" @click="cancelAddrForm">Hủy</button>
                    <button class="btn btn-primary" @click="saveAddr" :disabled="addrSaving">
                        <span v-if="addrSaving" class="spinner-border spinner-border-sm me-1"></span>
                        Lưu địa chỉ
                    </button>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Modal } from 'bootstrap'
import api from '../api/axios'
import { useCartStore } from '../stores/cartStore'
import { useAuthStore } from '../stores/authStore'
import { orderApi } from '../api/productApi'
import { loadAllProvinces } from '../composables/useProvinces'

const cartStore = useCartStore()
const authStore = useAuthStore()
const route = useRoute()
const addrModalRef = ref(null)
function showAddrModal() { Modal.getOrCreateInstance(addrModalRef.value).show() }
function hideAddrModal() { Modal.getOrCreateInstance(addrModalRef.value).hide() }

// ==================== PROVINCE CASCADE (checkout form) ====================
const allProvinces = ref([])
const provinces = computed(() => allProvinces.value)
const districts = ref([])
const wards = ref([])
const provinceCode = ref('')
const districtCode = ref('')
const wardCode = ref('')

async function loadProvinces() {
    allProvinces.value = await loadAllProvinces()
}

// ==================== ADDRESS MANAGEMENT ====================
const addresses = ref([])
const selectedAddrId = ref(null)
const showAddrPanel = ref(false)
const addrFormMode = ref('hidden') // 'hidden' | 'add' | 'edit'
const addrEditingId = ref(null)
const addrForm = ref({ fullName: '', phone: '', province: '', district: '', ward: '', address: '', isDefault: false })
const addrFormError = ref('')
const addrSaving = ref(false)
// Address form cascade (separate from checkout form)
const addrDistricts = ref([])
const addrWards = ref([])
const addrProvinceCode = ref('')
const addrDistrictCode = ref('')
const addrWardCode = ref('')

async function fetchAddresses() {
    if (!authStore.isLoggedIn) return
    try {
        const res = await api.get('/users/me/addresses')
        addresses.value = res.data.data || []
        // Auto-fill default address on first load
        if (!selectedAddrId.value) {
            const def = addresses.value.find(a => a.isDefault) || addresses.value[0]
            if (def) applyAddress(def)
        }
    } catch { }
}

function applyAddress(addr) {
    selectedAddrId.value = addr.id
    form.value.recipientName = addr.fullName
    form.value.recipientPhone = addr.phone
    form.value.province = addr.province
    form.value.district = addr.district
    form.value.ward = addr.ward
    form.value.address = addr.address
    // Tìm province/district/ward theo tên để set cascade selects
    provinceCode.value = ''
    districtCode.value = ''
    wardCode.value = ''
    districts.value = []
    wards.value = []
    const p = allProvinces.value.find(x => x.Name === addr.province)
    if (p) {
        provinceCode.value = p.Id
        districts.value = p.Districts || []
        const d = p.Districts?.find(x => x.Name === addr.district)
        if (d) {
            districtCode.value = d.Id
            wards.value = d.Wards || []
            const w = d.Wards?.find(x => x.Name === addr.ward)
            if (w) wardCode.value = w.Id
        }
    }
    showAddrPanel.value = false
}

function startAddAddr() {
    addrFormMode.value = 'add'
    addrEditingId.value = null
    addrForm.value = { fullName: '', phone: '', province: '', district: '', ward: '', address: '', isDefault: false }
    addrProvinceCode.value = ''
    addrDistrictCode.value = ''
    addrWardCode.value = ''
    addrDistricts.value = []
    addrWards.value = []
    addrFormError.value = ''
    showAddrModal()
}

function startEditAddr(addr) {
    addrFormMode.value = 'edit'
    addrEditingId.value = addr.id
    addrForm.value = { fullName: addr.fullName, phone: addr.phone, province: addr.province, district: addr.district, ward: addr.ward, address: addr.address, isDefault: addr.isDefault }
    addrFormError.value = ''
    // Pre-fill cascade selects from saved address name
    addrProvinceCode.value = ''
    addrDistrictCode.value = ''
    addrWardCode.value = ''
    addrDistricts.value = []
    addrWards.value = []
    const p = allProvinces.value.find(x => x.Name === addr.province)
    if (p) {
        addrProvinceCode.value = p.Id
        addrDistricts.value = p.Districts || []
        const d = p.Districts?.find(x => x.Name === addr.district)
        if (d) {
            addrDistrictCode.value = d.Id
            addrWards.value = d.Wards || []
            const w = d.Wards?.find(x => x.Name === addr.ward)
            if (w) addrWardCode.value = w.Id
        }
    }
    showAddrModal()
}

function cancelAddrForm() {
    addrFormMode.value = 'hidden'
    addrFormError.value = ''
    hideAddrModal()
}

async function onAddrProvinceChange() {
    addrForm.value.province = ''
    addrForm.value.district = ''
    addrForm.value.ward = ''
    addrDistrictCode.value = ''
    addrWardCode.value = ''
    addrDistricts.value = []
    addrWards.value = []
    if (!addrProvinceCode.value) return
    const p = allProvinces.value.find(p => p.Id === addrProvinceCode.value)
    addrForm.value.province = p?.Name || ''
    addrDistricts.value = p?.Districts || []
}

function onAddrDistrictChange() {
    addrForm.value.district = ''
    addrForm.value.ward = ''
    addrWardCode.value = ''
    addrWards.value = []
    if (!addrDistrictCode.value) return
    const p = allProvinces.value.find(p => p.Id === addrProvinceCode.value)
    const d = (p?.Districts || []).find(d => d.Id === addrDistrictCode.value)
    addrForm.value.district = d?.Name || ''
    addrWards.value = d?.Wards || []
}

function onAddrWardChange() {
    const p = allProvinces.value.find(p => p.Id === addrProvinceCode.value)
    const d = (p?.Districts || []).find(d => d.Id === addrDistrictCode.value)
    const w = (d?.Wards || []).find(w => w.Id === addrWardCode.value)
    addrForm.value.ward = w?.Name || ''
}

async function saveAddr() {
    const f = addrForm.value
    if (!f.fullName.trim() || !f.phone.trim() || !f.province || !f.district || !f.ward || !f.address.trim()) {
        addrFormError.value = 'Vui lòng điền đầy đủ thông tin'
        return
    }
    addrSaving.value = true
    addrFormError.value = ''
    try {
        const payload = { fullName: f.fullName, phone: f.phone, province: f.province, district: f.district, ward: f.ward, address: f.address, isDefault: f.isDefault }
        if (addrFormMode.value === 'add') {
            await api.post('/users/me/addresses', payload)
        } else {
            await api.put(`/users/me/addresses/${addrEditingId.value}`, payload)
        }
        await fetchAddresses()
        hideAddrModal()
        addrFormMode.value = 'hidden'
        addrFormError.value = ''
    } catch (e) {
        addrFormError.value = e.response?.data?.message || 'Không thể lưu địa chỉ'
    } finally {
        addrSaving.value = false
    }
}

async function setDefaultAddr(id) {
    try {
        await api.patch(`/users/me/addresses/${id}/default`)
        await fetchAddresses()
    } catch { }
}

async function deleteAddr(id) {
    if (!confirm('Xóa địa chỉ này?')) return
    try {
        await api.delete(`/users/me/addresses/${id}`)
        if (selectedAddrId.value === id) selectedAddrId.value = null
        await fetchAddresses()
    } catch { }
}

async function onProvinceChange() {
    form.value.province = ''
    form.value.district = ''
    form.value.ward = ''
    districtCode.value = ''
    wardCode.value = ''
    districts.value = []
    wards.value = []
    if (!provinceCode.value) return
    const p = allProvinces.value.find(p => p.Id === provinceCode.value)
    form.value.province = p?.Name || ''
    if (shippingMethod.value === 'EXPRESS' && !isHanoi.value) {
        shippingMethod.value = 'STANDARD'
    }
    districts.value = p?.Districts || []
}

function onDistrictChange() {
    form.value.district = ''
    form.value.ward = ''
    wardCode.value = ''
    wards.value = []
    if (!districtCode.value) return
    const p = allProvinces.value.find(p => p.Id === provinceCode.value)
    const d = (p?.Districts || []).find(d => d.Id === districtCode.value)
    form.value.district = d?.Name || ''
    wards.value = d?.Wards || []
}

function onWardChange() {
    const p = allProvinces.value.find(p => p.Id === provinceCode.value)
    const d = (p?.Districts || []).find(d => d.Id === districtCode.value)
    const w = (d?.Wards || []).find(w => w.Id === wardCode.value)
    form.value.ward = w?.Name || ''
}

// ==================== WARRANTY ====================
const warrantySelections = ref({}) // { [variantId]: 6 | 12 | 24 }

function getWarrantyMonths(variantId) {
    return warrantySelections.value[variantId] || 6
}

function setWarranty(variantId, months) {
    warrantySelections.value = { ...warrantySelections.value, [variantId]: Number(months) }
}

function getWarrantyFee(item) {
    const months = getWarrantyMonths(item.variantId)
    if (months === 12) return (item.unitPrice || item.subtotal / item.quantity) * item.quantity * 0.05
    if (months === 24) return (item.unitPrice || item.subtotal / item.quantity) * item.quantity * 0.10
    return 0
}

const warrantyTotal = computed(() =>
    checkoutItems.value.reduce((sum, item) => sum + getWarrantyFee(item), 0)
)

// ==================== SHIPPING ====================
const shippingMethod = ref('STANDARD')
const isHanoi = computed(() => form.value.province.toLowerCase().includes('hà nội'))
const shippingFee = computed(() => shippingMethod.value === 'EXPRESS' ? 100_000 : 50_000)

const submitting = ref(false)
const pendingVnpayOrder = ref(null)
const pendingCountdown = ref(0)
const orderError = ref('')
const successOrder = ref(null)
let countdownTimer = null

// ==================== COUPON ====================

const couponInput = ref('')
const couponResult = ref(null)
const couponError = ref('')
const couponLoading = ref(false)
const appliedCouponCode = ref('')
const myCoupons = ref([])
const showCouponList = ref(false)

const discountAmount = computed(() =>
    couponResult.value ? Number(couponResult.value.discount) || 0 : 0
)
const finalTotal = computed(() =>
    Math.max(0, checkoutTotal.value + warrantyTotal.value + shippingFee.value - discountAmount.value)
)

// Ước tính số tiền giảm của một coupon dựa trên đơn hàng hiện tại.
// Trả -1 nếu coupon không áp dụng được.
function calcEstimatedDiscount(coupon) {
    if (!coupon) return -1
    const total = checkoutTotal.value
    const now = new Date()
    if (coupon.minOrderAmount != null && total < Number(coupon.minOrderAmount)) return -1
    if (coupon.startDate && new Date(coupon.startDate) > now) return -1
    if (coupon.endDate && new Date(coupon.endDate) < now) return -1
    const brandIds = checkoutItems.value.map(i => i.brandId).filter(Boolean).map(Number)
    const catIds = checkoutItems.value.map(i => i.categoryId).filter(Boolean).map(Number)
    if (coupon.couponType === 'BRAND' && coupon.brandId != null) {
        if (!brandIds.includes(Number(coupon.brandId))) return -1
    }
    if (coupon.couponType === 'CATEGORY' && coupon.categoryId != null) {
        if (!catIds.includes(Number(coupon.categoryId))) return -1
    }
    let discount = 0
    if (coupon.discountType === 'PERCENT') {
        discount = total * Number(coupon.discountValue) / 100
        if (coupon.maxDiscount != null) discount = Math.min(discount, Number(coupon.maxDiscount))
    } else {
        discount = Number(coupon.discountValue)
    }
    return Math.min(discount, total)
}

function isCouponApplicable(coupon) {
    return calcEstimatedDiscount(coupon) >= 0
}

function getNotApplicableReason(coupon) {
    if (!coupon) return ''
    const total = checkoutTotal.value
    const now = new Date()
    if (coupon.endDate && new Date(coupon.endDate) < now) return 'Hết hạn'
    if (coupon.startDate && new Date(coupon.startDate) > now) return 'Chưa đến hạn'
    if (coupon.minOrderAmount != null && total < Number(coupon.minOrderAmount))
        return `Tối thiểu ${formatPrice(coupon.minOrderAmount)}`
    const brandIds = checkoutItems.value.map(i => i.brandId).filter(Boolean).map(Number)
    const catIds = checkoutItems.value.map(i => i.categoryId).filter(Boolean).map(Number)
    if (coupon.couponType === 'BRAND' && coupon.brandId != null) {
        if (!brandIds.includes(Number(coupon.brandId))) return 'Sai thương hiệu'
    }
    if (coupon.couponType === 'CATEGORY' && coupon.categoryId != null) {
        if (!catIds.includes(Number(coupon.categoryId))) return 'Sai danh mục'
    }
    return 'Không áp dụng'
}

// Mã tốt nhất cho đơn hiện tại (code có discount cao nhất)
const bestCouponCode = computed(() => {
    let best = null
    let bestDiscount = 0
    myCoupons.value.forEach(uc => {
        const d = calcEstimatedDiscount(uc)
        if (d > bestDiscount) { bestDiscount = d; best = uc.code }
    })
    return bestDiscount > 0 ? best : null
})

const bestCouponEntry = computed(() =>
    myCoupons.value.find(uc => uc.code === bestCouponCode.value) || null
)

// Sắp xếp: áp dụng được lên trước, rồi theo discount giảm dần
const sortedCoupons = computed(() =>
    [...myCoupons.value].sort((a, b) => {
        const da = calcEstimatedDiscount(a)
        const db = calcEstimatedDiscount(b)
        if (da >= 0 && db < 0) return -1
        if (da < 0 && db >= 0) return 1
        return db - da
    })
)

// ==================== BUY NOW MODE ====================

const isBuyNow = computed(() =>
    route.query.mode === 'buynow' && !!cartStore.buyNowItem
)

// Danh sách sản phẩm hiển thị
const checkoutItems = computed(() => {
    if (isBuyNow.value) return [cartStore.buyNowItem]
    const all = cartStore.cart.items || []
    const selected = cartStore.selectedVariantIds
    // Nếu có danh sách chọn từ giỏ hàng, chỉ hiện những item đó
    return selected.length > 0 ? all.filter(i => selected.includes(i.variantId)) : all
})

// Tổng tiền từ các item được chọn
const checkoutTotal = computed(() => {
    if (isBuyNow.value) return cartStore.buyNowItem.subtotal
    return checkoutItems.value.reduce((sum, i) => sum + (i.subtotal || 0), 0)
})

// ==================== FORM ====================

const form = ref({
    recipientName: authStore.user?.fullName || '',
    recipientPhone: authStore.user?.phone || '',
    province: '',
    district: '',
    ward: '',
    address: '',
    note: '',
    paymentMethod: 'COD',
})

const errors = ref({})

const paymentMethods = [
    { value: 'COD', icon: '💵', label: 'Tiền mặt (COD)', desc: 'Thanh toán khi nhận hàng' },
    { value: 'VNPAY', icon: '💳', label: 'VNPay', desc: 'Thanh toán online qua VNPay' },
]

// ==================== COUNTDOWN PENDING VNPAY ====================

function getRemainingSeconds(createdAt) {
    const deadline = new Date(createdAt).getTime() + 15 * 60 * 1000
    return Math.floor((deadline - Date.now()) / 1000)
}

function formatCountdown(seconds) {
    if (seconds <= 0) return '0:00'
    const m = Math.floor(seconds / 60)
    const s = seconds % 60
    return `${m}:${String(s).padStart(2, '0')}`
}

function startPendingCountdown() {
    if (countdownTimer) clearInterval(countdownTimer)
    if (!pendingVnpayOrder.value) return
    pendingCountdown.value = Math.max(0, getRemainingSeconds(pendingVnpayOrder.value.createdAt))
    countdownTimer = setInterval(() => {
        if (!pendingVnpayOrder.value) { clearInterval(countdownTimer); return }
        const remaining = getRemainingSeconds(pendingVnpayOrder.value.createdAt)
        pendingCountdown.value = Math.max(0, remaining)
        if (remaining <= 0) {
            clearInterval(countdownTimer)
            autoExpirePendingVnpay()
        }
    }, 1000)
}

async function autoExpirePendingVnpay() {
    if (!pendingVnpayOrder.value) return
    const orderId = pendingVnpayOrder.value.id
    pendingVnpayOrder.value = null
    try {
        await api.post(`/orders/${orderId}/cancel-vnpay`)
    } catch { /* backend scheduler có thể đã hủy rồi */ }
    await cartStore.fetchCart()
}

onUnmounted(() => {
    if (countdownTimer) clearInterval(countdownTimer)
    // Xóa buy now state nếu rời trang mà chưa đặt hàng
    if (isBuyNow.value) cartStore.clearBuyNow()
})

// ==================== LIFECYCLE ====================

async function validateCoupon() {
    if (!couponInput.value.trim()) return
    couponLoading.value = true
    couponError.value = ''
    try {
        const brandIds = [...new Set(checkoutItems.value.map(i => i.brandId).filter(Boolean))]
        const categoryIds = [...new Set(checkoutItems.value.map(i => i.categoryId).filter(Boolean))]
        const res = await api.post('/coupons/validate', {
            code: couponInput.value.trim().toUpperCase(),
            orderAmount: checkoutTotal.value,
            userId: authStore.user?.id || null,
            brandIds: brandIds.length ? brandIds : null,
            categoryIds: categoryIds.length ? categoryIds : null,
        })
        couponResult.value = res.data.data
        appliedCouponCode.value = couponInput.value.trim().toUpperCase()
    } catch (e) {
        couponError.value = e.response?.data?.message || 'Mã không hợp lệ hoặc không áp dụng được'
    } finally {
        couponLoading.value = false
    }
}

function removeCoupon() {
    couponInput.value = ''
    couponResult.value = null
    couponError.value = ''
    appliedCouponCode.value = ''
    showCouponList.value = false
}

async function selectMyCoupon(code) {
    if (!code) return
    couponInput.value = code
    couponResult.value = null
    couponError.value = ''
    showCouponList.value = false
    await validateCoupon()
}

onMounted(async () => {
    await loadProvinces()
    await fetchAddresses()

    // Chỉ fetch cart nếu không phải buy-now mode
    if (!isBuyNow.value) {
        await cartStore.fetchCart()
    }

    // Load mã giảm giá của user
    if (authStore.isLoggedIn) {
        try {
            const res = await api.get('/coupons/my')
            myCoupons.value = res.data.data || []
        } catch (e) { }
    }

    // Kiểm tra đơn VNPay UNPAID (chỉ khi không đang xử lý VNPay return)
    if (!route.query.vnpay && authStore.isLoggedIn) {
        try {
            const res = await api.get('/orders/my/pending-vnpay')
            if (res.data.data) {
                pendingVnpayOrder.value = res.data.data
                startPendingCountdown()
            }
        } catch (e) { }
    }

    // Xử lý VNPay return
    const vnpay = route.query.vnpay
    const orderCode = route.query.orderCode
    if (vnpay === 'success' && orderCode) {
        successOrder.value = { orderCode, paymentMethod: 'VNPAY' }
    } else if (vnpay === 'fail') {
        orderError.value = 'Bạn đã hủy thanh toán. Đơn hàng đã bị hủy và sản phẩm được khôi phục vào giỏ hàng.'
        await cartStore.fetchCart()
    } else if (vnpay === 'error') {
        orderError.value = 'Có lỗi xảy ra khi xử lý thanh toán. Đơn hàng đã bị hủy, vui lòng thử lại.'
        await cartStore.fetchCart()
    }
})

// ==================== ACTIONS ====================

async function retryVnpay() {
    if (!pendingVnpayOrder.value) return
    submitting.value = true
    try {
        const vnRes = await api.post('/payment/vnpay/create', { orderId: pendingVnpayOrder.value.id })
        window.location.href = vnRes.data.data.paymentUrl
    } catch (e) {
        orderError.value = 'Không thể tạo link thanh toán. Vui lòng thử lại.'
    } finally { submitting.value = false }
}

async function cancelPendingVnpay() {
    if (!pendingVnpayOrder.value) return
    if (!confirm('Hủy đơn hàng #' + pendingVnpayOrder.value.orderCode + '?')) return
    try {
        await api.post('/orders/' + pendingVnpayOrder.value.id + '/cancel-vnpay')
        pendingVnpayOrder.value = null
        await cartStore.fetchCart()
    } catch (e) {
        orderError.value = 'Không thể hủy đơn hàng.'
    }
}

function formatDate(d) {
    if (!d) return ''
    return new Date(d).toLocaleString('vi-VN', { day: '2-digit', month: '2-digit', hour: '2-digit', minute: '2-digit' })
}

function validate() {
    errors.value = {}
    if (!form.value.recipientName.trim()) errors.value.recipientName = 'Vui lòng nhập họ tên'
    if (!form.value.recipientPhone.trim()) errors.value.recipientPhone = 'Vui lòng nhập số điện thoại'
    if (!form.value.province.trim()) errors.value.province = 'Vui lòng chọn tỉnh/thành'
    if (!form.value.district.trim()) errors.value.district = 'Vui lòng chọn quận/huyện'
    if (!form.value.ward.trim()) errors.value.ward = 'Vui lòng chọn phường/xã'
    if (!form.value.address.trim()) errors.value.address = 'Vui lòng nhập địa chỉ'

    const phoneRegex = /^0[3-9][0-9]{8}$/
    if (form.value.recipientPhone && !phoneRegex.test(form.value.recipientPhone)) {
        errors.value.recipientPhone = 'Số điện thoại không hợp lệ (VD: 0912345678)'
    }

    return Object.keys(errors.value).length === 0
}

async function submitOrder() {
    if (!validate()) return

    submitting.value = true
    orderError.value = ''

    try {
        const shippingAddress = `${form.value.address}, ${form.value.ward}, ${form.value.district}, ${form.value.province}`
        const commonPayload = {
            recipientName: form.value.recipientName,
            recipientPhone: form.value.recipientPhone,
            shippingAddress,
            paymentMethod: form.value.paymentMethod,
            note: form.value.note || null,
            couponCode: appliedCouponCode.value || null,
            shippingMethod: shippingMethod.value,
            warrantyMap: Object.fromEntries(
                checkoutItems.value.map(i => [i.variantId, getWarrantyMonths(i.variantId)])
            ),
        }

        let order
        if (isBuyNow.value) {
            // Đặt hàng mua ngay — không từ giỏ hàng
            const res = await api.post('/orders/buy-now', {
                ...commonPayload,
                variantId: cartStore.buyNowItem.variantId,
                quantity: cartStore.buyNowItem.quantity,
                warrantyMonths: getWarrantyMonths(cartStore.buyNowItem.variantId),
            })
            order = res.data.data
            cartStore.clearBuyNow()
        } else {
            // Đặt hàng từ giỏ hàng (chỉ những item được chọn)
            const res = await orderApi.createOrder({
                ...commonPayload,
                variantIds: cartStore.selectedVariantIds.length > 0
                    ? cartStore.selectedVariantIds
                    : null,
            })
            order = res.data.data
            cartStore.clearSelectedForCheckout()
            await cartStore.fetchCart()
        }

        if (form.value.paymentMethod === 'VNPAY') {
            const vnRes = await api.post('/payment/vnpay/create', { orderId: order.id })
            window.location.href = vnRes.data.data.paymentUrl
            return
        }

        successOrder.value = order

    } catch (e) {
        orderError.value = e.response?.data?.message || 'Có lỗi xảy ra, vui lòng thử lại'
    } finally {
        submitting.value = false
    }
}

function formatPrice(price) {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price)
}

function formatDateShort(d) {
    if (!d) return ''
    return new Date(d).toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' })
}
</script>

<style scoped>
.addr-panel {
    border: 1px solid #e9ecef;
    border-radius: 10px;
    padding: 12px;
    background: #fafafa;
}

.addr-card {
    border: 1px solid #e9ecef;
    border-radius: 8px;
    padding: 10px 12px;
    margin-bottom: 8px;
    background: white;
    cursor: pointer;
    transition: border-color 0.15s, background 0.15s;
}

.addr-card:hover {
    border-color: #0d6efd;
}

.addr-card.addr-selected {
    border-color: #0d6efd;
    background: rgba(13, 110, 253, 0.04);
}

.addr-action-btn {
    font-size: 0.72rem;
    padding: 2px 8px;
}

.addr-form-panel {
    background: white;
    border: 1px solid #dee2e6;
    border-radius: 8px;
    padding: 12px;
}

.addr-selected-preview {
    background: rgba(13, 110, 253, 0.05);
    border: 1px solid rgba(13, 110, 253, 0.2);
    border-radius: 8px;
    padding: 10px 12px;
}
</style>
