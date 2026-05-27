<!-- src/views/OrdersView.vue -->
<template>
    <div class="container py-4" style="max-width: 900px">
        <h4 class="fw-bold mb-4">📦 Đơn hàng của tôi</h4>

        <!-- ===== STATUS TABS ===== -->
        <div class="order-tabs mb-4">
            <button v-for="tab in tabs" :key="tab.key"
                class="order-tab"
                :class="{ active: activeTab === tab.key }"
                @click="switchTab(tab.key)">
                {{ tab.label }}
                <span v-if="tab.key !== 'ALL' && tabCounts[tab.key]" class="tab-count">
                    {{ tabCounts[tab.key] }}
                </span>
            </button>
        </div>

        <!-- Loading -->
        <div v-if="loading" class="text-center py-5">
            <div class="spinner-border text-primary"></div>
        </div>

        <!-- Empty -->
        <div v-else-if="orders.length === 0" class="text-center py-5">
            <div class="fs-1 mb-2">📭</div>
            <h5 class="text-muted">Không có đơn hàng nào</h5>
            <RouterLink to="/laptops" class="btn btn-primary mt-3">Mua sắm ngay</RouterLink>
        </div>

        <!-- Order list -->
        <div v-else>
            <div v-for="order in orders" :key="order.id" class="order-card mb-3">

                <!-- VNPay pending banner -->
                <div v-if="isPendingVnpay(order)"
                    class="vnpay-banner"
                    :class="getCountdown(order) > 0 ? 'banner-warning' : 'banner-secondary'">
                    <div>
                        <strong>💳 Đơn hàng chờ thanh toán VNPay</strong>
                        <div class="small mt-1">
                            <span v-if="getCountdown(order) > 0" class="fw-bold" style="color:#c0392b">
                                ⏱ Còn {{ formatCountdown(getCountdown(order)) }} để hoàn tất
                            </span>
                            <span v-else class="text-muted">Đã hết thời hạn — sẽ bị hủy tự động</span>
                        </div>
                    </div>
                    <div class="d-flex gap-2 flex-shrink-0">
                        <button class="btn btn-sm btn-primary fw-bold" @click="retryVnpay(order)"
                            :disabled="retryingId === order.id || getCountdown(order) <= 0">
                            <span v-if="retryingId === order.id" class="spinner-border spinner-border-sm me-1"></span>
                            Thanh toán ngay
                        </button>
                        <button class="btn btn-sm btn-outline-danger" @click="cancelOrder(order)">Hủy đơn</button>
                    </div>
                </div>

                <!-- Order header -->
                <div class="order-header">
                    <div class="d-flex align-items-center flex-wrap gap-2">
                        <RouterLink :to="`/orders/${order.orderCode}`"
                            class="fw-bold text-primary font-monospace text-decoration-none">
                            #{{ order.orderCode }}
                        </RouterLink>
                        <span class="text-muted small">{{ formatDate(order.createdAt) }}</span>
                        <span class="badge" :class="isPendingVnpay(order) ? 'bg-warning text-dark' : statusBadge(order.status)">
                            {{ isPendingVnpay(order) ? 'Chờ thanh toán' : statusLabel(order.status) }}
                        </span>
                        <!-- Review badge -->
                        <span v-if="orderHasEligibleReview(order)"
                            class="badge bg-warning text-dark">⭐ Chờ đánh giá</span>
                        <!-- Return status badge -->
                        <span v-if="returnMap[order.id]"
                            class="badge" :class="retBadge(returnMap[order.id].status)">
                            🔄 {{ retLabel(returnMap[order.id].status) }}
                        </span>
                    </div>
                    <!-- Action buttons -->
                    <div class="d-flex gap-2 flex-wrap">
                        <button v-if="order.status === 'PENDING' && !isPendingVnpay(order)"
                            class="btn btn-outline-danger btn-sm" @click="cancelOrder(order)">
                            ✕ Huỷ
                        </button>
                        <RouterLink :to="`/orders/${order.orderCode}`"
                            class="btn btn-outline-secondary btn-sm">Chi tiết</RouterLink>
                    </div>
                </div>

                <!-- Tracking steps -->
                <div v-if="!isPendingVnpay(order) && !['CANCELLED','RETURNED'].includes(order.status)"
                    class="px-4 pb-3">
                    <div class="d-flex justify-content-between position-relative">
                        <div class="position-absolute bg-light"
                            style="height:2px; top:13px; left:8%; right:8%; z-index:0"></div>
                        <div class="position-absolute bg-primary"
                            :style="{ height:'2px', top:'13px', left:'8%', width: trackingWidth(order.status), zIndex:1, transition:'width 0.4s' }">
                        </div>
                        <div v-for="step in trackingSteps" :key="step.status"
                            class="d-flex flex-column align-items-center" style="z-index:2; width:25%">
                            <div class="rounded-circle d-flex align-items-center justify-content-center"
                                style="width:26px; height:26px; font-size:12px; font-weight:700"
                                :class="isStepDone(order.status, step.status) ? 'bg-primary text-white' : 'bg-light border text-muted'">
                                {{ isStepDone(order.status, step.status) ? '✓' : step.icon }}
                            </div>
                            <small class="text-center mt-1" style="font-size:0.65rem"
                                :class="isStepDone(order.status, step.status) ? 'text-primary fw-bold' : 'text-muted'">
                                {{ step.label }}
                            </small>
                        </div>
                    </div>
                </div>

                <!-- Estimated delivery -->
                <div v-if="estimatedDelivery(order)" class="px-4 pb-2">
                    <div class="alert alert-info py-2 small mb-0">
                        🚚 {{ order.shippingMethod === 'EXPRESS' ? 'Giao hỏa tốc' : 'Giao tiêu chuẩn' }} ·
                        Dự kiến: <strong>{{ estimatedDelivery(order) }}</strong>
                    </div>
                </div>

                <!-- Items list -->
                <div class="order-items">
                    <div v-for="item in order.items" :key="item.id" class="item-row">

                        <!-- Item info -->
                        <div class="item-info flex-grow-1">
                            <p class="mb-0 fw-semibold small">{{ item.laptopName }}</p>
                            <p class="mb-0 text-muted" style="font-size:0.78rem">{{ item.variantInfo }}</p>
                            <p class="mb-0" style="font-size:0.73rem">
                                <span class="text-secondary">🛡️ {{ item.warrantyMonths || 6 }} tháng</span>
                                <span v-if="item.warrantyFee > 0" class="text-primary ms-1">
                                    (+{{ formatPrice(item.warrantyFee) }})
                                </span>
                                <span v-if="item.serialNumber" class="ms-2 text-muted">SN: {{ item.serialNumber }}</span>
                            </p>
                        </div>

                        <!-- Qty + price -->
                        <div class="item-price text-end flex-shrink-0">
                            <p class="mb-0 text-muted small">x{{ item.quantity }}</p>
                            <p class="mb-0 fw-bold text-danger small">{{ formatPrice(item.subtotal) }}</p>
                        </div>

                        <!-- Review button per item -->
                        <div class="item-actions flex-shrink-0">
                            <button v-if="order.status === 'DELIVERED' && canStillReview(order) && eligibleItemIds.has(item.id)"
                                class="btn btn-sm btn-warning"
                                @click="startReview(item, order)">
                                ⭐ Đánh giá
                            </button>
                            <span v-else-if="order.status === 'DELIVERED' && !canStillReview(order)"
                                class="badge bg-light text-muted border" style="font-size:0.7rem">
                                Hết hạn đánh giá
                            </span>
                            <span v-else-if="order.status === 'DELIVERED' && canStillReview(order) && !eligibleItemIds.has(item.id)"
                                class="badge bg-success-subtle text-success border" style="font-size:0.7rem">
                                ✓ Đã đánh giá
                            </span>
                        </div>

                    </div>
                </div>

                <!-- ===== RETURN STATUS (nếu đã có yêu cầu) ===== -->
                <div v-if="returnMap[order.id]"
                    class="return-status-card mx-4 mb-3"
                    :class="returnMap[order.id].status === 'REJECTED' ? 'status-rejected'
                          : returnMap[order.id].status === 'REFUNDED' ? 'status-approved' : 'status-pending'">
                    <div class="d-flex justify-content-between align-items-start flex-wrap gap-2 mb-1">
                        <span class="fw-semibold small">
                            🔄 Yêu cầu trả hàng
                            <span class="fw-normal text-muted ms-1">
                                ({{ returnMap[order.id].returnType === 'PARTIAL' ? 'Một phần' : 'Toàn bộ' }})
                            </span>
                        </span>
                        <span class="badge" :class="retBadge(returnMap[order.id].status)">
                            {{ retLabel(returnMap[order.id].status) }}
                        </span>
                    </div>
                    <p class="mb-1 small">Lý do: <strong>{{ returnMap[order.id].reason }}</strong></p>
                    <p class="mb-1 small">Hoàn tiền: <strong class="text-danger">{{ formatPrice(returnMap[order.id].refundAmount) }}</strong></p>
                    <p v-if="returnMap[order.id].note" class="mb-0 small text-muted">
                        Ghi chú admin: {{ returnMap[order.id].note }}
                    </p>
                    <p v-if="returnMap[order.id].status === 'PENDING'" class="mb-0 small text-muted mt-1">
                        ⏳ Đang chờ duyệt — đội ngũ sẽ liên hệ trong 1–2 ngày làm việc
                    </p>
                    <p v-else-if="returnMap[order.id].status === 'ACCEPTED'" class="mb-0 small text-info mt-1">
                        📦 Yêu cầu đã được chấp nhận — vui lòng gửi hàng về cửa hàng
                    </p>
                    <p v-else-if="returnMap[order.id].status === 'RECEIVED'" class="mb-0 small text-primary mt-1">
                        ✅ Đã nhận hàng — đang xử lý hoàn tiền
                    </p>
                </div>

                <!-- ===== FOOTER ===== -->
                <div class="order-footer">
                    <div class="d-flex align-items-center gap-2 text-muted small flex-wrap">
                        <span>💳 {{ paymentLabel(order.paymentMethod) }}</span>
                        <span>·</span>
                        <span>{{ order.shippingMethod === 'EXPRESS' ? '⚡ Hỏa tốc' : '📦 Tiêu chuẩn' }}</span>
                        <span v-if="order.shippingFee != null">· Ship: {{ formatPrice(order.shippingFee) }}</span>
                    </div>
                    <div class="d-flex align-items-center gap-2 flex-wrap">
                        <span class="fw-bold text-danger">{{ formatPrice(order.total) }}</span>
                        <RouterLink v-if="canReturn(order) && !returnMap[order.id]"
                            :to="`/orders/${order.orderCode}/return`"
                            class="btn btn-outline-warning btn-sm">
                            🔄 Trả hàng
                        </RouterLink>
                    </div>
                </div>
            </div>

            <!-- Pagination -->
            <nav v-if="totalPages > 1">
                <ul class="pagination justify-content-center">
                    <li class="page-item" :class="{ disabled: currentPage === 0 }">
                        <button class="page-link" @click="goToPage(currentPage - 1)">«</button>
                    </li>
                    <li v-for="p in totalPages" :key="p" class="page-item"
                        :class="{ active: currentPage === p - 1 }">
                        <button class="page-link" @click="goToPage(p - 1)">{{ p }}</button>
                    </li>
                    <li class="page-item" :class="{ disabled: currentPage === totalPages - 1 }">
                        <button class="page-link" @click="goToPage(currentPage + 1)">»</button>
                    </li>
                </ul>
            </nav>
        </div>
    </div>

    <!-- Review modal -->
    <ReviewModal v-if="reviewingItem" :item="reviewingItem"
        @close="reviewingItem = null" @done="onReviewDone" />
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import api from '../api/axios'
import { useAuthStore } from '../stores/authStore'
import ReviewModal from '../components/ReviewModal.vue'

