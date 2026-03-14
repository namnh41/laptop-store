<!-- src/views/pos/POSView.vue -->
<template>
    <div class="pos-wrapper d-flex flex-column" style="height:100vh;background:#f0f2f5">

        <!-- ===== TOPBAR ===== -->
        <div class="pos-topbar d-flex align-items-center justify-content-between px-3 py-2"
            style="background:#1a1a2e;color:white;height:52px;flex-shrink:0">
            <div class="d-flex align-items-center gap-3">
                <span class="fw-bold fs-5">🖥️ Bán hàng tại quầy</span>
                <span class="badge bg-secondary">{{ new Date().toLocaleDateString('vi-VN') }}</span>
            </div>
            <div class="d-flex gap-2">
                <button class="btn btn-sm btn-outline-light" @click="$router.push('/admin/orders')">
                    📋 Đơn hàng
                </button>
                <button class="btn btn-sm btn-outline-light" @click="$router.push('/admin')">
                    ← Admin
                </button>
            </div>
        </div>

        <!-- ===== MAIN ===== -->
        <div class="d-flex flex-grow-1 overflow-hidden">

            <!-- ======= LEFT: TÌM SẢN PHẨM ======= -->
            <div class="d-flex flex-column" style="width:60%;border-right:1px solid #dee2e6;background:white">

                <!-- Search bar -->
                <div class="p-3 border-bottom">
                    <input ref="searchInput" v-model="searchQuery" class="form-control form-control-lg"
                        placeholder="🔍 Tìm laptop theo tên, thương hiệu..." @input="searchProducts">
                </div>

                <!-- Product grid -->
                <div class="flex-grow-1 overflow-auto p-3">
                    <div v-if="searching" class="text-center py-5">
                        <div class="spinner-border text-primary"></div>
                    </div>

                    <div v-else-if="products.length === 0 && searchQuery" class="text-center text-muted py-5">
                        Không tìm thấy sản phẩm
                    </div>

                    <div v-else-if="products.length === 0" class="text-center text-muted py-5">
                        <div class="fs-1">💻</div>
                        <div>Nhập tên sản phẩm để tìm kiếm</div>
                    </div>

                    <div v-else class="row g-2">
                        <div v-for="p in products" :key="p.id" class="col-md-4 col-lg-3">
                            <div class="card h-100 border product-card" style="cursor:pointer;transition:all .15s"
                                @click="selectProduct(p)">
                                <img :src="p.thumbnail || 'https://placehold.co/200x140?text=No+Image'"
                                    class="card-img-top" style="height:110px;object-fit:contain;padding:8px">
                                <div class="card-body p-2">
                                    <p class="card-title small fw-bold mb-1 lh-sm" style="font-size:0.78rem">
                                        {{ p.name }}
                                    </p>
                                    <p class="text-danger fw-bold mb-0 small">
                                        {{ formatPrice(p.basePrice) }}
                                    </p>
                                    <p class="text-muted mb-0" style="font-size:0.7rem">
                                        {{ p.variantCount }} cấu hình
                                    </p>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <!-- ======= RIGHT: GIỎ HÀNG ======= -->
            <div class="d-flex flex-column" style="width:40%;background:#fafafa">

                <!-- Khách hàng -->
                <div class="p-3 border-bottom bg-white">
                    <div class="d-flex gap-2 align-items-center">
                        <div class="flex-grow-1 position-relative">
                            <input v-model="customerPhone" class="form-control form-control-sm"
                                placeholder="📱 SĐT khách hàng" @input="searchCustomer"
                                @keydown.enter="searchCustomer(true)">
                            <!-- Dropdown gợi ý -->
                            <div v-if="customerSuggestions.length > 0"
                                class="position-absolute w-100 bg-white border rounded shadow-sm"
                                style="z-index:100;top:100%">
                                <div v-for="c in customerSuggestions" :key="c.id" class="px-3 py-2 small border-bottom"
                                    style="cursor:pointer" @click="selectCustomer(c)">
                                    <strong>{{ c.phone }}</strong> — {{ c.fullName }}
                                </div>
                            </div>
                        </div>
                        <button class="btn btn-sm btn-outline-primary" @click="openCustomerModal">
                            {{ selectedCustomer ? '✏️' : '+ Tạo' }}
                        </button>
                    </div>
                    <div v-if="selectedCustomer" class="mt-2 d-flex align-items-center justify-content-between">
                        <span class="badge bg-success">
                            👤 {{ selectedCustomer.fullName }} — {{ selectedCustomer.phone }}
                        </span>
                        <button class="btn btn-sm btn-link text-danger p-0" @click="selectedCustomer = null">✕</button>
                    </div>
                </div>

                <!-- Cart items -->
                <div class="flex-grow-1 overflow-auto p-2">
                    <div v-if="cart.length === 0" class="text-center text-muted py-5">
                        <div class="fs-2">🛒</div>
                        <div class="small">Chưa có sản phẩm</div>
                    </div>

                    <div v-for="(item, idx) in cart" :key="idx" class="card mb-2 border-0 shadow-sm">
                        <div class="card-body p-2">
                            <div class="d-flex gap-2 align-items-start">
                                <img :src="item.thumbnail || 'https://placehold.co/50x40?text=?'"
                                    style="width:50px;height:40px;object-fit:contain;flex-shrink:0">
                                <div class="flex-grow-1 min-width-0">
                                    <p class="mb-0 fw-bold" style="font-size:0.78rem;line-height:1.3">
                                        {{ item.name }}
                                    </p>
                                    <p class="mb-1 text-muted" style="font-size:0.7rem">{{ item.variantInfo }}</p>
                                    <div class="d-flex align-items-center justify-content-between">
                                        <span class="text-danger fw-bold small">{{ formatPrice(item.price) }}</span>
                                        <div class="d-flex align-items-center gap-1">
                                            <button class="btn btn-sm btn-outline-secondary p-0 px-2"
                                                @click="changeQty(idx, -1)">−</button>
                                            <span class="small fw-bold px-1">{{ item.qty }}</span>
                                            <button class="btn btn-sm btn-outline-secondary p-0 px-2"
                                                @click="changeQty(idx, 1)">+</button>
                                            <button class="btn btn-sm btn-outline-danger p-0 px-2 ms-1"
                                                @click="removeItem(idx)">🗑</button>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Tổng tiền & thanh toán -->
                <div class="border-top bg-white p-3" style="flex-shrink:0">

                    <!-- Mã giảm giá -->
                    <div class="d-flex gap-2 mb-2">
                        <input v-model="couponCode" class="form-control form-control-sm" placeholder="Mã giảm giá"
                            :disabled="!!appliedCoupon" @keydown.enter="applyCoupon">
                        <button v-if="!appliedCoupon" class="btn btn-sm btn-outline-success" @click="applyCoupon"
                            :disabled="applyingCoupon">
                            <span v-if="applyingCoupon" class="spinner-border spinner-border-sm"></span>
                            <span v-else>Áp dụng</span>
                        </button>
                        <button v-else class="btn btn-sm btn-outline-danger" @click="removeCoupon">✕</button>
                    </div>
                    <div v-if="couponError" class="text-danger small mb-2">{{ couponError }}</div>
                    <div v-if="appliedCoupon" class="alert alert-success py-1 px-2 small mb-2">
                        ✓ Mã <strong>{{ appliedCoupon.code }}</strong> — giảm {{ formatPrice(appliedCoupon.discount) }}
                    </div>

                    <!-- Tóm tắt -->
                    <div class="d-flex justify-content-between small text-muted mb-1">
                        <span>Tạm tính ({{ cart.length }} SP)</span>
                        <span>{{ formatPrice(subtotal) }}</span>
                    </div>
                    <div v-if="appliedCoupon" class="d-flex justify-content-between small text-success mb-1">
                        <span>Giảm giá</span>
                        <span>-{{ formatPrice(appliedCoupon.discount) }}</span>
                    </div>
                    <div class="d-flex justify-content-between fw-bold mb-3">
                        <span>Tổng thanh toán</span>
                        <span class="text-danger fs-5">{{ formatPrice(finalAmount) }}</span>
                    </div>

                    <!-- Phương thức thanh toán -->
                    <div class="d-flex gap-2 mb-3 flex-wrap">
                        <button v-for="m in paymentMethods" :key="m.value" class="btn btn-sm flex-grow-1"
                            :class="paymentMethod === m.value ? 'btn-primary' : 'btn-outline-secondary'"
                            @click="paymentMethod = m.value">
                            {{ m.icon }} {{ m.label }}
                        </button>
                    </div>

                    <button class="btn btn-success w-100 fw-bold" :disabled="cart.length === 0 || processing"
                        @click="checkout">
                        <span v-if="processing" class="spinner-border spinner-border-sm me-2"></span>
                        {{ processing ? 'Đang xử lý...' : '✓ Thanh toán ' + formatPrice(finalAmount) }}
                    </button>
                    <button class="btn btn-outline-danger w-100 mt-2 btn-sm" :disabled="cart.length === 0"
                        @click="clearCart">
                        Xóa giỏ hàng
                    </button>
                </div>
            </div>
        </div>

        <!-- ===== MODAL CHỌN VARIANT ===== -->
        <div v-if="showVariantModal && selectedProduct" class="modal d-block" style="background:rgba(0,0,0,0.5)">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content border-0">
                    <div class="modal-header">
                        <div class="d-flex gap-3 align-items-center">
                            <img :src="selectedProduct.thumbnail || 'https://placehold.co/60x50'"
                                style="width:60px;height:50px;object-fit:contain">
                            <div>
                                <h6 class="modal-title fw-bold mb-0">{{ selectedProduct.name }}</h6>
                                <small class="text-muted">Chọn cấu hình</small>
                            </div>
                        </div>
                        <button class="btn-close" @click="showVariantModal = false"></button>
                    </div>
                    <div class="modal-body p-2">
                        <div v-if="loadingVariants" class="text-center py-3">
                            <div class="spinner-border text-primary"></div>
                        </div>
                        <div v-else>
                            <div v-for="v in variants" :key="v.id"
                                class="d-flex align-items-center justify-content-between p-2 mb-2 border rounded"
                                :class="v.stock > 0 ? 'border-primary' : 'border-secondary opacity-50'"
                                :style="v.stock > 0 ? 'cursor:pointer' : 'cursor:not-allowed'"
                                @click="v.stock > 0 && addToCart(v)">
                                <div>
                                    <p class="mb-0 small fw-bold">{{ v.variantInfo }}</p>
                                    <p class="mb-0 text-muted" style="font-size:0.7rem">
                                        SKU: {{ v.sku }} | Tồn: {{ v.stock }}
                                    </p>
                                </div>
                                <div class="text-end">
                                    <p class="mb-0 text-danger fw-bold small">
                                        {{ formatPrice(v.salePrice || v.price) }}
                                    </p>
                                    <span v-if="v.stock === 0" class="badge bg-secondary" style="font-size:0.65rem">
                                        Hết hàng
                                    </span>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- ===== MODAL TẠO/TÌM KHÁCH ===== -->
        <div v-if="showCustomerModal" class="modal d-block" style="background:rgba(0,0,0,0.5)">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content border-0">
                    <div class="modal-header">
                        <h5 class="modal-title fw-bold">Thông tin khách hàng</h5>
                        <button class="btn-close" @click="showCustomerModal = false"></button>
                    </div>
                    <div class="modal-body">
                        <div class="mb-3">
                            <label class="form-label fw-bold">Số điện thoại *</label>
                            <input v-model="customerForm.phone" class="form-control" placeholder="0912345678"
                                @blur="lookupByPhone">
                        </div>
                        <div class="mb-3">
                            <label class="form-label fw-bold">Họ tên *</label>
                            <input v-model="customerForm.fullName" class="form-control" placeholder="Nguyễn Văn A">
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Email</label>
                            <input v-model="customerForm.email" class="form-control" placeholder="email@gmail.com">
                        </div>
                        <div v-if="customerFormError" class="text-danger small">{{ customerFormError }}</div>
                        <div v-if="customerFound" class="alert alert-info py-2 small">
                            Tìm thấy: <strong>{{ customerFound.fullName }}</strong> — chọn để dùng
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button v-if="customerFound" class="btn btn-outline-primary"
                            @click="selectCustomer(customerFound)">
                            Dùng khách này
                        </button>
                        <button class="btn btn-primary" @click="saveCustomer" :disabled="savingCustomer">
                            <span v-if="savingCustomer" class="spinner-border spinner-border-sm me-1"></span>
                            {{ customerFound ? 'Cập nhật' : 'Tạo mới' }}
                        </button>
                    </div>
                </div>
            </div>
        </div>

        <!-- ===== MODAL HÓA ĐƠN / IN ===== -->
        <div v-if="showReceiptModal && lastOrder" class="modal d-block" style="background:rgba(0,0,0,0.6)">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content border-0">
                    <div class="modal-header bg-success text-white">
                        <h5 class="modal-title fw-bold">✓ Thanh toán thành công!</h5>
                    </div>
                    <div class="modal-body" id="receiptContent">
                        <div style="font-family:monospace;font-size:0.85rem">
                            <div class="text-center mb-3">
                                <div class="fw-bold fs-5">LAPTOP STORE</div>
                                <div class="text-muted small">Hóa đơn bán hàng tại quầy</div>
                                <div class="text-muted small">{{ formatDate(new Date()) }}</div>
                                <div class="fw-bold">Mã: #{{ lastOrder.orderCode }}</div>
                            </div>
                            <div class="mb-2">
                                <div><strong>Khách:</strong> {{ lastOrder.customerName || 'Khách vãng lai' }}</div>
                                <div v-if="lastOrder.customerPhone"><strong>SĐT:</strong> {{ lastOrder.customerPhone }}
                                </div>
                                <div><strong>Thanh toán:</strong> {{ lastOrder.paymentMethod }}</div>
                            </div>
                            <hr>
                            <div v-for="item in lastOrder.items" :key="item.id" class="mb-1">
                                <div class="fw-bold" style="font-size:0.8rem">{{ item.laptopName }}</div>
                                <div class="d-flex justify-content-between text-muted" style="font-size:0.75rem">
                                    <span>{{ item.variantInfo }} x{{ item.quantity }}</span>
                                    <span>{{ formatPrice(item.price * item.quantity) }}</span>
                                </div>
                            </div>
                            <hr>
                            <div class="d-flex justify-content-between">
                                <span>Tạm tính</span>
                                <span>{{ formatPrice(lastOrder.totalAmount) }}</span>
                            </div>
                            <div v-if="lastOrder.discountAmount > 0"
                                class="d-flex justify-content-between text-success">
                                <span>Giảm giá</span>
                                <span>-{{ formatPrice(lastOrder.discountAmount) }}</span>
                            </div>
                            <div class="d-flex justify-content-between fw-bold fs-6 mt-1">
                                <span>TỔNG CỘNG</span>
                                <span class="text-danger">{{ formatPrice(lastOrder.finalAmount) }}</span>
                            </div>
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button class="btn btn-outline-secondary" @click="printReceipt">🖨️ In hóa đơn</button>
                        <button class="btn btn-success" @click="newTransaction">+ Đơn mới</button>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import api from '../../api/axios'

