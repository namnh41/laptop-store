<!-- src/views/pos/POSView.vue -->
<template>
    <div class="pos-root">

        <!-- TOPBAR -->
        <div class="pos-topbar">
            <div class="pos-topbar-left">
                <span class="pos-logo">🖥 LAPTOP STORE</span>
                <span class="pos-date">{{ currentTime }}</span>
            </div>
            <div class="pos-topbar-right">
                <button class="pos-btn pos-btn-ghost" @click="$router.push('/admin/orders')">📋 Đơn hàng</button>
                <button class="pos-btn pos-btn-ghost" @click="$router.push('/admin')">← Admin</button>
            </div>
        </div>

        <!-- TAB BAR HÓA ĐƠN CHỜ -->
        <div class="pos-tabs">
            <div class="pos-tabs-list">
                <button v-for="(tab, idx) in tabs" :key="tab.id" class="pos-tab"
                    :class="{ active: activeTabIdx === idx, expiring: tab.expiresAt && isExpiringSoon(tab) }"
                    @click="switchTab(idx)">
                    <span class="pos-tab-label">
                        {{ tab.orderCode || ('Đơn ' + (idx + 1)) }}
                        <span v-if="tab.cart && tab.cart.length > 0" class="pos-tab-count">{{ tab.cart.length }}</span>
                    </span>
                    <span v-if="tab.expiresAt" class="pos-tab-timer">{{ formatExpiry(tab.expiresAt) }}</span>
                    <button v-if="tabs.length > 1" class="pos-tab-close" @click.stop="closeTab(idx)">✕</button>
                </button>
                <button v-if="tabs.length < 10" class="pos-tab-add" @click="addTab" title="Thêm hóa đơn">+</button>
                <span v-else class="pos-tab-max">Tối đa 10</span>
            </div>
        </div>

        <!-- MAIN -->
        <div class="pos-main">

            <!-- ===== LEFT: TÌM SẢN PHẨM ===== -->
            <div class="pos-left">
                <div class="pos-search-bar">
                    <span class="pos-search-icon">🔍</span>
                    <input ref="searchInput" v-model="searchQuery" class="pos-search-input"
                        placeholder="Tìm laptop theo tên, SKU hoặc serial number..." @input="onSearch">
                    <button v-if="searchQuery" class="pos-search-clear" @click="clearSearch">✕</button>
                    <button class="pos-scan-btn" @click="showQrScanner = true" title="Quét mã QR / Barcode">
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2">
                            <rect x="3" y="3" width="7" height="7" rx="1"/><rect x="14" y="3" width="7" height="7" rx="1"/>
                            <rect x="3" y="14" width="7" height="7" rx="1"/>
                            <path d="M14 14h2v2m2 0h2v-2m0 4v2h-2m-4 0h2"/>
                        </svg>
                        Quét QR
                    </button>
                </div>

                <QrScannerModal v-if="showQrScanner"
                    @scanned="onQrScanned"
                    @close="showQrScanner = false" />

                <div v-if="serialError" class="pos-serial-error">
                    ⚠️ {{ serialError }}
                    <button class="pos-search-clear" @click="serialError = ''; searchQuery = ''">✕</button>
                </div>
                <div v-if="searching" class="pos-state">
                    <div class="pos-spinner"></div>
                    <span>Đang tìm...</span>
                </div>
                <div v-else-if="!searchQuery" class="pos-state">
                    <div class="pos-state-icon">💻</div>
                    <div class="pos-state-text">Nhập tên, SKU hoặc serial để tìm sản phẩm</div>
                </div>
                <div v-else-if="products.length === 0" class="pos-state">
                    <div class="pos-state-icon">🔎</div>
                    <div class="pos-state-text">Không tìm thấy sản phẩm</div>
                </div>
                <div v-else class="pos-products">
                    <div v-for="p in products" :key="p.id" class="pos-product-card" @click="openVariantPicker(p)">
                        <img :src="p.thumbnail || 'https://placehold.co/180x120?text=?'" class="pos-product-img">
                        <div class="pos-product-info">
                            <div class="pos-product-name">{{ p.name }}</div>
                            <div class="pos-product-meta">
                                <span class="pos-brand">{{ p.brandName }}</span>
                            </div>
                            <div class="pos-product-prices">
                                <span class="pos-price">{{ formatPrice(p.basePrice) }}</span>
                            </div>
                            <div class="pos-product-stock">
                                <span :class="p.variantCount > 0 ? 'pos-stock-ok' : 'pos-stock-empty'">
                                    ● {{ p.variantCount || 0 }} cấu hình
                                </span>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <!-- ===== RIGHT: GIỎ HÀNG ===== -->
            <div class="pos-right">

                <!-- Khách hàng -->
                <div class="pos-section">
                    <div class="pos-section-title">👤 Khách hàng</div>
                    <div v-if="selectedCustomer" class="pos-customer-selected">
                        <div class="pos-customer-info">
                            <span class="pos-customer-name">{{ selectedCustomer.fullName }}</span>
                            <span class="pos-customer-phone">{{ selectedCustomer.phone }}</span>
                            <span v-if="selectedCustomer.email" class="pos-customer-email">{{ selectedCustomer.email
                            }}</span>
                        </div>
                        <button class="pos-btn-icon" @click="clearCustomer">✕</button>
                    </div>
                    <div v-else class="pos-customer-wrap">
                        <div class="pos-input-wrap">
                            <div class="pos-customer-input-row">
                                <span class="pos-input-icon">🔍</span>
                                <input v-model="customerPhone" class="pos-customer-input"
                                    placeholder="Tìm theo SĐT hoặc tên..." @input="searchCustomer"
                                    @focus="customerFocused = true" @blur="onCustomerBlur">
                                <span v-if="customerSearching" class="pos-input-spinner"></span>
                            </div>
                            <!-- Dropdown kết quả -->
                            <div v-if="customerFocused && (customerSuggestions.length > 0 || customerPhone.length >= 3)"
                                class="pos-customer-dropdown">
                                <div v-for="c in customerSuggestions" :key="c.id" class="pos-customer-item"
                                    @mousedown="selectCustomer(c)">
                                    <div class="pos-customer-item-avatar">
                                        {{ c.fullName?.charAt(0)?.toUpperCase() || '?' }}
                                    </div>
                                    <div class="pos-customer-item-info">
                                        <div class="pos-customer-item-name">{{ c.fullName }}</div>
                                        <div class="pos-customer-item-meta">
                                            <span>📱 {{ c.phone }}</span>
                                            <span v-if="c.email" class="ms-2">✉️ {{ c.email }}</span>
                                        </div>
                                    </div>
                                    <span class="pos-customer-item-select">Chọn</span>
                                </div>
                                <div v-if="customerSuggestions.length === 0 && customerPhone.length >= 3 && !customerSearching"
                                    class="pos-customer-not-found">
                                    <span>Không tìm thấy khách hàng</span>
                                </div>
                                <div v-if="!customerSuggestions.find(c => c.phone === customerPhone)"
                                    class="pos-customer-create" @mousedown="openCustomerModal">
                                    <span>➕ Tạo khách hàng mới</span>
                                    <span v-if="customerPhone" class="pos-customer-create-hint">{{ customerPhone
                                    }}</span>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Giỏ hàng -->
                <div class="pos-section pos-cart-section">
                    <div class="pos-section-title">🛒 Giỏ hàng
                        <span v-if="cart.length > 0" class="pos-cart-count">{{ cart.length }}</span>
                    </div>
                    <div v-if="cart.length === 0" class="pos-cart-empty">Chưa có sản phẩm</div>
                    <div v-else class="pos-cart-items">
                        <div v-for="(item, idx) in cart" :key="idx" class="pos-cart-item">
                            <div class="pos-cart-item-main">
                                <div class="pos-cart-item-name">{{ item.name }}</div>
                                <div class="pos-cart-item-variant">{{ item.variantInfo }}</div>
                                <span class="pos-serial-tag">SN: {{ item.serialNumber }}</span>
                                <div class="pos-warranty-row">
                                    <span class="pos-warranty-label">🛡️ BH:</span>
                                    <button v-for="m in [6,12,24]" :key="m"
                                        class="pos-warranty-btn"
                                        :class="{ active: item.warrantyMonths === m }"
                                        @click="item.warrantyMonths = m; recalcWarranty()">
                                        {{ m }}T{{ m === 6 ? '' : m === 12 ? ' +5%' : ' +10%' }}
                                    </button>
                                </div>
                            </div>
                            <div class="pos-cart-item-right">
                                <div class="pos-cart-item-price">
                                    {{ formatPrice(itemTotalWithWarranty(item)) }}
                                    <span v-if="item.warrantyMonths > 6" class="pos-warranty-fee">
                                        (bh: +{{ formatPrice(warrantyFeeForItem(item)) }})
                                    </span>
                                </div>
                                <button class="pos-btn-icon pos-remove" @click="removeItem(idx)">🗑</button>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Coupon -->
                <div class="pos-section">
                    <div class="pos-section-title">🎟 Mã giảm giá</div>
                    <div v-if="appliedCoupon" class="pos-coupon-applied">
                        <span>✓ <strong>{{ appliedCoupon.code }}</strong> — giảm {{ formatPrice(appliedCoupon.discount)
                        }}</span>
                        <button class="pos-btn-icon" @click="removeCoupon">✕</button>
                    </div>
                    <div v-else class="pos-coupon-row">
                        <input v-model="couponCode" class="pos-input" placeholder="Nhập mã..."
                            @keydown.enter="applyCoupon">
                        <button class="pos-btn pos-btn-sm" @click="applyCoupon" :disabled="applyingCoupon">
                            {{ applyingCoupon ? '...' : 'Áp dụng' }}
                        </button>
                    </div>
                    <div v-if="couponError" class="pos-error">{{ couponError }}</div>
                </div>

                <!-- Tổng tiền -->
                <div class="pos-section pos-summary">
                    <!-- Từng máy + giá + phần giảm theo mã -->
                    <div v-for="(item, idx) in cart" :key="idx">
                        <div class="pos-summary-item-row">
                            <span class="pos-summary-item-name">{{ item.name }}</span>
                            <span class="pos-summary-item-price">{{ formatPrice(item.price) }}</span>
                        </div>
                        <div v-if="itemDiscount(item) > 0" class="pos-summary-item-discount-row">
                            <span>↳ Giảm giá ({{ appliedCoupon?.code }})</span>
                            <span>-{{ formatPrice(itemDiscount(item)) }}</span>
                        </div>
                    </div>

                    <div class="pos-summary-divider"></div>

                    <div class="pos-summary-total">
                        <span>TỔNG CỘNG</span>
                        <span class="pos-total-amount">{{ formatPrice(finalAmount) }}</span>
                    </div>

                    <!-- Tiền khách đưa -->
                    <div v-if="cart.length > 0" class="pos-cash-section">
                        <div class="pos-cash-row">
                            <label class="pos-cash-label">Tiền khách đưa</label>
                            <input :value="cashGivenDisplay" type="text" class="pos-cash-input" placeholder="0 ₫"
                                @input="onCashInput" @focus="$event.target.select()">
                        </div>
                        <!-- Gợi ý mệnh giá -->
                        <div class="pos-cash-presets">
                            <button v-for="p in cashPresets" :key="p" class="pos-cash-preset"
                                :class="{ active: cashGiven === p }" @click="cashGiven = p">
                                {{ formatPriceShort(p) }}
                            </button>
                        </div>
                        <!-- Tiền thừa/thiếu -->
                        <div v-if="cashGiven > 0">
                            <div v-if="cashGiven >= finalAmount" class="pos-cash-result pos-cash-change">
                                <span>Tiền thừa</span>
                                <span class="pos-cash-amount">{{ formatPrice(cashGiven - finalAmount) }}</span>
                            </div>
                            <div v-else class="pos-cash-result pos-cash-short">
                                <span>Tiền thiếu</span>
                                <span class="pos-cash-amount">{{ formatPrice(finalAmount - cashGiven) }}</span>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Thanh toán -->
                <div class="pos-section">
                    <div class="pos-section-title">💳 Phương thức thanh toán</div>
                    <div class="pos-payment-methods">
                        <button v-for="m in paymentMethods" :key="m.value" class="pos-payment-btn"
                            :class="{ active: paymentMethod === m.value }" @click="selectPaymentMethod(m.value)">
                            <span class="pos-payment-icon">{{ m.icon }}</span>
                            <span>{{ m.label }}</span>
                        </button>
                    </div>

                    <!-- VNPay: tạo link thanh toán -->
                    <div v-if="paymentMethod === 'VNPAY' && cart.length > 0" class="pos-vnpay-wrap">
                        <p class="pos-vnpay-desc">Tạo link thanh toán VNPay rồi gửi cho khách hoặc mở trực tiếp</p>
                        <button class="pos-vnpay-btn" :disabled="generatingVnpay" @click="createVnpayLink">
                            <span v-if="generatingVnpay">Đang tạo...</span>
                            <span v-else>💳 Tạo link thanh toán VNPay</span>
                        </button>
                        <div v-if="vnpayUrl" class="pos-vnpay-link-wrap">
                            <a :href="vnpayUrl" target="_blank" class="pos-vnpay-open">
                                🔗 Mở trang thanh toán
                            </a>
                            <button class="pos-vnpay-copy" @click="copyVnpayUrl">
                                {{ copied ? '✓ Đã copy' : '📋 Copy link' }}
                            </button>
                        </div>
                    </div>

                    <!-- VietQR cho BANK_TRANSFER -->
                    <div v-if="paymentMethod === 'BANK_TRANSFER' && cart.length > 0" class="pos-qr-wrap mt-2">
                        <img :src="vietQRUrl(finalAmount, 'Thanh toan BRIX')" alt="VietQR" class="pos-qr-img">
                        <div class="pos-qr-info">
                            <div class="pos-qr-bank">{{ BANK_ID }}</div>
                            <div class="pos-qr-account">{{ BANK_ACCOUNT }}</div>
                            <div class="pos-qr-name">{{ ACCOUNT_NAME }}</div>
                            <div class="pos-qr-amount">{{ formatPrice(finalAmount) }}</div>
                        </div>
                    </div>

                    <!-- Thanh toán kết hợp: tiền mặt + chuyển khoản -->
                    <div v-if="paymentMethod === 'SPLIT'" class="pos-split-payment">
                        <div class="pos-split-row">
                            <label>💵 Tiền mặt</label>
                            <input :value="splitCashDisplay" type="text" class="pos-input pos-split-input"
                                placeholder="0 ₫" @input="onSplitCashInput" @focus="$event.target.select()">
                        </div>
                        <div class="pos-split-row pos-split-transfer">
                            <label>🏦 Chuyển khoản</label>
                            <span class="pos-split-amount">{{ formatPrice(splitTransfer) }}</span>
                        </div>
                        <div v-if="splitTransfer > 0" class="pos-qr-wrap">
                            <img :src="vietQRUrl(splitTransfer, 'Thanh toan ' + (currentTab.value.orderCode || 'BRIX'))"
                                alt="VietQR" class="pos-qr-img">
                            <div class="pos-qr-info">
                                <div class="pos-qr-bank">{{ BANK_ID }}</div>
                                <div class="pos-qr-account">{{ BANK_ACCOUNT }}</div>
                                <div class="pos-qr-name">{{ ACCOUNT_NAME }}</div>
                                <div class="pos-qr-amount">{{ formatPrice(splitTransfer) }}</div>
                            </div>
                        </div>

                    </div>


                </div>


                <button class="pos-checkout-btn" :disabled="cart.length === 0 || processing" @click="checkout">
                    <span v-if="processing" class="pos-spinner-sm"></span>
                    <span v-else>✓ THANH TOÁN {{ formatPrice(finalAmount) }}</span>
                </button>
                <button class="pos-clear-btn" :disabled="cart.length === 0" @click="clearCart">🗑 Xóa giỏ hàng</button>
            </div>
        </div>

        <!-- ===== MODAL CHỌN VARIANT + SERIAL ===== -->
        <div v-if="showVariantPicker && pickerProduct" class="pos-modal-overlay"
            @click.self="showVariantPicker = false">
            <div class="pos-modal">
                <div class="pos-modal-header">
                    <div class="pos-modal-title-wrap">
                        <img :src="pickerProduct.thumbnail || 'https://placehold.co/50x40'"
                            style="width:50px;height:40px;object-fit:contain" class="rounded">
                        <div>
                            <div class="pos-modal-title">{{ pickerProduct.name }}</div>
                            <div class="pos-modal-subtitle">Chọn cấu hình → chọn serial</div>
                        </div>
                    </div>
                    <button class="pos-btn-icon" @click="showVariantPicker = false">✕</button>
                </div>
                <div class="pos-modal-body">
                    <div v-if="loadingVariants" class="pos-state">
                        <div class="pos-spinner"></div>
                    </div>
                    <div v-else>
                        <!-- Step 1: Chọn cấu hình -->
                        <div class="pos-picker-section">
                            <div class="pos-picker-label">① Cấu hình</div>
                            <div class="pos-variant-list">
                                <button v-for="v in pickerVariants" :key="v.id" class="pos-variant-btn"
                                    :class="{ active: selectedVariant?.id === v.id, 'pos-btn-disabled': v.stock === 0 }"
                                    :disabled="v.stock === 0" @click="selectVariant(v)">
                                    <div class="pos-variant-info">{{ v.variantInfo }}</div>
                                    <div class="pos-variant-meta">
                                        <div class="pos-variant-prices">
                                            <span v-if="v.salePrice" class="pos-variant-price-sale">{{
                                                formatPrice(v.salePrice) }}</span>
                                            <span
                                                :class="v.salePrice ? 'pos-variant-price-old' : 'pos-variant-price'">{{
                                                    formatPrice(v.price) }}</span>
                                        </div>
                                        <span :class="v.stock > 0 ? 'pos-stock-ok' : 'pos-stock-empty'">
                                            {{ v.stock > 0 ? v.stock + ' chiếc' : 'Hết hàng' }}
                                        </span>
                                    </div>
                                </button>
                            </div>
                        </div>

                        <!-- Step 2: Chọn serial -->
                        <div v-if="selectedVariant" class="pos-picker-section">
                            <div class="pos-picker-label">② Chọn chiếc máy cụ thể (serial)</div>
                            <div v-if="loadingSerials" class="pos-state-sm">Đang tải danh sách serial...</div>
                            <div v-else-if="availableSerials.length === 0" class="pos-state-sm pos-error">
                                Không còn serial khả dụng cho cấu hình này
                            </div>
                            <div v-else class="pos-serial-list">
                                <button v-for="s in availableSerials" :key="s.id" class="pos-serial-btn"
                                    :class="{ active: selectedSerial?.id === s.id }" @click="selectedSerial = s">
                                    <span class="pos-serial-number">{{ s.serialNumber }}</span>
                                    <span class="pos-serial-date">Nhập {{ formatDate(s.importedAt) }}</span>
                                </button>
                                <!-- Serial đang bị giữ bởi tab khác -->
                                <div v-for="s in heldSerials" :key="'held-' + s.id"
                                    class="pos-serial-btn pos-serial-held" title="Đang bị giữ bởi hóa đơn khác">
                                    <span class="pos-serial-number">{{ s.serialNumber }}</span>
                                    <span class="pos-serial-held-tag">
                                        🔒 Đang ở {{ getHoldTabName(s.holdId) }}
                                    </span>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="pos-modal-footer">
                    <button class="pos-btn pos-btn-secondary" @click="showVariantPicker = false">Hủy</button>
                    <button class="pos-btn pos-btn-primary" :disabled="!selectedVariant || !selectedSerial"
                        @click="addToCart">
                        + Thêm vào giỏ
                    </button>
                </div>
            </div>
        </div>


        <!-- ===== MODAL KHÁCH HÀNG ===== -->
        <div v-if="showCustomerModal" class="pos-modal-overlay" @click.self="showCustomerModal = false">
            <div class="pos-modal pos-modal-sm">
                <div class="pos-modal-header">
                    <div class="pos-modal-title">Thông tin khách hàng</div>
                    <button class="pos-btn-icon" @click="showCustomerModal = false">✕</button>
                </div>
                <div class="pos-modal-body">
                    <div class="pos-form-group">
                        <label>Số điện thoại *</label>
                        <input v-model="customerForm.phone" class="pos-input" placeholder="0912345678"
                            @blur="lookupByPhone">
                    </div>
                    <div class="pos-form-group">
                        <label>Họ tên *</label>
                        <input v-model="customerForm.fullName" class="pos-input" placeholder="Nguyễn Văn A">
                    </div>
                    <div class="pos-form-group">
                        <label>Email</label>
                        <input v-model="customerForm.email" class="pos-input" placeholder="email@gmail.com">
                    </div>
                    <div v-if="customerFound" class="pos-info-box">
                        Tìm thấy: <strong>{{ customerFound.fullName }}</strong>
                        <button class="pos-btn pos-btn-sm" style="margin-left:8px"
                            @click="selectCustomer(customerFound)">Dùng ngay</button>
                    </div>
                    <div v-if="customerFormError" class="pos-error mt-2">{{ customerFormError }}</div>
                </div>
                <div class="pos-modal-footer">
                    <button class="pos-btn pos-btn-secondary" @click="showCustomerModal = false">Hủy</button>
                    <button class="pos-btn pos-btn-primary" @click="saveCustomer" :disabled="savingCustomer">
                        {{ savingCustomer ? 'Đang lưu...' : (customerFound ? 'Cập nhật' : 'Tạo mới') }}
                    </button>
                </div>
            </div>
        </div>

        <!-- ===== MODAL HÓA ĐƠN ===== -->
        <div v-if="showReceipt && lastOrder" class="pos-modal-overlay">
            <div class="pos-modal pos-modal-receipt">
                <div class="pos-receipt-header">
                    <div class="pos-receipt-success">✓ Thanh toán thành công!</div>
                </div>
                <div class="pos-modal-body" id="receiptContent">
                    <div class="pos-receipt">
                        <div class="pos-receipt-store">LAPTOP STORE</div>
                        <div class="pos-receipt-sub">Hóa đơn bán hàng tại quầy</div>
                        <div class="pos-receipt-info">
                            <div>Mã đơn: <strong>#{{ lastOrder.orderCode }}</strong></div>
                            <div>Ngày: {{ formatDate(new Date()) }}</div>
                            <div v-if="lastOrder.customerName !== 'Khách vãng lai'">Khách: <strong>{{
                                lastOrder.customerName }}</strong></div>
                            <div v-if="lastOrder.customerPhone">SĐT: {{ lastOrder.customerPhone }}</div>
                            <div>Thanh toán: {{ lastOrder.paymentMethod }}</div>
                            <div v-if="lastOrder.staffName">Nhân viên: <strong>{{ lastOrder.staffName }}</strong></div>
                            <div>Giờ bán: {{ formatDateTime(lastOrder.createdAt) }}</div>
                        </div>
                        <div class="pos-receipt-divider"></div>
                        <div v-for="item in lastOrder.items" :key="item.id" class="pos-receipt-item">
                            <div class="pos-receipt-item-name">{{ item.laptopName }}</div>
                            <div v-if="item.serialNumber" class="pos-receipt-serial-line">SN: {{ item.serialNumber }}
                            </div>
                            <div class="pos-receipt-item-price">
                                <span>x{{ item.quantity }}</span>
                                <span><strong>{{ formatPrice((item.price || item.unitPrice || 0) * item.quantity)
                                }}</strong></span>
                            </div>
                            <div class="pos-receipt-serial-line">🛡️ BH: {{ item.warrantyMonths || 6 }} tháng
                                <span v-if="item.warrantyFee > 0"> (+{{ formatPrice(item.warrantyFee) }})</span>
                            </div>
                            <div v-if="receiptItemDiscount(item) > 0" class="pos-receipt-discount-row">
                                <span>↳ Giảm giá ({{ lastOrder.couponCode }})</span>
                                <span>-{{ formatPrice(receiptItemDiscount(item)) }}</span>
                            </div>
                        </div>
                        <!-- <div class="pos-receipt-divider"></div> -->
                        <!-- Mã giảm giá toàn đơn - ẩn, đã chia vào từng máy -->
                        <!-- <div v-if="lastOrder.discountAmount > 0" class="pos-receipt-row pos-receipt-discount">
                            <span>🎟 Mã {{ lastOrder.couponCode }}</span>
                            <span>-{{ formatPrice(lastOrder.discountAmount) }}</span>
                        </div> -->
                        <div class="pos-receipt-total">
                            <span>TỔNG CỘNG</span>
                            <span>{{ formatPrice(lastOrder.finalAmount || lastOrder.total) }}</span>
                        </div>
                    </div>
                </div>
                <div class="pos-modal-footer">
                    <button class="pos-btn pos-btn-secondary" @click="printReceipt">🖨 In hóa đơn</button>
                    <button class="pos-btn pos-btn-primary" @click="newTransaction">+ Đơn mới</button>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import api from '../../api/axios'