const authStore = useAuthStore()
const route = useRoute()

// ==================== STATE ====================
const orders = ref([])
const loading = ref(false)
const currentPage = ref(0)
const totalPages = ref(0)
const activeTab = ref('ALL')
const retryingId = ref(null)
const countdowns = ref({})
let countdownTimer = null

// Review
const eligibleItems = ref([])
const reviewingItem = ref(null)

// Return
const returnMap = ref({})

// ==================== TABS ====================
const tabs = [
    { key: 'ALL', label: 'Tất cả' },
    { key: 'PENDING', label: 'Chờ xác nhận' },
    { key: 'CONFIRMED', label: 'Đã xác nhận' },
    { key: 'SHIPPING', label: 'Đang giao' },
    { key: 'DELIVERED', label: 'Đã giao' },
    { key: 'REVIEW_NEEDED', label: 'Cần đánh giá' },
    { key: 'CANCELLED', label: 'Đã huỷ' },
    { key: 'RETURNED', label: 'Trả hàng' },
]

const tabCounts = ref({})

const trackingSteps = [
    { status: 'PENDING', icon: '📋', label: 'Chờ xác nhận' },
    { status: 'CONFIRMED', icon: '✅', label: 'Đã xác nhận' },
    { status: 'SHIPPING', icon: '🚚', label: 'Đang giao' },
    { status: 'DELIVERED', icon: '🎉', label: 'Đã giao' },
]
const statusOrder = ['PENDING', 'CONFIRMED', 'SHIPPING', 'DELIVERED']