// ===== STATE =====
const searchQuery = ref('')
const products = ref([])
const searching = ref(false)
const searchInput = ref(null)

const cart = ref([])
const paymentMethod = ref('COD')
const processing = ref(false)

const couponCode = ref('')
const appliedCoupon = ref(null)
const couponError = ref('')
const applyingCoupon = ref(false)

const selectedProduct = ref(null)
const variants = ref([])
const loadingVariants = ref(false)
const showVariantModal = ref(false)

const customerPhone = ref('')
const customerSuggestions = ref([])
const selectedCustomer = ref(null)
const showCustomerModal = ref(false)
const customerFound = ref(null)
const customerFormError = ref('')
const savingCustomer = ref(false)
const customerForm = ref({ phone: '', fullName: '', email: '' })

const lastOrder = ref(null)
const showReceiptModal = ref(false)

let searchTimer = null
let customerTimer = null

const paymentMethods = [
    { value: 'COD', label: 'Tiền mặt', icon: '💵' },
    { value: 'BANK_TRANSFER', label: 'Chuyển khoản', icon: '🏦' },
    { value: 'VNPAY', label: 'VNPay', icon: '💳' },
    { value: 'MOMO', label: 'MoMo', icon: '📱' },
]

// ===== COMPUTED =====
const subtotal = computed(() =>
    cart.value.reduce((sum, item) => sum + item.price * item.qty, 0)
)