import { useAuthStore } from '../../stores/authStore'
import QrScannerModal from '../../components/QrScannerModal.vue'

const authStore = useAuthStore()
const searchInput = ref(null)
const searchQuery = ref('')
const products = ref([])
const searching = ref(false)
const showQrScanner = ref(false)

// ===== MULTI-TAB =====
const MAX_TABS = 10
const activeTabIdx = ref(0)

function createEmptyTab(label = null) {
    return {
        id: Date.now(),
        orderCode: label,
        cart: [],
        paymentMethod: 'CASH',
        couponCode: '',
        appliedCoupon: null,
        couponError: '',
        selectedCustomer: null,
        customerPhone: '',
        expiresAt: null, // set khi lưu hold xuống backend
        holdOrderId: null, // id order DRAFT trên backend
    }
}

const tabs = ref([createEmptyTab()])

// Computed shortcuts → tab hiện tại
const currentTab = computed(() => tabs.value[activeTabIdx.value])
const cart = computed({ get: () => currentTab.value.cart, set: v => currentTab.value.cart = v })
const paymentMethod = computed({ get: () => currentTab.value.paymentMethod, set: v => currentTab.value.paymentMethod = v })
const couponCode = computed({ get: () => currentTab.value.couponCode, set: v => currentTab.value.couponCode = v })
const appliedCoupon = computed({ get: () => currentTab.value.appliedCoupon, set: v => currentTab.value.appliedCoupon = v })
const couponError = computed({ get: () => currentTab.value.couponError, set: v => currentTab.value.couponError = v })
const selectedCustomer = computed({ get: () => currentTab.value.selectedCustomer, set: v => currentTab.value.selectedCustomer = v })
const customerPhone = computed({ get: () => currentTab.value.customerPhone, set: v => currentTab.value.customerPhone = v })

