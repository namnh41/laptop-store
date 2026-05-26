<!-- src/App.vue -->
<template>
  <div>
    <Navbar />

    <!-- Thông báo đơn VNPay chưa hoàn tất thanh toán -->
    <div v-if="pendingVnpayOrder && authStore.isLoggedIn"
      class="text-white py-2 px-3 d-flex align-items-center justify-content-between flex-wrap gap-2"
      :style="pendingCountdown > 0
        ? 'background: #e65c00; background: linear-gradient(90deg,#e65c00,#f9d423); color:#fff'
        : 'background:#6c757d'">
      <div class="small">
        <strong>⚠ Đơn hàng #{{ pendingVnpayOrder.orderCode }} chưa hoàn tất thanh toán</strong>
        <span class="ms-2">
          <span v-if="pendingCountdown > 0">
            — Còn <strong>{{ formatCountdown(pendingCountdown) }}</strong> để thanh toán
          </span>
          <span v-else>— Đã hết thời hạn, đơn sẽ bị hủy tự động</span>
        </span>
      </div>
      <div class="d-flex gap-2 flex-shrink-0">
        <button class="btn btn-sm btn-light fw-bold"
          :disabled="retrying || pendingCountdown <= 0"
          @click="retryVnpay">
          <span v-if="retrying" class="spinner-border spinner-border-sm me-1"></span>
          💳 Thanh toán ngay
        </button>
        <button class="btn btn-sm btn-outline-light" @click="cancelPendingVnpay">
          Hủy đơn
        </button>
      </div>
    </div>

    <main>
      <RouterView />
    </main>
    <Footer />
    <CompareBar />
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { useCartStore } from './stores/cartStore'
import { useAuthStore } from './stores/authStore'
import api from './api/axios'
import Navbar from './components/Navbar.vue'
import Footer from './components/Footer.vue'
import CompareBar from './components/CompareBar.vue'

const cartStore = useCartStore()
const authStore = useAuthStore()

const pendingVnpayOrder = ref(null)
const pendingCountdown = ref(0)
const retrying = ref(false)
let countdownTimer = null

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

function startCountdown() {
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

async function fetchPendingVnpay() {
  if (!authStore.isLoggedIn) { pendingVnpayOrder.value = null; return }
  try {
    const res = await api.get('/orders/my/pending-vnpay')
    if (res.data.data) {
      pendingVnpayOrder.value = res.data.data
      startCountdown()
    } else {
      pendingVnpayOrder.value = null
    }
  } catch {
    pendingVnpayOrder.value = null
  }
}

async function retryVnpay() {
  if (!pendingVnpayOrder.value || retrying.value) return
  retrying.value = true
  try {
    const vnRes = await api.post('/payment/vnpay/create', { orderId: pendingVnpayOrder.value.id })
    window.location.href = vnRes.data.data.paymentUrl
  } catch {
    alert('Không thể tạo link thanh toán, vui lòng thử lại.')
  } finally {
    retrying.value = false
  }
}

async function cancelPendingVnpay() {
  if (!pendingVnpayOrder.value) return
  if (!confirm(`Hủy đơn hàng #${pendingVnpayOrder.value.orderCode}? Sản phẩm sẽ được trả về giỏ hàng.`)) return
  try {
    await api.post(`/orders/${pendingVnpayOrder.value.id}/cancel-vnpay`)
    pendingVnpayOrder.value = null
    if (countdownTimer) clearInterval(countdownTimer)
    await cartStore.fetchCart()
  } catch {
    alert('Không thể hủy đơn hàng, vui lòng thử lại.')
  }
}

// Kiểm tra khi đăng nhập/đăng xuất
watch(() => authStore.isLoggedIn, () => fetchPendingVnpay())

onMounted(() => {
  cartStore.fetchCart()
  fetchPendingVnpay()
})

onUnmounted(() => { if (countdownTimer) clearInterval(countdownTimer) })
</script>