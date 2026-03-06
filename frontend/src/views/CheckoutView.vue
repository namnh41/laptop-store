<!-- src/views/CheckoutView.vue -->
<template>
    <div class="container py-4">
        <h3 class="fw-bold mb-4">📦 Đặt hàng</h3>

        <!-- Giỏ hàng trống -->
        <div v-if="!cartStore.cart.items?.length" class="text-center py-5">
            <div class="fs-1">🛒</div>
            <h5>Giỏ hàng trống</h5>
            <RouterLink to="/laptops" class="btn btn-primary mt-2">Tiếp tục mua sắm</RouterLink>
        </div>

        <div v-else class="row g-4">

            <!-- Form thông tin giao hàng -->
            <div class="col-lg-7">

                <!-- Thông tin người nhận -->
                <div class="card border-0 shadow-sm p-4 mb-3">
                    <h5 class="fw-bold mb-3">📍 Thông tin giao hàng</h5>

                    <div class="mb-3">
                        <label class="form-label fw-bold">Họ tên người nhận *</label>
                        <input v-model="form.recipientName" type="text" class="form-control"
                            :class="{ 'is-invalid': errors.recipientName }" placeholder="Nguyễn Văn A">
                        <div class="invalid-feedback">{{ errors.recipientName }}</div>
                    </div>

                    <div class="mb-3">
                        <label class="form-label fw-bold">Số điện thoại *</label>
                        <input v-model="form.recipientPhone" type="tel" class="form-control"
                            :class="{ 'is-invalid': errors.recipientPhone }" placeholder="0912 345 678">
                        <div class="invalid-feedback">{{ errors.recipientPhone }}</div>
                    </div>

                    <div class="row g-2 mb-3">
                        <div class="col-md-4">
                            <label class="form-label fw-bold">Tỉnh/Thành phố *</label>
                            <input v-model="form.province" type="text" class="form-control"
                                :class="{ 'is-invalid': errors.province }" placeholder="TP. Hà Nội">
                            <div class="invalid-feedback">{{ errors.province }}</div>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label fw-bold">Quận/Huyện *</label>
                            <input v-model="form.district" type="text" class="form-control"
                                :class="{ 'is-invalid': errors.district }" placeholder="Quận Ba Đình">
                            <div class="invalid-feedback">{{ errors.district }}</div>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label fw-bold">Phường/Xã *</label>
                            <input v-model="form.ward" type="text" class="form-control"
                                :class="{ 'is-invalid': errors.ward }" placeholder="Phường Phương Mai">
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

                    <!-- Danh sách sản phẩm -->
                    <div v-for="item in cartStore.cart.items" :key="item.variantId" class="d-flex gap-3 mb-3">
                        <img :src="item.thumbnail || '/placeholder.jpg'" class="rounded"
                            style="width:60px; height:50px; object-fit:cover; flex-shrink:0">
                        <div class="flex-grow-1">
                            <p class="mb-0 fw-bold small">{{ item.laptopName }}</p>
                            <p class="text-muted mb-0" style="font-size: 0.75rem">{{ item.variantInfo }}</p>
                            <p class="mb-0 small">
                                {{ formatPrice(item.unitPrice) }} × {{ item.quantity }}
                            </p>
                        </div>
                        <span class="fw-bold text-danger small">{{ formatPrice(item.subtotal) }}</span>
                    </div>

                    <hr>

                    <div class="d-flex justify-content-between mb-2">
                        <span class="text-muted">Tạm tính</span>
                        <span>{{ formatPrice(cartStore.totalPrice) }}</span>
                    </div>
                    <div class="d-flex justify-content-between mb-2">
                        <span class="text-muted">Phí vận chuyển</span>
                        <span class="text-success">Miễn phí</span>
                    </div>
                    <hr>
                    <div class="d-flex justify-content-between mb-4">
                        <span class="fw-bold fs-5">Tổng cộng</span>
                        <span class="fw-bold fs-5 text-danger">{{ formatPrice(cartStore.totalPrice) }}</span>
                    </div>

                    <!-- Lỗi -->
                    <div v-if="orderError" class="alert alert-danger py-2 small">
                        {{ orderError }}
                    </div>

                    <!-- Nút đặt hàng -->
                    <button class="btn btn-primary w-100 btn-lg" @click="submitOrder" :disabled="submitting">
                        <span v-if="submitting" class="spinner-border spinner-border-sm me-2"></span>
                        {{ submitting ? 'Đang xử lý...' : '✅ Xác nhận đặt hàng' }}
                    </button>

                    <RouterLink to="/cart" class="btn btn-outline-secondary w-100 mt-2">
                        ← Quay lại giỏ hàng
                    </RouterLink>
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

                        <!-- Gợi ý đăng ký nếu chưa đăng nhập -->
                        <div v-if="!authStore.isLoggedIn" class="alert alert-info mt-4 text-start">
                            <p class="fw-bold mb-1">💡 Đăng ký tài khoản để:</p>
                            <ul class="small mb-2">
                                <li>Theo dõi trạng thái đơn hàng</li>
                                <li>Xem lại lịch sử mua hàng</li>
                                <li>Nhận ưu đãi dành riêng cho thành viên</li>
                            </ul>
                            <RouterLink to="/register" class="btn btn-info btn-sm w-100 text-white">
                                Đăng ký ngay miễn phí →
                            </RouterLink>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useCartStore } from '../stores/cartStore'