const processing = ref(false)
const applyingCoupon = ref(false)
const cashGiven = ref(0)

const cashGivenDisplay = computed(() =>
    cashGiven.value > 0
        ? new Intl.NumberFormat('vi-VN').format(cashGiven.value)
        : ''
)

function onCashInput(e) {
    const raw = e.target.value.replace(/[^0-9]/g, '')
    cashGiven.value = raw ? parseInt(raw) : 0
}


const customerSuggestions = ref([])
const customerSearching = ref(false)
const customerFocused = ref(false)
const showCustomerModal = ref(false)
const customerFound = ref(null)
const customerFormError = ref('')
const savingCustomer = ref(false)
const customerForm = ref({ phone: '', fullName: '', email: '' })

// Tab management
function addTab() {
    if (tabs.value.length >= MAX_TABS) return
    tabs.value.push(createEmptyTab())
    activeTabIdx.value = tabs.value.length - 1
    clearSearch()
    nextTick(() => searchInput.value?.focus())
}

async function closeTab(idx) {
    const tab = tabs.value[idx]
    if (tab.cart.length > 0) {
        if (!confirm('Đóng hóa đơn này? Các máy đang giữ chỗ sẽ được mở khóa ngay.')) return
        // Release tất cả serial hold
        await Promise.all(tab.cart.map(i =>
            api.delete('/serials/' + i.serialId + '/hold').catch(() => { })
        ))
        // Hủy draft order nếu có
        if (tab.holdOrderId) {
            try { await api.delete('/orders/pos/' + tab.holdOrderId + '/hold') } catch (e) { }
        }
    }
    tabs.value.splice(idx, 1)
    if (activeTabIdx.value >= tabs.value.length) {
        activeTabIdx.value = tabs.value.length - 1
    }
}

function switchTab(idx) {
    activeTabIdx.value = idx
    cashGiven.value = 0
    vnpayUrl.value = ''
    clearSearch()
    nextTick(() => searchInput.value?.focus())
}

const showVariantPicker = ref(false)
const serialFoundResult = ref(null)  // serial tìm được khi search
const serialError = ref('')
const pickerProduct = ref(null)
const pickerVariants = ref([])
const loadingVariants = ref(false)
const selectedVariant = ref(null)
const availableSerials = ref([])
const heldSerials = ref([]) // serial đang bị giữ bởi tab khác
const loadingSerials = ref(false)
const selectedSerial = ref(null)

const lastOrder = ref(null)
const showReceipt = ref(false)
const showHolds = ref(false) // giữ cho modal holds cũ nếu cần
const currentTime = ref('')

const paymentMethods = [
    { value: 'CASH', label: 'Tiền mặt', icon: '💵' },
    { value: 'BANK_TRANSFER', label: 'Chuyển khoản', icon: '🏦' },
    { value: 'SPLIT', label: 'Kết hợp', icon: '💰' },
    { value: 'VNPAY', label: 'VNPay', icon: '💳' },
    { value: 'MOMO', label: 'MoMo', icon: '📱' },
]

// ===== VIETQR CONFIG — sửa theo tài khoản thực tế =====
const BANK_ID = 'Techcombank'           // Mã ngân hàng: MB, VCB, TCB, ACB, BIDV...
const BANK_ACCOUNT = '19038306994016'    // Số tài khoản
const ACCOUNT_NAME = 'Nguyễn Hải Nam'  // Tên chủ tài khoản

async function createVnpayLink() {
    if (cart.value.length === 0) return
    generatingVnpay.value = true
    vnpayUrl.value = ''
    try {
        // Tạo đơn nháp trước để có orderId
        const orderRes = await api.post('/orders/pos', buildPayload())
        const order = orderRes.data.data
        // Gọi VNPay tạo link
        const res = await api.post('/payment/vnpay/create', { orderId: order.id })
        vnpayUrl.value = res.data.data.paymentUrl
        // Mở tab mới
        window.open(vnpayUrl.value, '_blank')
    } catch (e) {
        alert(e.response?.data?.message || 'Lỗi tạo link VNPay')
    } finally { generatingVnpay.value = false }
}

async function copyVnpayUrl() {
    try {
        await navigator.clipboard.writeText(vnpayUrl.value)
        copied.value = true
        setTimeout(() => copied.value = false, 2000)
    } catch (e) { alert('Không thể copy') }
}

function vietQRUrl(amount, note = '') {
    const addInfo = encodeURIComponent(note || 'Thanh toan BRIX')
    return 'https://img.vietqr.io/image/' + BANK_ID + '-' + BANK_ACCOUNT +
        '-compact2.png?amount=' + Math.round(amount) +
        '&addInfo=' + addInfo +
        '&accountName=' + encodeURIComponent(ACCOUNT_NAME)
}

const generatingVnpay = ref(false)
const vnpayUrl = ref('')
const copied = ref(false)
const splitCash = ref(0)
const splitCashDisplay = computed(() =>
    splitCash.value > 0 ? new Intl.NumberFormat('vi-VN').format(splitCash.value) : ''
)
const splitTransfer = computed(() =>
    Math.max(0, finalAmount.value - splitCash.value)
)

function onSplitCashInput(e) {
    const raw = e.target.value.replace(/[^0-9]/g, '')
    splitCash.value = raw ? parseInt(raw) : 0
}

function selectPaymentMethod(method) {
    currentTab.value.paymentMethod = method
    splitCash.value = 0
}



let searchTimer = null
let customerTimer = null
let clockTimer = null

function warrantyFeeForItem(item) {
    if (item.warrantyMonths === 12) return item.price * 0.05
    if (item.warrantyMonths === 24) return item.price * 0.10
    return 0
}
function itemTotalWithWarranty(item) { return item.price + warrantyFeeForItem(item) }
function recalcWarranty() { /* reactivity triggers re-render automatically */ }

const subtotal = computed(() => currentTab.value.cart.reduce((sum, i) => sum + itemTotalWithWarranty(i), 0))

