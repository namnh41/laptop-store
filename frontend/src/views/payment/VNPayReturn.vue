<!-- src/views/payment/VNPayReturn.vue -->
<template>
    <div class="vnpay-return">
        <div class="vnpay-card">
            <div v-if="loading" class="vnpay-loading">
                <div class="vnpay-spinner"></div>
                <p>Đang xử lý kết quả thanh toán...</p>
            </div>

            <div v-else-if="success" class="vnpay-success">
                <div class="vnpay-icon">✓</div>
                <h2>Thanh toán thành công!</h2>
                <div class="vnpay-info">
                    <div v-if="result.orderCode" class="vnpay-row">
                        <span>Mã đơn hàng</span>
                        <strong class="text-primary">#{{ result.orderCode }}</strong>
                    </div>
                    <div class="vnpay-row">
                        <span>Mã giao dịch</span>
                        <strong>{{ result.txnRef }}</strong>
                    </div>
                    <div class="vnpay-row">
                        <span>Số tiền</span>
                        <strong class="text-danger">{{ formatPrice(result.amount / 100) }}</strong>
                    </div>
                    <div class="vnpay-row">
                        <span>Trạng thái</span>
                        <strong class="text-success">Đã thanh toán</strong>
                    </div>
                </div>
                <p class="vnpay-msg">Chúng tôi sẽ liên hệ xác nhận và giao hàng trong thời gian sớm nhất.</p>
                <div class="vnpay-actions">
                    <RouterLink
                        :to="result.orderCode ? '/orders/' + result.orderCode : '/orders'"
                        class="vnpay-btn vnpay-btn-primary">
                        Xem đơn hàng
                    </RouterLink>
                    <RouterLink to="/" class="vnpay-btn vnpay-btn-ghost">
                        Về trang chủ
                    </RouterLink>
                </div>
            </div>

            <div v-else class="vnpay-fail">
                <div class="vnpay-icon vnpay-icon-fail">✕</div>
                <h2>Thanh toán thất bại</h2>
                <p class="vnpay-msg">{{ result.message || 'Giao dịch bị hủy hoặc có lỗi xảy ra' }}</p>
                <div class="vnpay-info" v-if="result.responseCode">
                    <div class="vnpay-row">
                        <span>Mã lỗi</span>
                        <strong>{{ result.responseCode }}</strong>
                    </div>
                </div>
                <div class="vnpay-actions">
                    <RouterLink to="/checkout" class="vnpay-btn vnpay-btn-primary">
                        Thử lại
                    </RouterLink>
                    <RouterLink to="/orders" class="vnpay-btn vnpay-btn-ghost">
                        Xem đơn hàng
                    </RouterLink>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import api from '../../api/axios'

const route = useRoute()
const loading = ref(true)
const success = ref(false)
const result = ref({})

onMounted(async () => {
    try {
        const params = Object.fromEntries(new URLSearchParams(window.location.search))
        const res = await api.get('/payment/vnpay/return', { params })
        result.value = res.data.data
        success.value = res.data.data.success
    } catch (e) {
        success.value = false
        result.value = { message: 'Lỗi kết nối server' }
    } finally {
        loading.value = false
    }
})

function formatPrice(p) {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p || 0)
}
</script>

<style scoped>
.vnpay-return {
    min-height: 100vh;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #f8fafc;
    padding: 24px;
}

.vnpay-card {
    background: white;
    border-radius: 12px;
    padding: 48px 40px;
    max-width: 420px;
    width: 100%;
    text-align: center;
    box-shadow: 0 4px 24px rgba(0, 0, 0, .08);
}

.vnpay-loading {
    color: #64748b;
}

.vnpay-loading p {
    margin-top: 16px;
    font-size: 14px;
}

.vnpay-spinner {
    width: 40px;
    height: 40px;
    border: 3px solid #e2e8f0;
    border-top-color: #3b82f6;
    border-radius: 50%;
    animation: spin .7s linear infinite;
    margin: 0 auto;
}

@keyframes spin {
    to {
        transform: rotate(360deg);
    }
}

.vnpay-icon {
    width: 64px;
    height: 64px;
    background: #16a34a;
    color: white;
    border-radius: 50%;
    font-size: 28px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 20px;
    font-weight: 700;
}

.vnpay-icon-fail {
    background: #dc2626;
}

h2 {
    font-size: 22px;
    font-weight: 700;
    color: #1e293b;
    margin-bottom: 20px;
}

.vnpay-info {
    background: #f8fafc;
    border-radius: 8px;
    padding: 16px;
    margin-bottom: 24px;
    text-align: left;
}

.vnpay-row {
    display: flex;
    justify-content: space-between;
    font-size: 14px;
    color: #64748b;
    padding: 4px 0;
}

.vnpay-row strong {
    color: #1e293b;
}

.vnpay-success h2 {
    color: #16a34a;
}

.vnpay-fail h2 {
    color: #dc2626;
}

.vnpay-msg {
    color: #64748b;
    font-size: 14px;
    margin-bottom: 24px;
}

.text-primary { color: #3b82f6 !important; }
.text-danger  { color: #dc2626 !important; }
.text-success { color: #16a34a !important; }

.vnpay-actions {
    display: flex;
    flex-direction: column;
    gap: 10px;
}

.vnpay-btn {
    padding: 12px;
    border-radius: 6px;
    font-size: 14px;
    font-weight: 600;
    text-decoration: none;
    display: block;
    transition: all .15s;
}

.vnpay-btn-primary {
    background: #3b82f6;
    color: white;
}

.vnpay-btn-primary:hover {
    background: #2563eb;
}

.vnpay-btn-ghost {
    background: #f1f5f9;
    color: #475569;
}

.vnpay-btn-ghost:hover {
    background: #e2e8f0;
}
</style>