const finalAmount = computed(() =>
    Math.max(0, subtotal.value - (appliedCoupon.value?.discount || 0))
)

onMounted(() => nextTick(() => searchInput.value?.focus()))

// ===== SẢN PHẨM =====
function searchProducts() {
    clearTimeout(searchTimer)
    if (!searchQuery.value.trim()) { products.value = []; return }
    searchTimer = setTimeout(async () => {
        searching.value = true
        try {
            const res = await api.get('/laptops', {
                params: { keyword: searchQuery.value, page: 0, size: 20 }
            })
            products.value = res.data.data?.content || []
        } catch (e) { console.error(e) }
        finally { searching.value = false }
    }, 300)
}

async function selectProduct(product) {
    selectedProduct.value = product
    showVariantModal.value = true
    loadingVariants.value = true
    variants.value = []
    try {
        const res = await api.get('/laptops/' + product.slug + '/variants')
        variants.value = res.data.data || []
    } catch (e) { console.error(e) }
    finally { loadingVariants.value = false }
}

function addToCart(variant) {
    const existing = cart.value.find(i => i.variantId === variant.id)
    if (existing) {
        if (existing.qty < variant.stock) existing.qty++
    } else {
        cart.value.push({
            variantId: variant.id,
            name: selectedProduct.value.name,
            variantInfo: variant.variantInfo,
            sku: variant.sku,
            price: variant.salePrice || variant.price,
            thumbnail: selectedProduct.value.thumbnail,
            stock: variant.stock,
            qty: 1,
        })
    }
    showVariantModal.value = false
    removeCoupon()
}