const cashPresets = computed(() => {
    const amt = finalAmount.value
    if (amt <= 0) return []
    const round = (v) => Math.ceil(v / 10000) * 10000
    const presets = new Set([
        round(amt),
        round(amt / 1000) * 1000 + (amt % 1000 > 0 ? 1000 : 0),
        50000 * Math.ceil(amt / 50000),
        100000 * Math.ceil(amt / 100000),
        500000 * Math.ceil(amt / 500000),
    ])
    return [...presets].filter(p => p >= amt).sort((a, b) => a - b).slice(0, 4)
})
const finalAmount = computed(() => Math.max(0, subtotal.value - (currentTab.value.appliedCoupon?.discount || 0)))

// Kiểm tra item có được giảm giá bởi coupon không
function itemEligible(item) {
    const coupon = currentTab.value.appliedCoupon
    if (!coupon) return false
    if (!coupon.couponType || coupon.couponType === 'GENERAL' ||
        coupon.couponType === 'WELCOME' || coupon.couponType === 'BIRTHDAY') return true
    if (coupon.couponType === 'BRAND') return item.brandId != null && Number(item.brandId) === Number(coupon.brandId)
    if (coupon.couponType === 'CATEGORY') return item.categoryId != null && Number(item.categoryId) === Number(coupon.categoryId)
    return true
}

// Tính giảm cho từng máy - chỉ máy đủ điều kiện mới giảm
// Chia đều theo tỷ lệ giá trong số các máy đủ điều kiện
function itemDiscount(item) {
    const coupon = currentTab.value.appliedCoupon
    if (!coupon || !itemEligible(item)) return 0
    // Chia đều cho từng máy được giảm
    const eligibleCount = currentTab.value.cart.filter(i => itemEligible(i)).length
    if (eligibleCount === 0) return 0
    return Math.round(coupon.discount / eligibleCount)
}

function receiptItemDiscount(item) {
    if (!lastOrder.value?.discountAmount || !lastOrder.value?.items?.length) return 0
    const couponType = lastOrder.value.couponType
    const couponBrandId = lastOrder.value.couponBrandId
    const couponCategoryId = lastOrder.value.couponCategoryId
    const eligible = (i) => {
        if (!couponType || ['GENERAL', 'WELCOME', 'BIRTHDAY'].includes(couponType)) return true
        if (couponType === 'BRAND') return i.brandId && i.brandId === couponBrandId
        if (couponType === 'CATEGORY') return i.categoryId && i.categoryId === couponCategoryId
        return true
    }
    if (!eligible(item)) return 0
    // Chia đều cho từng máy eligible (không theo tỷ lệ giá)
    const eligibleCount = lastOrder.value.items.filter(i => eligible(i)).length
    if (eligibleCount === 0) return 0
    return Math.round(lastOrder.value.discountAmount / eligibleCount)
}

// Lưu tabs vào localStorage mỗi khi thay đổi
watch(tabs, (val) => {
    try {
        localStorage.setItem('pos_tabs', JSON.stringify(val))
    } catch (e) { console.warn('localStorage save failed', e) }
}, { deep: true })

// Keyboard shortcuts
function handleKeydown(e) {
    // ESC đóng modal
    if (e.key === 'Escape') {
        if (showReceipt.value) { return } // Không đóng receipt bằng ESC
        if (showVariantPicker.value) { showVariantPicker.value = false; return }
        if (showCustomerModal.value) { showCustomerModal.value = false; return }
    }
    // ENTER thêm vào giỏ khi đang chọn serial
    if (e.key === 'Enter' && showVariantPicker.value) {
        if (selectedVariant.value && selectedSerial.value) {
            e.preventDefault()
            addToCart()
        }
    }
}

onMounted(() => {
    window.addEventListener('keydown', handleKeydown)
    // Restore tabs từ localStorage
    try {
        const saved = localStorage.getItem('pos_tabs')
        if (saved) {
            const parsed = JSON.parse(saved)
            if (Array.isArray(parsed) && parsed.length > 0) {
                tabs.value = parsed
                // Reset các trạng thái UI không cần lưu
                tabs.value.forEach(tab => {
                    tab.selectedCustomer = tab.selectedCustomer || null
                })
            }
        }
    } catch (e) { console.warn('localStorage restore failed', e) }

    nextTick(() => searchInput.value?.focus())
    updateClock()
    clockTimer = setInterval(updateClock, 1000)
})
onUnmounted(() => {
    clearInterval(clockTimer)
    window.removeEventListener('keydown', handleKeydown)
})

function updateClock() {
    currentTime.value = new Date().toLocaleString('vi-VN', {
        weekday: 'short', day: '2-digit', month: '2-digit', year: 'numeric',
        hour: '2-digit', minute: '2-digit', second: '2-digit'
    })
}

// ===== TÌM SẢN PHẨM =====
function onSearch() {
    clearTimeout(searchTimer)
    if (!searchQuery.value.trim()) { products.value = []; return }
    searchTimer = setTimeout(doSearch, 300)
}

async function doSearch() {
    searching.value = true
    try {
        const q = searchQuery.value.trim()

        // Nếu nhập serial number (7+ ký tự chữ hoa/số) → tìm serial trước
        if (/^[A-Z0-9]{5,}$/i.test(q)) {
            try {
                const sRes = await api.get('/serials/lookup/' + q.toUpperCase())
                const sn = sRes.data.data
                if (sn && sn.status === 'AVAILABLE') {
                    // Tìm laptop tương ứng và mở picker luôn
                    const lRes = await api.get('/laptops', {
                        params: { keyword: sn.laptopName, page: 0, size: 5 }
                    })
                    const laptops = lRes.data.data?.content || []
                    const laptop = laptops.find(l => l.name === sn.laptopName) || laptops[0]
                    if (laptop) {
                        products.value = laptops
                        serialFoundResult.value = sn
                        await openVariantPicker(laptop, sn)
                        searching.value = false
                        return
                    }
                } else if (sn && sn.status !== 'AVAILABLE') {
                    products.value = []
                    serialError.value = `Serial ${q.toUpperCase()} đã ${sn.status === 'SOLD' ? 'bán rồi' : 'không khả dụng'}`
                    searching.value = false
                    return
                }
            } catch (e) { /* không phải serial, tìm theo tên */ }
        }

        serialError.value = ''
        serialFoundResult.value = null

        // Nếu có dấu - và toàn chữ hoa/số → thử tìm theo SKU
        if (/^[A-Z0-9][A-Z0-9-]{3,}$/i.test(q) && q.includes('-')) {
            try {
                const skuRes = await api.get('/laptops/variants/by-sku/' + q.toUpperCase())
                const variant = skuRes.data.data
                if (variant) {
                    // Lấy laptop chứa variant này
                    const lRes = await api.get('/laptops/' + variant.laptopId + '/variants')
                    const laptopRes = await api.get('/laptops/id/' + variant.laptopId)
                    const laptop = laptopRes.data.data
                    if (laptop) {
                        products.value = [laptop]
                        // Mở picker và chọn sẵn variant đó
                        await openVariantPicker(laptop)
                        // Auto select variant
                        const found = pickerVariants.value.find(v => v.id === variant.id)
                        if (found) await selectVariant(found)
                        searching.value = false
                        return
                    }
                }
            } catch (e) { /* không phải SKU hợp lệ, tìm theo tên */ }
        }

        const res = await api.get('/laptops', { params: { keyword: q, page: 0, size: 20 } })
        products.value = res.data.data?.content || []
    } catch (e) { console.error(e) }
    finally { searching.value = false }
}

function clearSearch() {
    searchQuery.value = ''
    products.value = []
    nextTick(() => searchInput.value?.focus())
}

function onQrScanned(text) {
    showQrScanner.value = false
    searchQuery.value = text
    doSearch()
}

// ===== VARIANT + SERIAL =====
async function openVariantPicker(product, autoSerial = null) {
    pickerProduct.value = product
    pickerVariants.value = []
    selectedVariant.value = null
    selectedSerial.value = null
    availableSerials.value = []
    showVariantPicker.value = true
    loadingVariants.value = true
    try {
        const res = await api.get('/laptops/' + product.id + '/variants')
        pickerVariants.value = res.data.data || []

        // Nếu tìm bằng serial → auto chọn variant và serial đó
        if (autoSerial) {
            const variant = pickerVariants.value.find(v => v.id === autoSerial.variantId)
            if (variant) {
                await selectVariant(variant)
                const sn = availableSerials.value.find(s => s.id === autoSerial.id)
                if (sn) selectedSerial.value = sn
            }
        }
    } catch (e) { console.error(e) }
    finally { loadingVariants.value = false }
}

async function selectVariant(variant) {
    selectedVariant.value = variant
    selectedSerial.value = null
    availableSerials.value = []
    heldSerials.value = []
    loadingSerials.value = true
    try {
        // Lấy serial AVAILABLE chưa bị hold
        const res = await api.get('/serials', {
            params: { variantId: variant.id, status: 'AVAILABLE', page: 0, size: 50 }
        })
        availableSerials.value = res.data.data?.content || []

        // Lấy thêm serial đang bị hold bởi tab khác (để hiện thông báo)
        const allRes = await api.get('/serials', {
            params: { variantId: variant.id, status: 'AVAILABLE', page: 0, size: 100 }
        })
        // Serial hold là những cái có holdId != null, lấy từ tất cả serial
        // Dùng endpoint riêng để lấy held serials
        const heldRes = await api.get('/serials/held', { params: { variantId: variant.id } })
        heldSerials.value = heldRes.data.data || []
    } catch (e) { console.error(e) }
    finally { loadingSerials.value = false }
}

async function addToCart() {
    if (!selectedVariant.value || !selectedSerial.value) return
    if (cart.value.find(i => i.serialId === selectedSerial.value.id)) {
        alert('Serial này đã có trong giỏ hàng!')
        return
    }

    // Lock serial ngay (tạo hold tạm 15 phút)
    try {
        await api.post('/serials/' + selectedSerial.value.id + '/hold', { minutes: 15 })
    } catch (e) {
        alert(e.response?.data?.message || 'Serial không còn khả dụng')
        return
    }

    cart.value.push({
        variantId: selectedVariant.value.id,
        serialId: selectedSerial.value.id,
        serialNumber: selectedSerial.value.serialNumber,
        name: pickerProduct.value.name,
        variantInfo: selectedVariant.value.variantInfo,
        sku: selectedVariant.value.sku,
        originalPrice: selectedVariant.value.price,
        price: selectedVariant.value.salePrice || selectedVariant.value.price,
        thumbnail: pickerProduct.value.thumbnail,
        brandId: pickerProduct.value.brandId || null,
        categoryId: pickerProduct.value.categoryId || null,
        warrantyMonths: 6,
    })
    showVariantPicker.value = false
    serialFoundResult.value = null
    removeCoupon()
}

async function removeItem(idx) {
    const item = cart.value[idx]
    // Release hold
    try { await api.delete('/serials/' + item.serialId + '/hold') } catch (e) { }
    cart.value.splice(idx, 1)
    removeCoupon()
}

