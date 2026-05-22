<!-- src/views/RegisterView.vue -->
<template>
    <div class="min-vh-100 d-flex align-items-center py-4" style="background: var(--bg-gradient); position: relative; overflow: hidden;">
        <!-- Decorative background shapes -->
        <div style="position: absolute; top: -10%; left: -5%; width: 400px; height: 400px; background: rgba(79, 70, 229, 0.2); border-radius: 50%; filter: blur(60px);"></div>
        <div style="position: absolute; bottom: -10%; right: -5%; width: 400px; height: 400px; background: rgba(14, 165, 233, 0.2); border-radius: 50%; filter: blur(60px);"></div>

        <div class="container position-relative z-index-1">
            <div class="row justify-content-center">
                <div class="col-md-6 col-lg-5">
                    <div class="card glass-card p-4 p-md-5">

                        <!-- Header -->
                        <div class="text-center mb-4">
                            <RouterLink to="/" class="text-decoration-none">
                                <h3 class="fw-bold text-primary mb-0" style="letter-spacing: -0.5px;">LaptopStore</h3>
                            </RouterLink>
                            <h5 class="fw-bold mt-3 mb-1">Tạo tài khoản</h5>
                            <p class="text-muted small">Đăng ký để theo dõi đơn hàng và nhận ưu đãi!</p>
                        </div>

                        <!-- Form -->
                        <div class="mb-3">
                            <label class="form-label fw-bold small text-muted text-uppercase" style="letter-spacing: 0.5px;">Họ và tên</label>
                            <input v-model="form.fullName" type="text" class="form-control form-control-lg"
                                :class="{ 'is-invalid': errors.fullName }" placeholder="Nguyễn Văn A">
                            <div class="invalid-feedback">{{ errors.fullName }}</div>
                        </div>

                        <div class="mb-3">
                            <label class="form-label fw-bold small text-muted text-uppercase" style="letter-spacing: 0.5px;">Email</label>
                            <input v-model="form.email" type="email" class="form-control form-control-lg"
                                :class="{ 'is-invalid': errors.email }" placeholder="example@gmail.com">
                            <div class="invalid-feedback">{{ errors.email }}</div>
                        </div>

                        <div class="mb-3">
                            <label class="form-label fw-bold small text-muted text-uppercase" style="letter-spacing: 0.5px;">Mật khẩu</label>
                            <div class="input-group input-group-lg">
                                <input v-model="form.password" :type="showPassword ? 'text' : 'password'"
                                    class="form-control" :class="{ 'is-invalid': errors.password }"
                                    placeholder="Ít nhất 6 ký tự">
                                <button class="btn btn-outline-secondary bg-white border-start-0" type="button"
                                    @click="showPassword = !showPassword" style="border-color: #e2e8f0;">
                                    {{ showPassword ? '🙈' : '👁️' }}
                                </button>
                                <div class="invalid-feedback">{{ errors.password }}</div>
                            </div>
                            <!-- Password strength -->
                            <div v-if="form.password" class="mt-2">
                                <div class="progress" style="height: 4px; border-radius: 2px;">
                                    <div class="progress-bar transition-all" :class="passwordStrength.color"
                                        :style="{ width: passwordStrength.width }">
                                    </div>
                                </div>
                                <small class="fw-medium mt-1 d-block" :class="passwordStrength.textColor">
                                    {{ passwordStrength.label }}
                                </small>
                            </div>
                        </div>

                        <div class="mb-4">
                            <label class="form-label fw-bold small text-muted text-uppercase" style="letter-spacing: 0.5px;">Xác nhận mật khẩu</label>
                            <input v-model="form.confirmPassword" :type="showPassword ? 'text' : 'password'"
                                class="form-control form-control-lg" :class="{ 'is-invalid': errors.confirmPassword }"
                                placeholder="Nhập lại mật khẩu">
                            <div class="invalid-feedback">{{ errors.confirmPassword }}</div>
                        </div>

                        <!-- Lỗi đăng ký -->
                        <div v-if="registerError" class="alert alert-danger py-2 small border-0 shadow-sm rounded-3">
                            <i class="bi bi-exclamation-circle-fill me-1"></i> {{ registerError }}
                        </div>

                        <!-- Nút đăng ký -->
                        <button class="btn btn-primary w-100 btn-lg mb-4" @click="handleRegister" :disabled="loading" style="border-radius: 0.75rem;">
                            <span v-if="loading" class="spinner-border spinner-border-sm me-2"></span>
                            {{ loading ? 'Đang xử lý...' : 'Đăng ký tài khoản' }}
                        </button>

                        <!-- Divider -->
                        <div class="d-flex align-items-center mb-4">
                            <hr class="flex-grow-1" style="opacity: 0.15;">
                            <span class="mx-3 text-muted small fw-medium text-uppercase" style="letter-spacing: 1px;">Hoặc</span>
                            <hr class="flex-grow-1" style="opacity: 0.15;">
                        </div>

                        <!-- Google Register -->
                        <button class="btn btn-light w-100 mb-4 shadow-sm border-0 d-flex justify-content-center align-items-center gap-2" @click="handleGoogleLogin" style="border-radius: 0.75rem; padding: 0.6rem;">
                            <img src="https://www.google.com/favicon.ico" width="20">
                            <span class="fw-medium text-dark">Đăng ký bằng Google</span>
                        </button>

                        <!-- Link đăng nhập -->
                        <p class="text-center text-muted small mb-0">
                            Đã có tài khoản?
                            <RouterLink to="/login" class="text-primary fw-bold text-decoration-none ms-1">
                                Đăng nhập
                            </RouterLink>
                        </p>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/authStore'

