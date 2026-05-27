<!-- src/views/OrderDetailView.vue -->
<template>
    <div class="container py-4" style="max-width: 760px">
        <div class="d-flex align-items-center gap-2 mb-4">
            <button class="btn btn-outline-secondary btn-sm" @click="$router.push('/orders')">← Đơn hàng</button>
            <h4 class="fw-bold mb-0">Chi tiết đơn hàng</h4>
        </div>

        <div v-if="loading" class="text-center py-5">
            <div class="spinner-border text-primary"></div>
        </div>

        <div v-else-if="!order" class="text-center py-5">
            <div class="fs-1">❌</div>
            <h5>Không tìm thấy đơn hàng</h5>
            <RouterLink to="/orders" class="btn btn-primary mt-2">Về danh sách đơn</RouterLink>
        </div>

        <div v-else>
            <!-- Mã đơn + trạng thái -->
            <div class="card border-0 shadow-sm p-4 mb-3">
                <div class="d-flex justify-content-between align-items-start flex-wrap gap-2">
                    <div>
                        <p class="text-muted small mb-1">Mã đơn hàng</p>
                        <h5 class="fw-bold text-primary mb-0 font-monospace">#{{ order.orderCode }}</h5>
                        <p class="text-muted small mt-1">Đặt lúc {{ formatDateTime(order.createdAt) }}</p>
                    </div>
                    <span class="badge fs-6" :class="statusBadge(order.status)">
                        {{ statusLabel(order.status) }}
                    </span>
                </div>

                <!-- Tracking -->
                <div v-if="!['CANCELLED', 'RETURNED', 'DRAFT'].includes(order.status)" class="mt-4">
                    <div class="d-flex justify-content-between position-relative">
                        <div class="position-absolute bg-light"
                            style="height:3px; top:14px; left:10%; right:10%; z-index:0"></div>
                        <div class="position-absolute bg-primary"
                            :style="{ height: '3px', top: '14px', left: '10%', width: trackingWidth(order.status), zIndex: 1, transition: 'width 0.5s' }">
                        </div>
                        <div v-for="step in trackingSteps" :key="step.status"
                            class="d-flex flex-column align-items-center" style="z-index:2; width:20%">
                            <div class="rounded-circle d-flex align-items-center justify-content-center fw-bold"
                                style="width:30px; height:30px; font-size:14px"
                                :class="isStepDone(order.status, step.status) ? 'bg-primary text-white' : 'bg-light border text-muted'">
                                {{ isStepDone(order.status, step.status) ? '✓' : step.icon }}
                            </div>
                            <small class="text-center mt-1" style="font-size:0.7rem"
                                :class="isStepDone(order.status, step.status) ? 'text-primary fw-bold' : 'text-muted'">
                                {{ step.label }}
                            </small>
                        </div>
                    </div>
                </div>

                <!-- Estimated delivery -->
                <div v-if="estimatedDelivery" class="alert alert-info py-2 small mt-3 mb-0">
                    🚚 {{ order.shippingMethod === 'EXPRESS' ? 'Giao hỏa tốc' : 'Giao tiêu chuẩn' }} ·
                    Dự kiến giao: <strong>{{ estimatedDelivery }}</strong>
                </div>

                <!-- Cancelled reason -->
                <div v-if="order.status === 'CANCELLED'" class="alert alert-danger py-2 small mt-3 mb-0">
                    ❌ Đơn hàng đã bị huỷ<span v-if="order.cancelReason"> — {{ order.cancelReason }}</span>
                </div>
            </div>

            <!-- Sản phẩm -->
            <div class="card border-0 shadow-sm p-4 mb-3">
                <h6 class="fw-bold mb-3">🛍️ Sản phẩm đã đặt</h6>
                <div v-for="item in order.items" :key="item.id || item.laptopName"
                    class="d-flex gap-3 py-2 border-bottom">
                    <div class="flex-grow-1">
                        <p class="mb-0 fw-bold">{{ item.laptopName }}</p>
                        <p class="mb-0 text-muted small">{{ item.variantInfo }}</p>
                        <p class="mb-0 small">
                            <span class="text-secondary">🛡️ Bảo hành {{ item.warrantyMonths || 6 }} tháng</span>
                            <span v-if="item.warrantyFee > 0" class="text-primary ms-1">
                                (+{{ formatPrice(item.warrantyFee) }})
                            </span>
                        </p>
                        <p v-if="item.serialNumber" class="mb-0" style="font-size:0.72rem">
                            <span class="badge bg-light text-primary border">SN: {{ item.serialNumber }}</span>
                        </p>
                        <div v-if="getEligibleItem(item)" class="mt-1">
                            <button class="btn btn-sm btn-outline-warning"
                                @click="reviewingItem = { orderItemId: item.id, laptopName: item.laptopName, variantInfo: item.variantInfo }">
                                ⭐ Đánh giá
                            </button>
                        </div>
                        <div v-else-if="order.status === 'DELIVERED'" class="mt-1">
                            <span class="badge bg-success-subtle text-success border">✓ Đã đánh giá</span>
                        </div>
                    </div>
                    <div class="text-end flex-shrink-0">
                        <p class="mb-0 text-muted small">x{{ item.quantity }}</p>
                        <p class="mb-0 fw-bold text-danger">{{ formatPrice(item.subtotal || (item.price *
                            item.quantity)) }}</p>
                    </div>
                </div>

                <!-- Totals -->
                <div class="mt-3">
                    <div class="d-flex justify-content-between text-muted small mb-1">
                        <span>Tạm tính</span>
                        <span>{{ formatPrice(order.subtotal) }}</span>
                    </div>
                    <div class="d-flex justify-content-between text-muted small mb-1">
                        <span>Phí vận chuyển ({{ order.shippingMethod === 'EXPRESS' ? 'Hỏa tốc' : 'Tiêu chuẩn'
                            }})</span>
                        <span>{{ formatPrice(order.shippingFee) }}</span>
                    </div>
                    <div v-if="order.discountAmount > 0" class="d-flex justify-content-between text-success small mb-1">
                        <span>Giảm giá ({{ order.couponCode }})</span>
                        <span>-{{ formatPrice(order.discountAmount) }}</span>
                    </div>
                    <hr class="my-2">
                    <div class="d-flex justify-content-between fw-bold">
                        <span>Tổng cộng</span>
                        <span class="text-danger fs-5">{{ formatPrice(order.total) }}</span>
                    </div>
                </div>
            </div>

            <!-- Thông tin giao hàng + thanh toán -->
            <div class="row g-3 mb-3">
                <div class="col-md-6">
                    <div class="card border-0 shadow-sm p-3 h-100">
                        <h6 class="fw-bold mb-2">📍 Thông tin giao hàng</h6>
                        <p class="mb-1 fw-semibold">{{ order.recipientName }}</p>
                        <p class="mb-1 text-muted small">📞 {{ order.recipientPhone }}</p>
                        <p class="mb-0 text-muted small">🏠 {{ order.shippingAddress }}</p>
                    </div>
                </div>
                <div class="col-md-6">
                    <div class="card border-0 shadow-sm p-3 h-100">
                        <h6 class="fw-bold mb-2">Thanh toán</h6>
                        <p class="mb-1">{{ paymentLabel(order.paymentMethod) }}</p>
                        <!-- <p class="mb-0">
                            <span class="badge" :class="order.paymentStatus === 'PAID' ? 'bg-success' : 'bg-warning text-dark'">
                                {{ order.paymentStatus === 'PAID' ? '✓ Đã thanh toán' : 'Chưa thanh toán' }}
                            </span>
                        </p> -->
                    </div>
                </div>
            </div>

            <!-- Ghi chú -->
            <div v-if="order.note" class="card border-0 shadow-sm p-3 mb-3">
                <h6 class="fw-bold mb-1">📝 Ghi chú</h6>
                <p class="mb-0 text-muted small">{{ order.note }}</p>
            </div>

            <!-- Return status card (nếu đã gửi yêu cầu) -->
            <div v-if="returnRequest" class="card border-0 shadow-sm p-4 mb-3"
                :class="returnRequest.status === 'REJECTED' ? 'border-danger border' : returnRequest.status === 'REFUNDED' ? 'border-success border' : ''">
                <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-2">
                    <h6 class="fw-bold mb-0">🔄 Yêu cầu trả hàng</h6>
                    <span class="badge px-3 py-2" :class="retStatusBadge(returnRequest.status)">
                        {{ retStatusIcon(returnRequest.status) }} {{ retStatusLabel(returnRequest.status) }}
                    </span>
                </div>
                <p class="text-muted small mb-1">Lý do: <strong>{{ returnRequest.reason }}</strong></p>
                <p v-if="returnRequest.description" class="text-muted small mb-1">{{ returnRequest.description }}</p>
                <p class="small mb-1">Hoàn tiền: <strong class="text-danger">{{
                    formatPrice(returnRequest.refundAmount || returnRequest.orderTotal) }}</strong></p>
                <div v-if="returnRequest.note" class="alert py-2 small mt-2 mb-0"
                    :class="returnRequest.status === 'REJECTED' ? 'alert-danger' : 'alert-info'">
                    <strong>{{ returnRequest.status === 'REJECTED' ? '❌ Lý do từ chối' : '📝 Ghi chú' }}:</strong>
                    {{ returnRequest.note }}
                </div>
                <div v-if="returnRequest.status === 'PENDING'" class="alert alert-warning py-2 small mt-2 mb-0">
                    ⏳ Nhân viên đang xem xét. Vui lòng chờ 1–2 ngày làm việc.
                </div>
                <div v-else-if="returnRequest.status === 'ACCEPTED'" class="alert alert-info py-2 small mt-2 mb-0">
                    📦 Yêu cầu đã được chấp nhận. Vui lòng gửi hàng về địa chỉ cửa hàng.
                </div>
                <div v-else-if="returnRequest.status === 'RECEIVED'" class="alert alert-primary py-2 small mt-2 mb-0">
                    ✅ Hàng đã được nhận. Đang xử lý hoàn tiền cho bạn.
                </div>
            </div>

            <!-- Actions -->
            <div class="d-flex gap-2 flex-wrap">
                <button v-if="order.status === 'PENDING' && !isPendingVnpay" class="btn btn-outline-danger"
                    @click="cancelOrder">
                    ✕ Huỷ đơn hàng
                </button>
                <template v-if="isPendingVnpay">
                    <button class="btn btn-primary" @click="retryVnpay" :disabled="submitting">
                        <span v-if="submitting" class="spinner-border spinner-border-sm me-1"></span>
                        💳 Hoàn tất thanh toán VNPay
                    </button>
                    <button class="btn btn-outline-danger" @click="cancelOrder">✕ Huỷ đơn</button>
                </template>
                <button v-if="canReturn && !returnRequest" class="btn btn-outline-warning"
                    @click="showReturnModal = true">
                    🔄 Yêu cầu trả hàng
                </button>
            </div>
        </div>
    </div>

    <ReviewModal v-if="reviewingItem" :item="reviewingItem" @close="reviewingItem = null" @done="onReviewDone" />
    <ReturnModal v-if="showReturnModal" :orderId="order.id" @close="showReturnModal = false" @done="onReturnDone" />
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '../api/axios'
import ReviewModal from '../components/ReviewModal.vue'
import ReturnModal from '../components/ReturnModal.vue'