async function clearCart() {
    if (currentTab.value.cart.length === 0) return
    if (!confirm('Xóa toàn bộ giỏ hàng? Các máy đang giữ chỗ sẽ được mở khóa ngay.')) return
    await releaseCurrentTabHolds()
    currentTab.value.cart = []
    currentTab.value.orderCode = null
    currentTab.value.holdOrderId = null
    currentTab.value.expiresAt = null
    removeCoupon()
}

async function releaseCurrentTabHolds() {
    const tab = currentTab.value
    // Release cart holds
    await Promise.all(tab.cart.map(i =>
        api.delete('/serials/' + i.serialId + '/hold').catch(() => { })
    ))
    // Hủy draft order nếu có
    if (tab.holdOrderId) {
        try { await api.delete('/orders/pos/' + tab.holdOrderId + '/hold') } catch (e) { }
    }
}

// ===== COUPON =====
async function applyCoupon() {
    if (!couponCode.value.trim()) return
    applyingCoupon.value = true
    couponError.value = ''
    try {
        const tab = currentTab.value
        // Lấy brandId và categoryId từ các item trong giỏ
        const brandIds = [...new Set(tab.cart.map(i => i.brandId).filter(v => v != null))].map(Number)
        const categoryIds = [...new Set(tab.cart.map(i => i.categoryId).filter(v => v != null))].map(Number)
        const res = await api.post('/coupons/validate', {
            code: couponCode.value.trim(),
            orderAmount: subtotal.value,
            userId: tab.selectedCustomer?.id || null,
            brandIds: brandIds.length > 0 ? brandIds : null,
            categoryIds: categoryIds.length > 0 ? categoryIds : null,
        })
        const data = res.data.data
        appliedCoupon.value = {
            code: couponCode.value.trim().toUpperCase(),
            discount: data.discount,
            couponType: data.couponType || 'GENERAL',
            brandId: data.brandId || null,
            categoryId: data.categoryId || null,
        }
    } catch (e) { couponError.value = e.response?.data?.message || 'Mã không hợp lệ' }
    finally { applyingCoupon.value = false }
}

function removeCoupon() { appliedCoupon.value = null; couponError.value = '' }

// ===== KHÁCH HÀNG =====
function searchCustomer() {
    clearTimeout(customerTimer)
    customerSuggestions.value = []
    if (customerPhone.value.length < 2) return
    customerSearching.value = true
    customerTimer = setTimeout(async () => {
        try {
            // Tìm theo SĐT nếu có chữ số, tìm theo tên nếu có chữ
            const q = customerPhone.value.trim()
            const isPhone = /[0-9]/.test(q)
            const params = isPhone
                ? { phone: q, size: 8 }
                : { keyword: q, size: 8 }
            const res = await api.get('/users/search', { params })
            customerSuggestions.value = res.data.data?.content || []
        } catch (e) { console.error(e) }
        finally { customerSearching.value = false }
    }, 350)
}

function selectCustomer(c) {
    selectedCustomer.value = c
    customerPhone.value = c.phone
    customerSuggestions.value = []
    customerFocused.value = false
    showCustomerModal.value = false
}

function clearCustomer() {
    selectedCustomer.value = null
    customerPhone.value = ''
    customerSuggestions.value = []
}

function onCustomerBlur() {
    // Delay để mousedown trên dropdown kịp fire
    setTimeout(() => { customerFocused.value = false }, 200)
}

function openCustomerModal() {
    const q = customerPhone.value.trim()
    const isPhone = /^[0-9+]/.test(q)
    customerForm.value = {
        phone: isPhone ? q : '',
        fullName: isPhone ? '' : q,
        email: ''
    }
    customerFound.value = null
    customerFormError.value = ''
    customerFocused.value = false
    showCustomerModal.value = true
}

async function lookupByPhone() {
    if (!customerForm.value.phone) return
    try {
        const res = await api.get('/users/search', { params: { phone: customerForm.value.phone, size: 1 } })
        const list = res.data.data?.content || []
        customerFound.value = list.length > 0 ? list[0] : null
        if (customerFound.value) {
            customerForm.value.fullName = customerFound.value.fullName
            customerForm.value.email = customerFound.value.email || ''
        }
    } catch (e) { console.error(e) }
}

async function saveCustomer() {
    if (!customerForm.value.phone || !customerForm.value.fullName) {
        customerFormError.value = 'Vui lòng nhập SĐT và họ tên'; return
    }
    savingCustomer.value = true
    customerFormError.value = ''
    try {
        const res = customerFound.value
            ? await api.put('/users/' + customerFound.value.id, customerForm.value)
            : await api.post('/users/pos', customerForm.value)
        selectCustomer(res.data.data)
    } catch (e) { customerFormError.value = e.response?.data?.message || 'Lỗi lưu khách hàng' }
    finally { savingCustomer.value = false }
}

// ===== THANH TOÁN =====
function buildPayload() {
    const tab = currentTab.value
    return {
        items: tab.cart.map(i => ({ variantId: i.variantId, serialId: i.serialId, quantity: 1, warrantyMonths: i.warrantyMonths || 6 })),
        customerId: tab.selectedCustomer?.id || null,
        customerName: tab.selectedCustomer?.fullName || 'Khách vãng lai',
        customerPhone: tab.selectedCustomer?.phone || tab.customerPhone || '',
        paymentMethod: tab.paymentMethod === 'SPLIT' ? 'BANK_TRANSFER' : tab.paymentMethod,
        cashAmount: tab.paymentMethod === 'SPLIT' ? splitCash.value : null,
        couponCode: tab.appliedCoupon?.code || null,
        channel: 'POS',
    }
}

function validatePhone() {
    if (!selectedCustomer.value?.phone && !customerPhone.value) {
        alert('Vui lòng nhập số điện thoại khách hàng trước khi thanh toán!')
        return false
    }
    return true
}

async function checkout() {
    if (cart.value.length === 0) return
    if (!validatePhone()) return

    // Validate tiền mặt
    if (paymentMethod.value === 'CASH') {
        if (!cashGiven.value || cashGiven.value <= 0) {
            alert('Vui lòng nhập số tiền khách đưa!')
            return
        }
        if (cashGiven.value < finalAmount.value) {
            alert('Tiền khách đưa chưa đủ! Còn thiếu ' + formatPrice(finalAmount.value - cashGiven.value))
            return
        }
    }

    processing.value = true
    try {
        const res = await api.post('/orders/pos', buildPayload())
        lastOrder.value = res.data.data
        showReceipt.value = true
    } catch (e) { alert(e.response?.data?.message || 'Lỗi tạo đơn hàng') }
    finally { processing.value = false }
}

// holdOrder removed - dùng tab system thay thế

async function checkoutHold(hold) {
    if (!confirm('Thanh toán hóa đơn chờ #' + hold.orderCode + '?')) return
    processing.value = true
    try {
        const res = await api.post('/orders/pos/' + hold.id + '/checkout', {
            paymentMethod: paymentMethod.value
        })
        lastOrder.value = res.data.data
        showReceipt.value = true
        holds.value = holds.value.filter(h => h.id !== hold.id)
        showHolds.value = false
    } catch (e) { alert(e.response?.data?.message || 'Lỗi thanh toán') }
    finally { processing.value = false }
}

async function cancelHold(hold) {
    if (!confirm('Hủy hóa đơn chờ #' + hold.orderCode + '?')) return
    try {
        await api.delete('/orders/pos/' + hold.id + '/hold')
        holds.value = holds.value.filter(h => h.id !== hold.id)
    } catch (e) { alert(e.response?.data?.message || 'Lỗi hủy') }
}

async function loadHolds() {
    try {
        const res = await api.get('/orders/pos/holds')
        // Chỉ dùng để sync lại từ server nếu cần
        const serverHolds = res.data.data || []
        // Tạo tabs từ server holds nếu tabs đang trống
        if (tabs.value.length === 1 && tabs.value[0].cart.length === 0 && serverHolds.length > 0) {
            // có thể restore sau
        }
    } catch (e) {
        console.warn('loadHolds:', e.response?.status, e.response?.data?.message || e.message)
    }
}

async function newTransaction() {
    const tab = currentTab.value
    // Release tất cả hold còn lại trong tab hiện tại
    await Promise.all(tab.cart.map(i =>
        api.delete('/serials/' + i.serialId + '/hold').catch(() => { })
    ))
    // Reset tab hiện tại
    Object.assign(tab, createEmptyTab())
    lastOrder.value = null
    showReceipt.value = false
    cashGiven.value = 0
    splitCash.value = 0
    vnpayUrl.value = ''
    searchQuery.value = ''
    products.value = []
    serialError.value = ''
    serialFoundResult.value = null
    // Cập nhật localStorage
    try { localStorage.setItem('pos_tabs', JSON.stringify(tabs.value)) } catch (e) { }
    nextTick(() => searchInput.value?.focus())
}

function printReceipt() {
    const el = document.getElementById('receiptContent')
    if (!el) return
    const win = window.open('', '_blank', 'width=400,height=700')
    win.document.write(`<html><head><title>Hóa đơn</title>
    <style>body{font-family:'Courier New',monospace;padding:20px;font-size:13px}</style>
    </head><body>${el.innerHTML}</body></html>`)
    win.document.close(); win.print()
}

function getHoldTabName(holdId) {
    if (!holdId || holdId === -1) {
        // Tìm tab nào đang giữ serial này
        const tab = tabs.value.find(t =>
            t.cart && t.cart.some(i => i.serialId && heldSerials.value.some(s => s.id === i.serialId))
        )
        if (tab) return tab.orderCode || ('Đơn ' + (tabs.value.indexOf(tab) + 1))
        return 'hóa đơn khác'
    }
    return 'hóa đơn #' + holdId
}

function formatExpiry(expiresAt) {
    if (!expiresAt) return '—'
    const diff = new Date(expiresAt) - new Date()
    if (diff <= 0) return 'Hết hạn'
    const mins = Math.floor(diff / 60000)
    const secs = Math.floor((diff % 60000) / 1000)
    return mins > 0 ? mins + ' phút ' + secs + 's' : secs + 's'
}

function isExpiringSoon(hold) {
    if (!hold.expiresAt) return false
    return (new Date(hold.expiresAt) - new Date()) < 2 * 60 * 1000 // < 2 phút
}

function formatPriceShort(p) {
    if (p >= 1000000) return (p / 1000000).toFixed(p % 1000000 === 0 ? 0 : 1) + 'tr'
    if (p >= 1000) return (p / 1000).toFixed(0) + 'k'
    return p.toString()
}

function formatPrice(p) {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p || 0)
}
function formatDateTime(d) {
    if (!d) return '—'
    return new Date(d).toLocaleString('vi-VN', {
        day: '2-digit', month: '2-digit', year: 'numeric',
        hour: '2-digit', minute: '2-digit', second: '2-digit'
    })
}

function formatDate(d) {
    if (!d) return '—'
    return new Date(d).toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' })
}
</script>

<style scoped>
.pos-root {
    height: 100vh;
    display: flex;
    flex-direction: column;
    background: #f0f2f5;
    font-family: 'Segoe UI', sans-serif;
    overflow: hidden;
}