function changeQty(idx, delta) {
    const item = cart.value[idx]
    const newQty = item.qty + delta
    if (newQty <= 0) { removeItem(idx); return }
    if (newQty > item.stock) return
    item.qty = newQty
    removeCoupon()
}

function removeItem(idx) {
    cart.value.splice(idx, 1)
    removeCoupon()
}

function clearCart() {
    if (!confirm('Xóa toàn bộ giỏ hàng?')) return
    cart.value = []
    removeCoupon()
}

// ===== COUPON =====
async function applyCoupon() {
    if (!couponCode.value.trim()) return
    applyingCoupon.value = true
    couponError.value = ''
    try {
        const res = await api.post('/coupons/validate', {
            code: couponCode.value.trim(),
            orderAmount: subtotal.value
        })
        const data = res.data.data
        appliedCoupon.value = {
            code: couponCode.value.trim().toUpperCase(),
            discount: data.discount
        }
    } catch (e) {
        couponError.value = e.response?.data?.message || 'Mã không hợp lệ'
    } finally { applyingCoupon.value = false }
}

function removeCoupon() {
    appliedCoupon.value = null
    couponError.value = ''
}

// ===== KHÁCH HÀNG =====
function searchCustomer(immediate = false) {
    clearTimeout(customerTimer)
    customerSuggestions.value = []
    if (customerPhone.value.length < 3) return
    const delay = immediate ? 0 : 400
    customerTimer = setTimeout(async () => {
        try {
            const res = await api.get('/users/search', {
                params: { phone: customerPhone.value, size: 5 }
            })
            customerSuggestions.value = res.data.data?.content || []
        } catch (e) { console.error(e) }
    }, delay)
}