import { useAuthStore } from '../stores/authStore'
import { orderApi } from '../api/productApi'

const cartStore = useCartStore()
const authStore = useAuthStore()

const submitting = ref(false)
const orderError = ref('')
const successOrder = ref(null)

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
    { value: 'BANK_TRANSFER', icon: '🏦', label: 'Chuyển khoản', desc: 'Chuyển khoản ngân hàng' },
    { value: 'VNPAY', icon: '💳', label: 'VNPay', desc: 'Thanh toán qua VNPay' },
    { value: 'MOMO', icon: '📱', label: 'MoMo', desc: 'Thanh toán qua MoMo' },
]

onMounted(() => cartStore.fetchCart())

function validate() {
    errors.value = {}
    if (!form.value.recipientName.trim()) errors.value.recipientName = 'Vui lòng nhập họ tên'
    if (!form.value.recipientPhone.trim()) errors.value.recipientPhone = 'Vui lòng nhập số điện thoại'
    if (!form.value.province.trim()) errors.value.province = 'Vui lòng nhập tỉnh/thành'
    if (!form.value.district.trim()) errors.value.district = 'Vui lòng nhập quận/huyện'
    if (!form.value.ward.trim()) errors.value.ward = 'Vui lòng nhập phường/xã'
    if (!form.value.address.trim()) errors.value.address = 'Vui lòng nhập địa chỉ'

    const phoneRegex = /^[0-9]{10,11}$/
    if (form.value.recipientPhone && !phoneRegex.test(form.value.recipientPhone.replace(/\s/g, ''))) {
        errors.value.recipientPhone = 'Số điện thoại không hợp lệ'
    }

    return Object.keys(errors.value).length === 0
}

async function submitOrder() {
    if (!validate()) return

    submitting.value = true
    orderError.value = ''

    try {
        const shippingAddress = `${form.value.address}, ${form.value.ward}, ${form.value.district}, ${form.value.province}`

        const res = await orderApi.createOrder({
            recipientName: form.value.recipientName,
            recipientPhone: form.value.recipientPhone,
            shippingAddress: shippingAddress,
            paymentMethod: form.value.paymentMethod,
            note: form.value.note || null,
        })

        successOrder.value = res.data.data
        cartStore.cart = { items: [], total: 0, totalItems: 0 } // ← xóa local trước
        await cartStore.fetchCart() // Cập nhật lại giỏ hàng (đã trống)

    } catch (e) {
        orderError.value = e.response?.data?.message || 'Có lỗi xảy ra, vui lòng thử lại'
    } finally {
        submitting.value = false
    }
}

function formatPrice(price) {
    return new Intl.NumberFormat('vi-VN', {
        style: 'currency',
        currency: 'VND'
    }).format(price)
}
</script>