/* ===== TAB BAR ===== */
.pos-tabs {
    background: #1e293b;
    border-bottom: 1px solid #334155;
    flex-shrink: 0;
}

.pos-tabs-list {
    display: flex;
    align-items: stretch;
    overflow-x: auto;
    padding: 0 8px;
    gap: 2px;
    min-height: 38px;
}

.pos-tabs-list::-webkit-scrollbar {
    height: 3px;
}

.pos-tabs-list::-webkit-scrollbar-thumb {
    background: #475569;
    border-radius: 2px;
}

.pos-tab {
    display: flex;
    align-items: center;
    gap: 6px;
    padding: 0 12px;
    background: #334155;
    border: none;
    color: #94a3b8;
    font-size: 12px;
    cursor: pointer;
    border-radius: 6px 6px 0 0;
    margin-top: 4px;
    min-width: 120px;
    max-width: 180px;
    position: relative;
    transition: all .15s;
    white-space: nowrap;
}

.pos-tab:hover {
    background: #475569;
    color: #e2e8f0;
}

.pos-tab.active {
    background: #f0f2f5;
    color: #1e293b;
    font-weight: 600;
}

.pos-tab.expiring {
    border-top: 2px solid #ef4444;
    animation: tab-blink 1s infinite;
}

@keyframes tab-blink {
    50% {
        background: #450a0a;
        color: #fca5a5;
    }
}

.pos-tab-label {
    flex: 1;
    display: flex;
    align-items: center;
    gap: 4px;
    overflow: hidden;
}

.pos-tab-count {
    background: #3b82f6;
    color: white;
    border-radius: 10px;
    padding: 0 5px;
    font-size: 10px;
    font-weight: 700;
}

.pos-tab-timer {
    font-size: 10px;
    color: #94a3b8;
    font-family: monospace;
}

.pos-tab.active .pos-tab-timer {
    color: #64748b;
}

.pos-tab-close {
    background: none;
    border: none;
    color: #94a3b8;
    cursor: pointer;
    font-size: 12px;
    padding: 0 2px;
    line-height: 1;
}

.pos-tab-close:hover {
    color: #ef4444;
}

.pos-tab-add {
    padding: 0 14px;
    background: none;
    border: none;
    color: #64748b;
    font-size: 20px;
    cursor: pointer;
    border-radius: 6px 6px 0 0;
    margin-top: 4px;
    transition: all .15s;
}

.pos-tab-add:hover {
    background: #334155;
    color: white;
}

.pos-tab-max {
    color: #475569;
    font-size: 11px;
    padding: 0 8px;
    align-self: center;
}

/* TOPBAR */
.pos-topbar {
    height: 50px;
    background: #1e293b;
    color: white;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 16px;
    flex-shrink: 0;
}

.pos-logo {
    font-weight: 700;
    font-size: 15px;
    letter-spacing: 1px;
}

.pos-date {
    font-size: 12px;
    color: #94a3b8;
    margin-left: 16px;
}

.pos-topbar-left,
.pos-topbar-right {
    display: flex;
    align-items: center;
    gap: 12px;
}

/* MAIN */
.pos-main {
    flex: 1;
    display: flex;
    overflow: hidden;
}

/* LEFT */
.pos-left {
    flex: 1;
    display: flex;
    flex-direction: column;
    border-right: 1px solid #e2e8f0;
    background: white;
    overflow: hidden;
}

.pos-search-bar {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 12px 16px;
    border-bottom: 1px solid #e2e8f0;
    background: #f8fafc;
}

.pos-search-icon {
    font-size: 16px;
}

.pos-search-input {
    flex: 1;
    border: none;
    background: transparent;
    font-size: 14px;
    outline: none;
    color: #1e293b;
}

.pos-search-clear {
    border: none;
    background: none;
    color: #94a3b8;
    cursor: pointer;
    font-size: 14px;
    padding: 0 4px;
}

.pos-search-clear:hover {
    color: #e74c3c;
}

.pos-scan-btn {
    display: flex;
    align-items: center;
    gap: 5px;
    border: none;
    background: #3b82f6;
    color: white;
    font-size: 12px;
    font-weight: 600;
    padding: 5px 10px;
    border-radius: 6px;
    cursor: pointer;
    flex-shrink: 0;
    transition: background .15s;
}

.pos-scan-btn:hover {
    background: #2563eb;
}

.pos-serial-error {
    padding: 8px 16px;
    background: #fef2f2;
    color: #dc2626;
    font-size: 13px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    border-bottom: 1px solid #fecaca;
}

.pos-state {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 12px;
    color: #94a3b8;
}

.pos-state-icon {
    font-size: 40px;
}

.pos-state-text {
    font-size: 14px;
}

.pos-products {
    flex: 1;
    overflow-y: auto;
    padding: 12px;
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
    gap: 10px;
    align-content: start;
}

.pos-product-card {
    border: 1.5px solid #e2e8f0;
    border-radius: 8px;
    overflow: hidden;
    cursor: pointer;
    transition: all .15s;
    background: white;
}

.pos-product-card:hover {
    border-color: #3b82f6;
    box-shadow: 0 4px 12px rgba(59, 130, 246, .15);
    transform: translateY(-2px);
}

.pos-product-img {
    width: 100%;
    height: 100px;
    object-fit: contain;
    background: #f8fafc;
    padding: 8px;
}

.pos-product-info {
    padding: 8px;
}

.pos-product-name {
    font-size: 12px;
    font-weight: 600;
    line-height: 1.3;
    margin-bottom: 4px;
    color: #1e293b;
}

.pos-product-meta {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 4px;
}

.pos-brand {
    font-size: 10px;
    background: #f1f5f9;
    color: #64748b;
    padding: 1px 6px;
    border-radius: 4px;
}

.pos-price {
    font-size: 11px;
    color: #e74c3c;
    font-weight: 700;
}

.pos-product-stock {
    font-size: 10px;
}

.pos-stock-ok {
    color: #22c55e;
}

.pos-stock-empty {
    color: #94a3b8;
}

/* RIGHT */
.pos-right {
    width: 360px;
    flex-shrink: 0;
    display: flex;
    flex-direction: column;
    background: #f8fafc;
    overflow-y: auto;
    padding: 12px;
    gap: 10px;
}

.pos-section {
    background: white;
    border-radius: 8px;
    padding: 12px;
    border: 1px solid #e2e8f0;
}

.pos-section-title {
    font-size: 12px;
    font-weight: 700;
    color: #64748b;
    text-transform: uppercase;
    letter-spacing: .5px;
    margin-bottom: 8px;
    display: flex;
    align-items: center;
    gap: 6px;
}

.pos-cart-count {
    background: #3b82f6;
    color: white;
    border-radius: 10px;
    padding: 0 6px;
    font-size: 10px;
}

.pos-customer-selected {
    display: flex;
    align-items: center;
    justify-content: space-between;
    background: #f0fdf4;
    border: 1px solid #bbf7d0;
    border-radius: 6px;
    padding: 10px 12px;
}

.pos-customer-name {
    font-weight: 600;
    font-size: 13px;
    color: #166534;
}

.pos-customer-phone {
    font-size: 11px;
    color: #16a34a;
    display: block;
}

.pos-customer-email {
    font-size: 10px;
    color: #64748b;
    display: block;
}

.pos-customer-wrap {
    position: relative;
}

.pos-input-wrap {
    position: relative;
    flex: 1;
}

.pos-customer-input-row {
    display: flex;
    align-items: center;
    gap: 6px;
    border: 1px solid #e2e8f0;
    border-radius: 6px;
    padding: 6px 10px;
    background: white;
    transition: .15s;
}

.pos-customer-input-row:focus-within {
    border-color: #3b82f6;
    box-shadow: 0 0 0 2px rgba(59, 130, 246, .1);
}

.pos-input-icon {
    font-size: 13px;
    flex-shrink: 0;
}

.pos-customer-input {
    flex: 1;
    border: none;
    outline: none;
    font-size: 13px;
    background: transparent;
    color: #1e293b;
}

.pos-input-spinner {
    width: 14px;
    height: 14px;
    border: 2px solid #e2e8f0;
    border-top-color: #3b82f6;
    border-radius: 50%;
    animation: spin .7s linear infinite;
    flex-shrink: 0;
}

.pos-customer-dropdown {
    position: absolute;
    top: calc(100% + 4px);
    left: 0;
    right: 0;
    background: white;
    border: 1px solid #e2e8f0;
    border-radius: 8px;
    box-shadow: 0 8px 24px rgba(0, 0, 0, .12);
    z-index: 200;
    overflow: hidden;
}

.pos-customer-item {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 10px 12px;
    cursor: pointer;
    transition: .1s;
}

.pos-customer-item:hover {
    background: #f8fafc;
}

.pos-customer-item-avatar {
    width: 32px;
    height: 32px;
    border-radius: 50%;
    background: #3b82f6;
    color: white;
    display: flex;
    align-items: center;
    justify-content: center;
    font-weight: 700;
    font-size: 13px;
    flex-shrink: 0;
}

.pos-customer-item-info {
    flex: 1;
    min-width: 0;
}

.pos-customer-item-name {
    font-size: 13px;
    font-weight: 600;
    color: #1e293b;
}

.pos-customer-item-meta {
    font-size: 11px;
    color: #64748b;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
}

.pos-customer-item-select {
    font-size: 11px;
    color: #3b82f6;
    font-weight: 600;
    flex-shrink: 0;
}

.pos-customer-not-found {
    padding: 10px 12px;
    font-size: 12px;
    color: #94a3b8;
    text-align: center;
}

.pos-customer-create {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 10px 12px;
    border-top: 1px solid #f1f5f9;
    cursor: pointer;
    font-size: 12px;
    color: #3b82f6;
    font-weight: 600;
    background: #f8fafc;
}

.pos-customer-create:hover {
    background: #eff6ff;
}

.pos-customer-create-hint {
    font-size: 11px;
    color: #64748b;
    font-weight: 400;
}

.pos-cart-empty {
    text-align: center;
    color: #94a3b8;
    font-size: 13px;
    padding: 20px 0;
}

.pos-cart-items {
    display: flex;
    flex-direction: column;
    gap: 8px;
}

.pos-cart-item {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    padding: 8px;
    background: #f8fafc;
    border-radius: 6px;
    border: 1px solid #e2e8f0;
}

.pos-cart-item-name {
    font-size: 12px;
    font-weight: 600;
    color: #1e293b;
}

.pos-cart-item-variant {
    font-size: 11px;
    color: #64748b;
}

.pos-serial-tag {
    font-size: 10px;
    font-family: monospace;
    background: #dbeafe;
    color: #1d4ed8;
    padding: 1px 6px;
    border-radius: 3px;
    display: inline-block;
    margin-top: 2px;
}

.pos-warranty-row {
    display: flex;
    align-items: center;
    gap: 3px;
    margin-top: 4px;
    flex-wrap: wrap;
}

.pos-warranty-label {
    font-size: 10px;
    color: #64748b;
}