// ==================== LIFECYCLE ====================
onMounted(async () => {
    const tabFromQuery = route.query.tab
    if (tabFromQuery && tabs.some(t => t.key === tabFromQuery)) {
        activeTab.value = tabFromQuery
    }
    await fetchReturns()
    fetchOrders()
    await fetchEligible()
    fetchTabCounts()
})
onUnmounted(() => { if (countdownTimer) clearInterval(countdownTimer) })

// ==================== FETCH ====================
async function fetchOrders() {
    loading.value = true
    try {
        const isReviewTab = activeTab.value === 'REVIEW_NEEDED'
        const isReturnedTab = activeTab.value === 'RETURNED'
        const params = {
            page: (isReviewTab || isReturnedTab) ? 0 : currentPage.value,
            size: (isReviewTab || isReturnedTab) ? 200 : 10,
        }
        if (!isReviewTab && !isReturnedTab && activeTab.value !== 'ALL') params.status = activeTab.value
        if (isReviewTab) params.status = 'DELIVERED'

        const res = await api.get('/orders/my', { params })
        const data = res.data.data
        let list = data.content || []

        if (isReviewTab) {
            list = list.filter(orderHasEligibleReview)
            totalPages.value = 0
        } else if (isReturnedTab) {
            list = list.filter(o => o.status === 'RETURNED' || returnMap.value[o.id])
            totalPages.value = 0
        } else {
            totalPages.value = data.totalPages || 0
        }

        orders.value = list
        startCountdowns()
    } catch (e) { console.error(e) }
    finally { loading.value = false }
}