function selectCustomer(c) {
    selectedCustomer.value = c
    customerPhone.value = c.phone
    customerSuggestions.value = []
    showCustomerModal.value = false
}

function openCustomerModal() {
    customerForm.value = {
        phone: customerPhone.value,
        fullName: selectedCustomer.value?.fullName || '',
        email: selectedCustomer.value?.email || '',
    }
    customerFound.value = null
    customerFormError.value = ''
    showCustomerModal.value = true
}

async function lookupByPhone() {
    if (!customerForm.value.phone) return
    try {
        const res = await api.get('/users/search', {
            params: { phone: customerForm.value.phone, size: 1 }
        })
        const list = res.data.data?.content || []
        customerFound.value = list.length > 0 ? list[0] : null
        if (customerFound.value) {
            customerForm.value.fullName = customerFound.value.fullName
            customerForm.value.email = customerFound.value.email
        }
    } catch (e) { console.error(e) }
}

async function saveCustomer() {
    if (!customerForm.value.phone || !customerForm.value.fullName) {
        customerFormError.value = 'Vui lòng nhập SĐT và họ tên'
        return
    }
    savingCustomer.value = true
    customerFormError.value = ''
    try {
        let res
        if (customerFound.value) {
            res = await api.put('/users/' + customerFound.value.id, customerForm.value)
        } else {
            res = await api.post('/users/pos', customerForm.value)
        }
        selectCustomer(res.data.data)
    } catch (e) {
        customerFormError.value = e.response?.data?.message || 'Lỗi lưu khách hàng'
    } finally { savingCustomer.value = false }
}