.pos-warranty-btn {
    font-size: 9px;
    padding: 2px 5px;
    border: 1px solid #cbd5e1;
    border-radius: 3px;
    background: #f8fafc;
    cursor: pointer;
    color: #475569;
    line-height: 1.2;
}

.pos-warranty-btn.active {
    background: #3b82f6;
    border-color: #2563eb;
    color: white;
}

.pos-warranty-fee {
    font-size: 10px;
    color: #2563eb;
    display: block;
    margin-top: 2px;
}

.pos-cart-item-right {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    gap: 4px;
}

.pos-cart-item-price {
    font-size: 13px;
    font-weight: 700;
    color: #e74c3c;
}

.pos-coupon-applied {
    display: flex;
    align-items: center;
    justify-content: space-between;
    background: #f0fdf4;
    border: 1px solid #bbf7d0;
    border-radius: 6px;
    padding: 6px 10px;
    font-size: 12px;
    color: #166534;
}

.pos-coupon-row {
    display: flex;
    gap: 8px;
}

.pos-error {
    font-size: 11px;
    color: #e74c3c;
    margin-top: 4px;
}

.pos-summary-row {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    font-size: 13px;
    color: #64748b;
    margin-bottom: 4px;
}

.pos-summary-item-row {
    display: flex;
    flex-wrap: wrap;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 8px;
}

.pos-discount {
    color: #22c55e;
}

.pos-summary-total {
    display: flex;
    justify-content: space-between;
    font-weight: 700;
    font-size: 15px;
    color: #1e293b;
    border-top: 1px solid #e2e8f0;
    margin-top: 6px;
    padding-top: 6px;
}

.pos-total-amount {
    color: #e74c3c;
    font-size: 18px;
}

.pos-payment-methods {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 6px;
}

.pos-payment-btn {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 2px;
    padding: 8px;
    border: 1.5px solid #e2e8f0;
    border-radius: 6px;
    background: white;
    cursor: pointer;
    font-size: 11px;
    transition: all .15s;
}

.pos-payment-btn.active {
    border-color: #3b82f6;
    background: #eff6ff;
    color: #1d4ed8;
    font-weight: 600;
}

.pos-payment-icon {
    font-size: 16px;
}

.pos-checkout-btn {
    width: 100%;
    padding: 14px;
    background: #16a34a;
    color: white;
    border: none;
    border-radius: 8px;
    font-size: 15px;
    font-weight: 700;
    cursor: pointer;
    transition: background .15s;
}

.pos-checkout-btn:hover:not(:disabled) {
    background: #15803d;
}

.pos-checkout-btn:disabled {
    background: #9ca3af;
    cursor: not-allowed;
}

.pos-clear-btn {
    width: 100%;
    padding: 8px;
    background: transparent;
    color: #ef4444;
    border: 1px solid #fecaca;
    border-radius: 6px;
    font-size: 12px;
    cursor: pointer;
}

.pos-clear-btn:disabled {
    opacity: .4;
    cursor: not-allowed;
}

.pos-input {
    width: 100%;
    padding: 7px 10px;
    border: 1px solid #e2e8f0;
    border-radius: 6px;
    font-size: 13px;
    outline: none;
}

.pos-input:focus {
    border-color: #3b82f6;
}

.pos-dropdown {
    position: absolute;
    top: 100%;
    left: 0;
    right: 0;
    background: white;
    border: 1px solid #e2e8f0;
    border-radius: 6px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, .1);
    z-index: 100;
}

.pos-dropdown-item {
    padding: 8px 12px;
    font-size: 12px;
    cursor: pointer;
    border-bottom: 1px solid #f1f5f9;
}

.pos-dropdown-item:hover {
    background: #f8fafc;
}

.pos-btn {
    padding: 7px 14px;
    border-radius: 6px;
    border: none;
    cursor: pointer;
    font-size: 13px;
    font-weight: 500;
    transition: all .15s;
}

.pos-btn-sm {
    padding: 5px 10px;
    font-size: 12px;
}

.pos-btn-primary {
    background: #3b82f6;
    color: white;
}

.pos-btn-primary:hover:not(:disabled) {
    background: #2563eb;
}

.pos-btn-primary:disabled {
    background: #9ca3af;
    cursor: not-allowed;
}

.pos-btn-secondary {
    background: #f1f5f9;
    color: #475569;
}

.pos-btn-ghost {
    background: transparent;
    color: #94a3b8;
    border: 1px solid #334155;
    font-size: 12px;
}

.pos-btn-ghost:hover {
    color: white;
    border-color: #94a3b8;
}

.pos-btn-icon {
    background: none;
    border: none;
    cursor: pointer;
    color: #94a3b8;
    font-size: 14px;
    padding: 2px 6px;
}

.pos-btn-icon:hover {
    color: #e74c3c;
}

/* MODAL */
.pos-modal-overlay {
    position: fixed;
    inset: 0;
    background: rgba(0, 0, 0, .5);
    display: flex;
    align-items: center;
    justify-content: center;
    z-index: 1000;
}

.pos-modal {
    background: white;
    border-radius: 12px;
    width: 580px;
    max-height: 85vh;
    display: flex;
    flex-direction: column;
    overflow: hidden;
}

.pos-modal-sm {
    width: 400px;
}

.pos-modal-receipt {
    width: 380px;
}

.pos-modal-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 16px;
    border-bottom: 1px solid #e2e8f0;
}

.pos-modal-title-wrap {
    display: flex;
    align-items: center;
    gap: 12px;
}

.pos-modal-title {
    font-size: 15px;
    font-weight: 700;
    color: #1e293b;
}

.pos-modal-subtitle {
    font-size: 12px;
    color: #64748b;
}

.pos-modal-body {
    flex: 1;
    overflow-y: auto;
    padding: 16px;
}

.pos-modal-footer {
    padding: 12px 16px;
    border-top: 1px solid #e2e8f0;
    display: flex;
    justify-content: flex-end;
    gap: 8px;
}

.pos-picker-section {
    margin-bottom: 16px;
}

.pos-picker-label {
    font-size: 12px;
    font-weight: 700;
    color: #3b82f6;
    text-transform: uppercase;
    letter-spacing: .5px;
    margin-bottom: 8px;
}

.pos-variant-list {
    display: flex;
    flex-direction: column;
    gap: 6px;
}

.pos-variant-btn {
    width: 100%;
    padding: 10px 12px;
    border: 1.5px solid #e2e8f0;
    border-radius: 6px;
    background: white;
    cursor: pointer;
    text-align: left;
    transition: all .15s;
}

.pos-variant-btn.active {
    border-color: #3b82f6;
    background: #eff6ff;
}

.pos-btn-disabled {
    opacity: .4;
    cursor: not-allowed !important;
}

.pos-variant-info {
    font-size: 13px;
    font-weight: 600;
    color: #1e293b;
    margin-bottom: 4px;
}

.pos-variant-meta {
    display: flex;
    gap: 12px;
    font-size: 12px;
}

.pos-variant-price {
    color: #e74c3c;
    font-weight: 700;
}

.pos-serial-list {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 6px;
    max-height: 200px;
    overflow-y: auto;
}

.pos-serial-btn {
    padding: 8px 10px;
    border: 1.5px solid #e2e8f0;
    border-radius: 6px;
    background: white;
    cursor: pointer;
    text-align: left;
    transition: all .15s;
}

.pos-serial-btn.active {
    border-color: #3b82f6;
    background: #eff6ff;
}

.pos-serial-number {
    display: block;
    font-family: monospace;
    font-size: 12px;
    font-weight: 700;
    color: #1e293b;
}

.pos-serial-date {
    font-size: 10px;
    color: #94a3b8;
}

.pos-state-sm {
    font-size: 12px;
    color: #94a3b8;
    padding: 8px 0;
}

.pos-form-group {
    margin-bottom: 12px;
}

.pos-form-group label {
    display: block;
    font-size: 12px;
    font-weight: 600;
    color: #64748b;
    margin-bottom: 4px;
}

.pos-info-box {
    background: #eff6ff;
    border: 1px solid #bfdbfe;
    border-radius: 6px;
    padding: 8px 10px;
    font-size: 12px;
    color: #1d4ed8;
    display: flex;
    align-items: center;
}

.pos-receipt-header {
    background: #16a34a;
    padding: 16px;
    text-align: center;
}

.pos-receipt-success {
    color: white;
    font-size: 18px;
    font-weight: 700;
}

.pos-receipt {
    font-family: 'Courier New', monospace;
    font-size: 13px;
}

.pos-receipt-store {
    text-align: center;
    font-size: 18px;
    font-weight: 700;
    margin-bottom: 2px;
}

.pos-receipt-sub {
    text-align: center;
    color: #64748b;
    font-size: 11px;
    margin-bottom: 10px;
}

.pos-receipt-info {
    font-size: 12px;
    line-height: 1.8;
    margin-bottom: 8px;
}

.pos-receipt-divider {
    border: none;
    border-top: 1px dashed #cbd5e1;
    margin: 8px 0;
}

.pos-receipt-item {
    margin-bottom: 8px;
}

.pos-receipt-item-name {
    font-weight: 700;
    font-size: 12px;
}

.pos-receipt-item-detail {
    font-size: 11px;
    color: #64748b;
    display: flex;
    gap: 12px;
}

.pos-receipt-serial {
    color: #3b82f6;
    font-family: monospace;
}

.pos-receipt-serial-line {
    font-size: 10px;
    color: #3b82f6;
    font-family: monospace;
    margin-bottom: 4px;
}

.pos-receipt-item-price {
    display: flex;
    justify-content: space-between;
    font-size: 12px;
}

.pos-receipt-row {
    display: flex;
    justify-content: space-between;
    font-size: 12px;
    margin-bottom: 2px;
}

.pos-receipt-discount {
    color: #16a34a;
}

.pos-receipt-total {
    display: flex;
    justify-content: space-between;
    font-size: 15px;
    font-weight: 700;
    color: #e74c3c;
    border-top: 1px dashed #cbd5e1;
    padding-top: 6px;
    margin-top: 4px;
}

.pos-spinner {
    width: 28px;
    height: 28px;
    border: 3px solid #e2e8f0;
    border-top-color: #3b82f6;
    border-radius: 50%;
    animation: spin .7s linear infinite;
}

.pos-spinner-sm {
    display: inline-block;
    width: 16px;
    height: 16px;
    border: 2px solid rgba(255, 255, 255, .4);
    border-top-color: white;
    border-radius: 50%;
    animation: spin .7s linear infinite;
    vertical-align: middle;
    margin-right: 6px;
}

@keyframes spin {
    to {
        transform: rotate(360deg);
    }
}

.pos-vnpay-wrap {
    margin-top: 10px;
    padding: 10px;
    background: #f0f6ff;
    border-radius: 8px;
    border: 1px solid #bfdbfe;
}

.pos-vnpay-desc {
    font-size: 11px;
    color: #64748b;
    margin-bottom: 8px;
}

.pos-vnpay-btn {
    width: 100%;
    padding: 10px;
    background: #e74c3c;
    color: white;
    border: none;
    border-radius: 6px;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
}