async function fetchEligible() {
    if (!authStore.isLoggedIn || authStore.isAdminOrStaff) return
    try {
        const res = await api.get('/reviews/eligible')
        eligibleItems.value = res.data.data || []
    } catch { }
}

async function fetchReturns() {
    if (!authStore.isLoggedIn || authStore.isAdminOrStaff) return
    try {
        const res = await api.get('/returns/my')
        const map = {}
        for (const r of (res.data.data || [])) map[r.orderId] = r
        returnMap.value = map
    } catch { }
}

async function fetchTabCounts() {
    if (!authStore.isLoggedIn) return
    try {
        const res = await api.get('/orders/my', { params: { page: 0, size: 200 } })
        const all = res.data.data?.content || []
        const counts = {}
        for (const o of all) counts[o.status] = (counts[o.status] || 0) + 1
        counts['REVIEW_NEEDED'] = all.filter(o =>
            o.status === 'DELIVERED' && orderHasEligibleReview(o)
        ).length || undefined
        counts['RETURNED'] = all.filter(o =>
            o.status === 'RETURNED' || returnMap.value[o.id]
        ).length || undefined
        tabCounts.value = counts
    } catch { }
}

// ==================== TABS ====================
function switchTab(key) {
    activeTab.value = key
    currentPage.value = 0
    fetchOrders()
}

// ==================== REVIEW ====================
const eligibleItemIds = computed(() => new Set(eligibleItems.value.map(e => e.orderItemId)))

function orderHasEligibleReview(order) {
    return order.items?.some(item => eligibleItemIds.value.has(item.id))
}

function parseDate(d) {
    if (!d) return null
    if (Array.isArray(d)) return new Date(d[0], d[1] - 1, d[2], d[3] || 0, d[4] || 0, d[5] || 0)
    const str = String(d).replace(/(\.\d{3})\d+/, '$1')
    const dt = new Date(str)
    return isNaN(dt.getTime()) ? null : dt
}

function canStillReview(order) {
    if (order.status !== 'DELIVERED') return false
    const updated = parseDate(order.updatedAt)
    if (!updated) return true
    const deadline = new Date(updated)
    deadline.setDate(deadline.getDate() + 15)
    return new Date() <= deadline
}