const route = useRoute()
const router = useRouter()
const order = ref(null)
const loading = ref(false)
const submitting = ref(false)
const eligibleItems = ref([])
const reviewingItem = ref(null)
const showReturnModal = ref(false)
const returnRequest = ref(null)

const canReturn = computed(() => {
    if (!order.value || order.value.status !== 'DELIVERED') return false
    const deadline = new Date(order.value.updatedAt)
    deadline.setDate(deadline.getDate() + 7)
    return new Date() <= deadline
})

const trackingSteps = [
    { status: 'PENDING', icon: '📋', label: 'Chờ xác nhận' },
    { status: 'CONFIRMED', icon: '✅', label: 'Đã xác nhận' },
    { status: 'SHIPPING', icon: '🚚', label: 'Đang giao' },
    { status: 'DELIVERED', icon: '🎉', label: 'Đã giao' },
]
const statusOrder = ['PENDING', 'CONFIRMED', 'SHIPPING', 'DELIVERED']

const isPendingVnpay = computed(() =>
    order.value?.paymentMethod === 'VNPAY' &&
    order.value?.paymentStatus === 'UNPAID' &&
    order.value?.status === 'PENDING'
)

const estimatedDelivery = computed(() => {
    if (!order.value) return null
    if (!['CONFIRMED', 'SHIPPING'].includes(order.value.status)) return null
    const date = new Date(order.value.createdAt)
    date.setDate(date.getDate() + 3)
    return date.toLocaleDateString('vi-VN', { weekday: 'long', day: '2-digit', month: '2-digit', year: 'numeric' })
})