// ===== THANH TOÁN =====
async function checkout() {
    if (cart.value.length === 0) return
    processing.value = true
    try {
        const payload = {
            items: cart.value.map(i => ({
                variantId: i.variantId,
                quantity: i.qty,
            })),
            customerId: selectedCustomer.value?.id || null,
            customerName: selectedCustomer.value?.fullName || 'Khách vãng lai',
            customerPhone: selectedCustomer.value?.phone || '',
            paymentMethod: paymentMethod.value,
            couponCode: appliedCoupon.value?.code || null,
            channel: 'POS',
        }
        const res = await api.post('/orders/pos', payload)
        lastOrder.value = res.data.data
        showReceiptModal.value = true
    } catch (e) {
        alert(e.response?.data?.message || 'Lỗi tạo đơn hàng')
    } finally { processing.value = false }
}

function newTransaction() {
    cart.value = []
    couponCode.value = ''
    appliedCoupon.value = null
    selectedCustomer.value = null
    customerPhone.value = ''
    lastOrder.value = null
    showReceiptModal.value = false
    searchQuery.value = ''
    products.value = []
    nextTick(() => searchInput.value?.focus())
}

function printReceipt() {
    const el = document.getElementById('receiptContent')
    if (!el) return
    const win = window.open('', '_blank', 'width=400,height=600')
    win.document.write(`<html><head><title>Hóa đơn</title>
        <style>body{font-family:monospace;padding:16px;font-size:13px}</style>
        </head><body>${el.innerHTML}</body></html>`)
    win.document.close()
    win.print()
}

// ===== UTILS =====
function formatPrice(p) {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p || 0)
}

function formatDate(d) {
    return new Date(d).toLocaleDateString('vi-VN', {
        day: '2-digit', month: '2-digit', year: 'numeric',
        hour: '2-digit', minute: '2-digit'
    })
}
</script>

<style scoped>
.product-card:hover {
    box-shadow: 0 0 0 2px #0d6efd;
    transform: translateY(-2px);
}

.pos-wrapper {
    overflow: hidden;
}
</style>