function startReview(item, order) {
    reviewingItem.value = {
        orderItemId: item.id,
        laptopName: item.laptopName,
        variantInfo: item.variantInfo,
        orderCode: order.orderCode,
    }
}

async function onReviewDone() {
    reviewingItem.value = null
    await fetchEligible()
    if (activeTab.value === 'REVIEW_NEEDED') fetchOrders()
}

// ==================== RETURN ====================
function canReturn(order) {
    if (order.status !== 'DELIVERED') return false
    const updated = parseDate(order.updatedAt)
    if (!updated) return true
    const deadline = new Date(updated)
    deadline.setDate(deadline.getDate() + 7)
    return new Date() <= deadline
}

function retLabel(s) {
    return {
        PENDING: 'Chờ duyệt',
        ACCEPTED: 'Đã chấp nhận',
        RECEIVED: 'Đã nhận hàng',
        REFUNDED: 'Đã hoàn tiền',
        REJECTED: 'Bị từ chối',
    }[s] || s
}

function retBadge(s) {
    return {
        PENDING: 'bg-warning text-dark',
        ACCEPTED: 'bg-info text-dark',
        RECEIVED: 'bg-primary',
        REFUNDED: 'bg-success',
        REJECTED: 'bg-danger',
    }[s] || 'bg-secondary'
}

// ==================== ORDER ACTIONS ====================
async function cancelOrder(order) {
    if (!confirm('Bạn có chắc muốn huỷ đơn hàng này?')) return
    try {
        if (isPendingVnpay(order)) {
            await api.post(`/orders/${order.id}/cancel-vnpay`)
        } else {
            await api.patch(`/orders/${order.id}/cancel`)
        }
        await fetchOrders()
        await fetchTabCounts()
    } catch (e) {
        alert(e.response?.data?.message || 'Lỗi huỷ đơn hàng')
    }
}

async function retryVnpay(order) {
    retryingId.value = order.id
    try {
        const res = await api.post('/payment/vnpay/create', { orderId: order.id })
        window.location.href = res.data.data.paymentUrl
    } catch (e) {
        alert(e.response?.data?.message || 'Không thể tạo link thanh toán')
    } finally {
        retryingId.value = null
    }
}

// ==================== PAGINATION ====================
function goToPage(page) {
    if (page < 0 || page >= totalPages.value) return
    currentPage.value = page
    fetchOrders()
}

// ==================== COUNTDOWN ====================
function isPendingVnpay(order) {
    return order.paymentMethod === 'VNPAY' && order.paymentStatus === 'UNPAID' && order.status === 'PENDING'
}

function getRemainingSeconds(createdAt) {
    const deadline = new Date(createdAt).getTime() + 15 * 60 * 1000
    return Math.floor((deadline - Date.now()) / 1000)
}

function getCountdown(order) {
    return countdowns.value[order.id] ?? Math.max(0, getRemainingSeconds(order.createdAt))
}

function formatCountdown(seconds) {
    if (seconds <= 0) return '0:00'
    const m = Math.floor(seconds / 60)
    const s = seconds % 60
    return `${m}:${String(s).padStart(2, '0')}`
}

function startCountdowns() {
    if (countdownTimer) clearInterval(countdownTimer)
    orders.value.forEach(o => {
        if (isPendingVnpay(o)) countdowns.value[o.id] = Math.max(0, getRemainingSeconds(o.createdAt))
    })
    countdownTimer = setInterval(() => {
        orders.value.forEach(o => {
            if (isPendingVnpay(o)) countdowns.value[o.id] = Math.max(0, getRemainingSeconds(o.createdAt))
        })
    }, 1000)
}

// ==================== HELPERS ====================
function isStepDone(currentStatus, stepStatus) {
    if (currentStatus === 'CANCELLED') return false
    return statusOrder.indexOf(currentStatus) >= statusOrder.indexOf(stepStatus)
}

function trackingWidth(status) {
    if (status === 'CANCELLED') return '0%'
    const idx = statusOrder.indexOf(status)
    return ['0%', '32%', '64%', '92%'][idx] || '0%'
}

function statusLabel(s) {
    return { PENDING: 'Chờ xác nhận', CONFIRMED: 'Đã xác nhận', SHIPPING: 'Đang giao', DELIVERED: 'Đã giao', CANCELLED: 'Đã huỷ', RETURNED: 'Đã trả hàng' }[s] || s
}