.pos-vnpay-btn:hover:not(:disabled) {
    background: #c0392b;
}

.pos-vnpay-btn:disabled {
    background: #9ca3af;
    cursor: not-allowed;
}

.pos-vnpay-link-wrap {
    display: flex;
    gap: 6px;
    margin-top: 8px;
}

.pos-vnpay-open {
    flex: 1;
    padding: 8px;
    background: #16a34a;
    color: white;
    border-radius: 6px;
    font-size: 12px;
    font-weight: 600;
    text-align: center;
    text-decoration: none;
}

.pos-vnpay-open:hover {
    background: #15803d;
    color: white;
}

.pos-vnpay-copy {
    padding: 8px 12px;
    background: white;
    border: 1px solid #e2e8f0;
    border-radius: 6px;
    font-size: 12px;
    cursor: pointer;
    font-weight: 600;
    color: #475569;
}

.pos-vnpay-copy:hover {
    background: #f1f5f9;
}

.pos-qr-wrap {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 10px;
    background: #f8fafc;
    border: 1px solid #e2e8f0;
    border-radius: 8px;
    margin-top: 8px;
}

.pos-qr-img {
    width: 90px;
    height: 90px;
    border-radius: 4px;
    border: 1px solid #e2e8f0;
    flex-shrink: 0;
}

.pos-qr-info {
    flex: 1;
    min-width: 0;
}

.pos-qr-bank {
    font-size: 12px;
    font-weight: 700;
    color: #1e293b;
    letter-spacing: 1px;
}

.pos-qr-account {
    font-size: 12px;
    font-family: monospace;
    color: #64748b;
}

.pos-qr-name {
    font-size: 11px;
    color: #94a3b8;
}

.pos-qr-amount {
    font-size: 15px;
    font-weight: 700;
    color: #e74c3c;
    margin-top: 4px;
}

.pos-split-payment {
    margin-top: 10px;
    padding-top: 10px;
    border-top: 1px solid #e2e8f0;
}

.pos-split-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
    margin-bottom: 8px;
}

.pos-split-row label {
    font-size: 12px;
    font-weight: 600;
    color: #64748b;
    width: 100px;
    flex-shrink: 0;
}

.pos-split-input {
    text-align: right;
    font-weight: 700;
}

.pos-split-transfer {
    background: #f0fdf4;
    padding: 8px 10px;
    border-radius: 6px;
}

.pos-split-amount {
    font-size: 14px;
    font-weight: 700;
    color: #16a34a;
}


/* Cash calculation */
.pos-cash-section {
    margin-top: 10px;
    padding-top: 10px;
    border-top: 1px solid #e2e8f0;
}

.pos-cash-row {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 8px;
}

.pos-cash-label {
    font-size: 12px;
    font-weight: 600;
    color: #64748b;
    white-space: nowrap;
    width: 96px;
    flex-shrink: 0;
}

.pos-cash-input {
    flex: 1;
    padding: 7px 10px;
    border: 1.5px solid #3b82f6;
    border-radius: 6px;
    font-size: 14px;
    font-weight: 600;
    outline: none;
    text-align: right;
    color: #1e293b;
}

.pos-cash-presets {
    display: flex;
    gap: 4px;
    margin-bottom: 8px;
    flex-wrap: wrap;
}

.pos-cash-preset {
    padding: 4px 10px;
    border: 1px solid #e2e8f0;
    border-radius: 4px;
    background: white;
    font-size: 11px;
    cursor: pointer;
    font-weight: 600;
    color: #475569;
    transition: all .15s;
}

.pos-cash-preset:hover {
    border-color: #3b82f6;
    color: #3b82f6;
}

.pos-cash-preset.active {
    background: #3b82f6;
    color: white;
    border-color: #3b82f6;
}

.pos-cash-result {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 8px 10px;
    border-radius: 6px;
    font-size: 13px;
    font-weight: 600;
}

.pos-cash-change {
    background: #f0fdf4;
    color: #16a34a;
}

.pos-cash-short {
    background: #fef2f2;
    color: #dc2626;
}

.pos-cash-amount {
    font-size: 16px;
}

/* Summary chi tiết */
.pos-summary-item-row {
    padding: 6px 0;
    border-bottom: 1px dashed #f1f5f9;
}

.pos-summary-item-name {
    font-size: 12px;
    font-weight: 600;
    color: #1e293b;
}

.pos-summary-item-variant {
    font-weight: 400;
    color: #94a3b8;
}

.pos-summary-item-prices {
    display: flex;
    justify-content: flex-end;
    align-items: center;
    gap: 6px;
    margin-top: 2px;
}

.pos-summary-old {
    font-size: 10px;
    color: #94a3b8;
    text-decoration: line-through;
}

.pos-summary-item-price {
    font-size: 13px;
    font-weight: 700;
    color: #1e293b;
}

.pos-summary-item-discount {
    display: flex;
    justify-content: space-between;
    font-size: 11px;
    color: #16a34a;
    margin-top: 1px;
}

.pos-summary-divider {
    border: none;
    border-top: 1px solid #e2e8f0;
    margin: 6px 0;
}

.pos-cart-item-saved {
    font-size: 10px;
    color: #16a34a;
    text-align: right;
}

/* Receipt chi tiết */
.pos-receipt-price-row {
    display: flex;
    justify-content: space-between;
    font-size: 11px;
    padding: 1px 0;
}

.pos-receipt-old {
    color: #94a3b8;
    text-decoration: line-through;
}

.pos-receipt-item-saved {
    color: #16a34a;
}

.pos-product-prices {
    display: flex;
    align-items: center;
    gap: 4px;
    flex-wrap: wrap;
}

.pos-variant-prices {
    display: flex;
    align-items: center;
    gap: 6px;
}

.pos-variant-price-sale {
    color: #e74c3c;
    font-weight: 700;
    font-size: 12px;
}

.pos-variant-price-old {
    color: #94a3b8;
    font-size: 11px;
    text-decoration: line-through;
}

.pos-variant-price {
    color: #e74c3c;
    font-weight: 700;
}

/* Cart item price */
.pos-cart-item-sale-row {
    display: flex;
    align-items: center;
    gap: 4px;
    margin-top: 3px;
    flex-wrap: wrap;
}

.pos-cart-price-old {
    font-size: 11px;
    color: #94a3b8;
    text-decoration: line-through;
}

.pos-cart-price-arrow {
    font-size: 10px;
    color: #94a3b8;
}

.pos-cart-item-price-sale {
    font-size: 13px;
    font-weight: 700;
    color: #e74c3c;
}

.pos-cart-item-price-normal {
    font-size: 13px;
    font-weight: 700;
    color: #1e293b;
    margin-top: 3px;
}

.pos-cart-discount-tag {
    font-size: 9px;
    background: #fee2e2;
    color: #dc2626;
    border-radius: 3px;
    padding: 1px 4px;
    font-weight: 700;
}

/* Summary */
.pos-summary-item-row {
    margin-bottom: 8px;
}

.pos-summary-item-left {
    flex: 1;
}

.pos-summary-item-name {
    font-size: 12px;
    font-weight: 600;
    color: #1e293b;
}

.pos-summary-item-variant {
    font-size: 10px;
    color: #94a3b8;
}

.pos-summary-item-right {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
}

.pos-summary-old {
    font-size: 10px;
    color: #94a3b8;
    text-decoration: line-through;
}

.pos-summary-item-price {
    font-size: 13px;
    font-weight: 700;
    color: #1e293b;
}

.pos-summary-item-discount-row {
    display: flex;
    justify-content: space-between;
    font-size: 11px;
    color: #16a34a;
    padding-left: 8px;
    margin-top: 1px;
    margin-bottom: 6px;
}

.pos-receipt-discount-row {
    display: flex;
    justify-content: space-between;
    font-size: 11px;
    color: #16a34a;
    padding-left: 8px;
    margin-bottom: 4px;
}

.pos-summary-item-saved {
    font-weight: 600;
}

.pos-summary-divider {
    border: none;
    border-top: 1px dashed #e2e8f0;
    margin: 8px 0;
}

/* Receipt */
.pos-receipt-price-row {
    display: flex;
    justify-content: space-between;
    font-size: 11px;
    color: #64748b;
    margin-bottom: 1px;
}

.pos-receipt-old-price {
    text-decoration: line-through;
    color: #94a3b8;
}

.pos-receipt-item-saved {
    color: #16a34a;
    font-weight: 600;
}

.pos-serial-held {
    background: #fef9c3;
    border-color: #fde047;
    cursor: not-allowed;
    opacity: .8;
}

.pos-serial-held-tag {
    display: block;
    font-size: 10px;
    color: #d97706;
    font-weight: 600;
    margin-top: 2px;
}


.pos-hold-row {
    display: flex;
    gap: 8px;
    margin-bottom: 8px;
}

.pos-hold-select {
    flex: 1;
    padding: 7px 8px;
    border: 1px solid #e2e8f0;
    border-radius: 6px;
    font-size: 12px;
    background: white;
}

.pos-hold-btn {
    flex: 2;
    padding: 10px;
    background: #f59e0b;
    color: white;
    border: none;
    border-radius: 6px;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
}

.pos-hold-btn:hover:not(:disabled) {
    background: #d97706;
}

.pos-hold-btn:disabled {
    background: #9ca3af;
    cursor: not-allowed;
}

.pos-hold-count {
    position: relative;
}

.pos-hold-badge {
    background: #ef4444;
    color: white;
    border-radius: 10px;
    padding: 1px 6px;
    font-size: 10px;
    margin-left: 4px;
}

.pos-modal-holds {
    width: 560px;
    max-height: 80vh;
}

.pos-holds-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
}

.pos-hold-item {
    border: 1.5px solid #e2e8f0;
    border-radius: 8px;
    padding: 12px;
    background: #fafafa;
}

.pos-hold-item-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 6px;
}

.pos-hold-code {
    font-weight: 700;
    font-family: monospace;
    color: #1e293b;
}

.pos-hold-expires {
    font-size: 12px;
    color: #64748b;
}

.pos-expiring {
    color: #ef4444;
    font-weight: 700;
    animation: blink 1s ease-in-out infinite;
}

@keyframes blink {
    50% {
        opacity: .5;
    }
}

.pos-hold-item-info {
    display: flex;
    gap: 12px;
    font-size: 12px;
    color: #64748b;
    margin-bottom: 8px;
}

.pos-hold-items {
    background: white;
    border-radius: 6px;
    padding: 8px;
    margin-bottom: 8px;
}

.pos-hold-product {
    display: flex;
    justify-content: space-between;
    font-size: 12px;
    padding: 3px 0;
    border-bottom: 1px solid #f1f5f9;
}

.pos-hold-product:last-child {
    border-bottom: none;
}

.pos-hold-sn {
    color: #3b82f6;
    font-size: 10px;
}

.pos-hold-price {
    font-weight: 600;
    color: #e74c3c;
}

.pos-hold-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.pos-hold-actions {
    display: flex;
    gap: 6px;
}
</style>