<!-- src/views/RegisterView.vue -->
<template>
    <div class="min-vh-100 d-flex align-items-center bg-light py-4">
        <div class="container">
            <div class="row justify-content-center">
                <div class="col-md-5">
                    <div class="card border-0 shadow-sm p-4">

                        <!-- Header -->
                        <div class="text-center mb-4">
                            <RouterLink to="/" class="text-decoration-none">
                                <h4 class="fw-bold text-primary">🖥️ LaptopStore</h4>
                            </RouterLink>
                            <h5 class="fw-bold mt-2">Tạo tài khoản</h5>
                            <p class="text-muted small">Đăng ký để theo dõi đơn hàng và nhận ưu đãi!</p>
                        </div>

                        <!-- Form -->
                        <div class="mb-3">
                            <label class="form-label fw-bold">Họ và tên</label>
                            <input v-model="form.fullName" type="text" class="form-control"
                                :class="{ 'is-invalid': errors.fullName }" placeholder="Nguyễn Văn A">
                            <div class="invalid-feedback">{{ errors.fullName }}</div>
                        </div>

                        <div class="mb-3">
                            <label class="form-label fw-bold">Email</label>
                            <input v-model="form.email" type="email" class="form-control"
                                :class="{ 'is-invalid': errors.email }" placeholder="example@gmail.com">
                            <div class="invalid-feedback">{{ errors.email }}</div>
                        </div>

                        <div class="mb-3">
                            <label class="form-label fw-bold">Mật khẩu</label>
                            <div class="input-group">
                                <input v-model="form.password" :type="showPassword ? 'text' : 'password'"
                                    class="form-control" :class="{ 'is-invalid': errors.password }"
                                    placeholder="Ít nhất 6 ký tự">
                                <button class="btn btn-outline-secondary" type="button"
                                    @click="showPassword = !showPassword">
                                    {{ showPassword ? '🙈' : '👁️' }}
                                </button>
                                <div class="invalid-feedback">{{ errors.password }}</div>
                            </div>
                            <!-- Password strength -->
                            <div v-if="form.password" class="mt-1">
                                <div class="progress" style="height: 4px">
                                    <div class="progress-bar" :class="passwordStrength.color"
                                        :style="{ width: passwordStrength.width }">
                                    </div>
                                </div>
                                <small :class="passwordStrength.textColor">
                                    {{ passwordStrength.label }}
                                </small>
                            </div>
                        </div>

                        <div class="mb-3">
                            <label class="form-label fw-bold">Xác nhận mật khẩu</label>
                            <input v-model="form.confirmPassword" :type="showPassword ? 'text' : 'password'"
                                class="form-control" :class="{ 'is-invalid': errors.confirmPassword }"
                                placeholder="Nhập lại mật khẩu">
                            <div class="invalid-feedback">{{ errors.confirmPassword }}</div>
                        </div>

                        <!-- Lỗi đăng ký -->
                        <div v-if="registerError" class="alert alert-danger py-2 small">
                            {{ registerError }}
                        </div>

                        <!-- Nút đăng ký -->
                        <button class="btn btn-primary w-100 btn-lg mb-3" @click="handleRegister" :disabled="loading">
                            <span v-if="loading" class="spinner-border spinner-border-sm me-2"></span>
                            {{ loading ? 'Đang đăng ký...' : 'Đăng ký' }}
                        </button>

                        <!-- Divider -->
                        <div class="d-flex align-items-center mb-3">
                            <hr class="flex-grow-1">
                            <span class="mx-2 text-muted small">hoặc</span>
                            <hr class="flex-grow-1">
                        </div>

                        <!-- Google Register -->
                        <div id="google-register-btn" class="d-flex justify-content-center mb-3"></div>
                        <div v-if="googleError" class="alert alert-danger py-2 small mb-2">{{ googleError }}</div>

                        <!-- Link đăng nhập -->
                        <p class="text-center text-muted small mb-0">
                            Đã có tài khoản?
                            <RouterLink to="/login" class="text-primary fw-bold text-decoration-none">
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
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/authStore'

const router = useRouter()
const authStore = useAuthStore()
const googleError = ref('')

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

function decodeJwtPayload(token) {
    const base64 = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')
    const bytes = Uint8Array.from(atob(base64), c => c.charCodeAt(0))
    return JSON.parse(new TextDecoder().decode(bytes))
}

async function handleGoogleCredential(response) {
    googleError.value = ''
    try {
        const payload = decodeJwtPayload(response.credential)
        await authStore.loginWithGoogle(payload.sub, payload.email, payload.name, payload.picture)
        router.push('/')
    } catch (e) {
        googleError.value = e.response?.data?.message || 'Đăng nhập Google thất bại'
    }
}

onMounted(() => {
    const clientId = import.meta.env.VITE_GOOGLE_CLIENT_ID
    if (!clientId || clientId === 'YOUR_GOOGLE_CLIENT_ID_HERE') return

    const script = document.createElement('script')
    script.src = 'https://accounts.google.com/gsi/client'
    script.async = true
    script.defer = true
    script.onload = () => {
        window.google.accounts.id.initialize({
            client_id: clientId,
            callback: handleGoogleCredential,
        })
        window.google.accounts.id.renderButton(
            document.getElementById('google-register-btn'),
            { theme: 'outline', size: 'large', width: 340, text: 'signup_with', locale: 'vi' }
        )
    }
    document.head.appendChild(script)
})
</script>