function statusBadge(s) {
    return { PENDING: 'bg-warning text-dark', CONFIRMED: 'bg-info text-dark', SHIPPING: 'bg-primary', DELIVERED: 'bg-success', CANCELLED: 'bg-danger', RETURNED: 'bg-secondary' }[s] || 'bg-secondary'
}

function paymentLabel(m) {
    return { COD: 'COD', BANK_TRANSFER: 'Chuyển khoản', VNPAY: 'VNPay', MOMO: 'MoMo' }[m] || m
}

function formatPrice(p) {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p || 0)
}

function formatDate(d) {
    return new Date(d).toLocaleDateString('vi-VN')
}

function estimatedDelivery(order) {
    if (!['CONFIRMED', 'SHIPPING'].includes(order.status)) return null
    const date = new Date(order.createdAt)
    date.setDate(date.getDate() + 3)
    return date.toLocaleDateString('vi-VN', { weekday: 'long', day: '2-digit', month: '2-digit', year: 'numeric' })
}
</script>

<style scoped>
/* ===== TABS ===== */
.order-tabs {
    display: flex;
    gap: 4px;
    overflow-x: auto;
    padding-bottom: 4px;
    border-bottom: 2px solid #e9ecef;
    scrollbar-width: none;
}
.order-tabs::-webkit-scrollbar { display: none; }

.order-tab {
    padding: 8px 16px;
    border: none;
    background: none;
    color: #6c757d;
    font-size: 13.5px;
    font-weight: 500;
    border-bottom: 2px solid transparent;
    margin-bottom: -2px;
    cursor: pointer;
    white-space: nowrap;
    flex-shrink: 0;
    transition: all 0.15s;
    border-radius: 4px 4px 0 0;
    position: relative;
}

.order-tab:hover { color: #0d6efd; background: rgba(13,110,253,0.05); }

.order-tab.active {
    color: #0d6efd;
    font-weight: 700;
    border-bottom-color: #0d6efd;
}

.tab-count {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    background: #0d6efd;
    color: white;
    border-radius: 10px;
    font-size: 10px;
    font-weight: 700;
    min-width: 18px;
    height: 18px;
    padding: 0 5px;
    margin-left: 4px;
}

/* ===== ORDER CARD ===== */
.order-card {
    background: white;
    border-radius: 12px;
    border: 1px solid #e9ecef;
    overflow: hidden;
    box-shadow: 0 1px 6px rgba(0,0,0,0.06);
    transition: box-shadow 0.2s;
}
.order-card:hover { box-shadow: 0 4px 16px rgba(0,0,0,0.1); }

/* VNPay banner */
.vnpay-banner {
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 12px;
    padding: 12px 16px;
}
.banner-warning { background: #fff3cd; border-bottom: 1px solid #ffc107; }
.banner-secondary { background: #f8f9fa; border-bottom: 1px solid #dee2e6; }

/* Order header */
.order-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 8px;
    padding: 14px 16px 10px;
    border-bottom: 1px solid #f0f0f0;
}

/* Items */
.order-items {
    padding: 0 16px;
}

.item-row {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 10px 0;
    border-bottom: 1px solid #f5f5f5;
    transition: background 0.15s;
    border-radius: 6px;
}
.item-row:last-child { border-bottom: none; }
.item-row.item-selected { background: rgba(13,110,253,0.04); }

.item-check { flex-shrink: 0; }
.item-info { min-width: 0; }
.item-price { min-width: 70px; }
.item-actions { min-width: 90px; }
.item-refund { min-width: 80px; }

/* Return status card */
.return-status-card {
    border-radius: 8px;
    padding: 10px 14px;
    font-size: 13.5px;
    border: 1px solid;
}
.status-pending { background: #fffbeb; border-color: #fde68a; }
.status-approved { background: #f0fdf4; border-color: #86efac; }
.status-rejected { background: #fef2f2; border-color: #fca5a5; }

/* Return form */
.return-form-panel {
    background: #f8f9fa;
    border: 1px solid #dee2e6;
    border-radius: 10px;
    padding: 16px;
}

.bank-info-section {
    background: white;
    border: 1px solid #e9ecef;
    border-radius: 8px;
    padding: 12px;
}

/* Footer */
.order-footer {
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 8px;
    padding: 10px 16px;
    background: #fafafa;
    border-top: 1px solid #f0f0f0;
}
</style>