onMounted(async () => {
    await fetchOrder()
    await Promise.all([fetchEligible(), fetchReturn()])
})

async function fetchEligible() {
    try {
        const res = await api.get('/reviews/eligible')
        eligibleItems.value = res.data.data || []
    } catch { /* not logged in or not customer */ }
}

async function fetchReturn() {
    if (!order.value) return
    try {
        const res = await api.get(`/returns/my/order/${order.value.id}`)
        returnRequest.value = res.data.data || null
    } catch { }
}

function getEligibleItem(orderItem) {
    return eligibleItems.value.find(e => e.orderItemId === orderItem.id)
}

async function onReviewDone() {
    reviewingItem.value = null
    await fetchEligible()
}

async function onReturnDone() {
    showReturnModal.value = false
    await Promise.all([fetchOrder(), fetchReturn()])
}

async function fetchOrder() {
    const code = route.params.orderCode
    if (!code) return
    loading.value = true
    try {
        const res = await api.get(`/orders/${code}`)
        order.value = res.data.data
    } catch (e) {
        order.value = null
    } finally {
        loading.value = false
    }
}

async function cancelOrder() {
    if (!confirm('Bạn có chắc muốn huỷ đơn hàng này?')) return
    try {
        if (isPendingVnpay.value) {
            await api.post(`/orders/${order.value.id}/cancel-vnpay`)
        } else {
            await api.patch(`/orders/${order.value.id}/cancel`)
        }
        await fetchOrder()
    } catch (e) {
        alert(e.response?.data?.message || 'Không thể huỷ đơn hàng')
    }
}