const router = useRouter()
const authStore = useAuthStore()

const form = ref({ fullName: '', email: '', password: '', confirmPassword: '' })
const errors = ref({})
const registerError = ref('')
const loading = ref(false)
const showPassword = ref(false)

// Độ mạnh mật khẩu
const passwordStrength = computed(() => {
    const p = form.value.password
    if (!p) return {}
    if (p.length < 6) return { width: '25%', color: 'bg-danger', textColor: 'text-danger', label: 'Quá yếu' }
    if (p.length < 8) return { width: '50%', color: 'bg-warning', textColor: 'text-warning', label: 'Yếu' }
    if (p.length < 12) return { width: '75%', color: 'bg-info', textColor: 'text-info', label: 'Trung bình' }
    return { width: '100%', color: 'bg-success', textColor: 'text-success', label: 'Mạnh' }
})

function validate() {
    errors.value = {}
    if (!form.value.fullName.trim()) errors.value.fullName = 'Vui lòng nhập họ tên'
    if (!form.value.email.trim()) errors.value.email = 'Vui lòng nhập email'
    if (!form.value.password) errors.value.password = 'Vui lòng nhập mật khẩu'

    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
    if (form.value.email && !emailRegex.test(form.value.email)) {
        errors.value.email = 'Email không hợp lệ'
    }
    if (form.value.password && form.value.password.length < 6) {
        errors.value.password = 'Mật khẩu tối thiểu 6 ký tự'
    }
    if (form.value.password !== form.value.confirmPassword) {
        errors.value.confirmPassword = 'Mật khẩu xác nhận không khớp'
    }
    return Object.keys(errors.value).length === 0
}

async function handleRegister() {
    if (!validate()) return
    loading.value = true
    registerError.value = ''
    try {
        await authStore.register(form.value.email, form.value.password, form.value.fullName)
        router.push('/')
    } catch (e) {
        registerError.value = e.response?.data?.message || 'Có lỗi xảy ra, vui lòng thử lại'
    } finally {
        loading.value = false
    }
}

function handleGoogleLogin() {
    alert('Tính năng đang được phát triển!')
}
</script>