async function retryVnpay() {
    submitting.value = true
    try {
        const res = await api.post('/payment/vnpay/create', { orderId: order.value.id })
        window.location.href = res.data.data.paymentUrl
    } catch (e) {
        alert(e.response?.data?.message || 'Không thể tạo link thanh toán')
    } finally {
        submitting.value = false
    }
}

function isStepDone(currentStatus, stepStatus) {
    if (currentStatus === 'CANCELLED') return false
    return statusOrder.indexOf(currentStatus) >= statusOrder.indexOf(stepStatus)
}

function trackingWidth(status) {
    if (status === 'CANCELLED') return '0%'
    const idx = statusOrder.indexOf(status)
    return ['0%', '26%', '53%', '80%'][idx] || '0%'
}

function statusLabel(s) {
    return {
        PENDING: 'Chờ xác nhận', CONFIRMED: 'Đã xác nhận',
        SHIPPING: 'Đang giao', DELIVERED: 'Đã giao',
        CANCELLED: 'Đã huỷ', RETURNED: 'Đã trả hàng',
    }[s] || s
}

function retStatusLabel(s) {
    return {
        PENDING: 'Đang chờ duyệt',
        ACCEPTED: 'Đã chấp nhận',
        RECEIVED: 'Đã nhận hàng',
        REFUNDED: 'Đã hoàn tiền',
        REJECTED: 'Bị từ chối',
    }[s] || s
}
function retStatusIcon(s) {
    return { PENDING: '⏳', ACCEPTED: '✓', RECEIVED: '📦', REFUNDED: '✅', REJECTED: '❌' }[s] || ''
}
function retStatusBadge(s) {
    return {
        PENDING: 'bg-warning text-dark',
        ACCEPTED: 'bg-info text-dark',
        RECEIVED: 'bg-primary',
        REFUNDED: 'bg-success',
        REJECTED: 'bg-danger',
    }[s] || 'bg-secondary'
}

function statusBadge(s) {
    return {
        PENDING: 'bg-warning text-dark', CONFIRMED: 'bg-info text-dark',
        SHIPPING: 'bg-primary', DELIVERED: 'bg-success',
        CANCELLED: 'bg-danger', RETURNED: 'bg-secondary',
    }[s] || 'bg-secondary'
}

function paymentLabel(m) {
    return { COD: '💵 Tiền mặt (COD)', VNPAY: '💳 VNPay', BANK_TRANSFER: '🏦 Chuyển khoản', MOMO: '🟣 MoMo' }[m] || m
}

function formatPrice(p) {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p || 0)
}

function formatDateTime(d) {
    if (!d) return ''
    return new Date(d).toLocaleString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit' })
}
</script>
