<!-- src/views/ProfileView.vue -->
<template>
    <div class="container py-4">
        <div class="row g-4">

            <!-- Sidebar -->
            <div class="col-lg-3">
                <div class="card border-0 shadow-sm p-4 text-center mb-3">
                    <!-- Avatar -->
                    <div class="avatar-wrap mx-auto mb-3" @click="triggerAvatarInput" title="Đổi ảnh đại diện">
                        <img v-if="avatarPreview || profile?.avatarUrl"
                            :src="avatarPreview || resolveAvatarUrl(profile.avatarUrl)"
                            class="rounded-circle avatar-img" alt="Avatar">
                        <div v-else class="avatar-initials">{{ initials }}</div>
                        <div class="avatar-overlay">📷</div>
                    </div>
                    <input ref="avatarInput" type="file" accept="image/*" class="d-none"
                        @change="onAvatarSelected">

                    <!-- Upload button khi đã chọn file -->
                    <div v-if="avatarFile" class="mb-2 d-flex gap-2 justify-content-center">
                        <button class="btn btn-primary btn-sm" :disabled="uploadingAvatar" @click="uploadAvatar">
                            <span v-if="uploadingAvatar" class="spinner-border spinner-border-sm me-1"></span>
                            Lưu ảnh
                        </button>
                        <button class="btn btn-outline-secondary btn-sm" @click="cancelAvatar">Hủy</button>
                    </div>
                    <div v-if="avatarError" class="text-danger small mb-2">{{ avatarError }}</div>

                    <h6 class="fw-bold mb-1">{{ profile?.fullName || '---' }}</h6>
                    <p class="text-muted small mb-0">{{ profile?.email }}</p>
                </div>

                <div class="list-group list-group-flush shadow-sm rounded">
                    <button v-for="tab in tabs" :key="tab.key"
                        class="list-group-item list-group-item-action d-flex align-items-center gap-2 py-3"
                        :class="{ active: activeTab === tab.key }"
                        @click="activeTab = tab.key">
                        <span>{{ tab.icon }}</span>
                        <span>{{ tab.label }}</span>
                    </button>
                    <RouterLink to="/orders"
                        class="list-group-item list-group-item-action d-flex align-items-center gap-2 py-3">
                        <span>📦</span>
                        <span>Lịch sử đơn hàng</span>
                    </RouterLink>
                    <RouterLink to="/my-returns"
                        class="list-group-item list-group-item-action d-flex align-items-center gap-2 py-3">
                        <span>🔄</span>
                        <span>Đơn trả hàng</span>
                    </RouterLink>
                </div>
            </div>

            <!-- Content -->
            <div class="col-lg-9">
                <div v-if="loading" class="text-center py-5">
                    <div class="spinner-border text-primary"></div>
                </div>

                <template v-else>

                    <!-- Tab: Thông tin cá nhân -->
                    <div v-if="activeTab === 'info'" class="card border-0 shadow-sm p-4">
                        <h5 class="fw-bold mb-4">👤 Thông tin cá nhân</h5>
                        <div v-if="infoSuccess" class="alert alert-success py-2">{{ infoSuccess }}</div>
                        <div v-if="infoError" class="alert alert-danger py-2">{{ infoError }}</div>

                        <form @submit.prevent="saveProfile">
                            <div class="row g-3">
                                <div class="col-md-6">
                                    <label class="form-label fw-semibold">Email</label>
                                    <input :value="profile?.email" type="email" class="form-control bg-light" readonly>
                                    <div class="form-text">Email không thể thay đổi</div>
                                </div>
                                <div class="col-md-6">
                                    <label class="form-label fw-semibold">Họ và tên *</label>
                                    <input v-model="infoForm.fullName" type="text" class="form-control"
                                        :class="{ 'is-invalid': infoErrors.fullName }"
                                        placeholder="Nguyễn Văn A">
                                    <div class="invalid-feedback">{{ infoErrors.fullName }}</div>
                                </div>
                                <div class="col-md-6">
                                    <label class="form-label fw-semibold">Số điện thoại</label>
                                    <input v-model="infoForm.phone" type="tel" class="form-control"
                                        :class="{ 'is-invalid': infoErrors.phone }"
                                        placeholder="0912 345 678" maxlength="10"
                                        @input="infoForm.phone = infoForm.phone.replace(/\D/g, '')">
                                    <div class="invalid-feedback">{{ infoErrors.phone }}</div>
                                </div>
                                <div class="col-md-6">
                                    <label class="form-label fw-semibold">Ngày sinh</label>
                                    <input v-model="infoForm.dateOfBirth" type="date" class="form-control">
                                </div>
                            </div>
                            <div class="mt-4">
                                <button type="submit" class="btn btn-primary px-4" :disabled="savingInfo">
                                    <span v-if="savingInfo" class="spinner-border spinner-border-sm me-2"></span>
                                    Lưu thay đổi
                                </button>
                            </div>
                        </form>
                    </div>

                    <!-- Tab: Địa chỉ -->
                    <div v-else-if="activeTab === 'address'" class="card border-0 shadow-sm p-4">
                        <div class="d-flex justify-content-between align-items-center mb-4">
                            <h5 class="fw-bold mb-0">📍 Địa chỉ của tôi</h5>
                            <button class="btn btn-outline-primary btn-sm" @click="toggleAddressForm">
                                {{ showAddressForm ? 'Hủy' : '+ Thêm địa chỉ mới' }}
                            </button>
                        </div>
                        <div v-if="addrSuccess" class="alert alert-success py-2">{{ addrSuccess }}</div>
                        <div v-if="addrError" class="alert alert-danger py-2">{{ addrError }}</div>

                        <!-- Form thêm địa chỉ -->
                        <div v-if="showAddressForm" class="border rounded p-3 mb-4 bg-light">
                            <h6 class="fw-bold mb-3">Địa chỉ mới</h6>
                            <form @submit.prevent="addAddress">
                                <div class="row g-2">
                                    <div class="col-md-6">
                                        <label class="form-label small fw-semibold">Họ tên người nhận *</label>
                                        <input v-model="addrForm.fullName" type="text"
                                            class="form-control form-control-sm"
                                            :class="{ 'is-invalid': addrErrors.fullName }"
                                            placeholder="Nguyễn Văn A">
                                        <div class="invalid-feedback">{{ addrErrors.fullName }}</div>
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label small fw-semibold">Số điện thoại *</label>
                                        <input v-model="addrForm.phone" type="tel"
                                            class="form-control form-control-sm"
                                            :class="{ 'is-invalid': addrErrors.phone }"
                                            placeholder="0912 345 678" maxlength="10"
                                            @input="addrForm.phone = addrForm.phone.replace(/\D/g, '')">
                                        <div class="invalid-feedback">{{ addrErrors.phone }}</div>
                                    </div>

                                    <!-- Tỉnh/Thành phố -->
                                    <div class="col-md-4">
                                        <label class="form-label small fw-semibold">Tỉnh/Thành phố *</label>
                                        <select v-model="addrForm.provinceCode"
                                            class="form-select form-select-sm"
                                            :class="{ 'is-invalid': addrErrors.province }"
                                            @change="onProvinceChange">
                                            <option value="">-- Chọn tỉnh/thành --</option>
                                            <option v-for="p in provinces" :key="p.Id" :value="p.Id">
                                                {{ p.Name }}
                                            </option>
                                        </select>
                                        <div class="invalid-feedback">{{ addrErrors.province }}</div>
                                    </div>

                                    <!-- Quận/Huyện -->
                                    <div class="col-md-4">
                                        <label class="form-label small fw-semibold">Quận/Huyện *</label>
                                        <select v-model="addrForm.districtCode"
                                            class="form-select form-select-sm"
                                            :class="{ 'is-invalid': addrErrors.district }"
                                            :disabled="!addrForm.provinceCode || loadingDistricts"
                                            @change="onDistrictChange">
                                            <option value="">
                                                {{ loadingDistricts ? 'Đang tải...' : '-- Chọn quận/huyện --' }}
                                            </option>
                                            <option v-for="d in districts" :key="d.Id" :value="d.Id">
                                                {{ d.Name }}
                                            </option>
                                        </select>
                                        <div class="invalid-feedback">{{ addrErrors.district }}</div>
                                    </div>

                                    <!-- Phường/Xã -->
                                    <div class="col-md-4">
                                        <label class="form-label small fw-semibold">Phường/Xã *</label>
                                        <select v-model="addrForm.wardCode"
                                            class="form-select form-select-sm"
                                            :class="{ 'is-invalid': addrErrors.ward }"
                                            :disabled="!addrForm.districtCode || loadingWards"
                                            @change="onWardChange">
                                            <option value="">
                                                {{ loadingWards ? 'Đang tải...' : '-- Chọn phường/xã --' }}
                                            </option>
                                            <option v-for="w in wards" :key="w.Id" :value="w.Id">
                                                {{ w.Name }}
                                            </option>
                                        </select>
                                        <div class="invalid-feedback">{{ addrErrors.ward }}</div>
                                    </div>

                                    <div class="col-12">
                                        <label class="form-label small fw-semibold">Địa chỉ cụ thể *</label>
                                        <input v-model="addrForm.address" type="text"
                                            class="form-control form-control-sm"
                                            :class="{ 'is-invalid': addrErrors.address }"
                                            placeholder="Số nhà, tên đường...">
                                        <div class="invalid-feedback">{{ addrErrors.address }}</div>
                                    </div>
                                    <div class="col-12">
                                        <div class="form-check mt-1">
                                            <input v-model="addrForm.isDefault" class="form-check-input"
                                                type="checkbox" id="addrDefault">
                                            <label class="form-check-label small" for="addrDefault">
                                                Đặt làm địa chỉ mặc định
                                            </label>
                                        </div>
                                    </div>
                                </div>
                                <div class="mt-3 d-flex gap-2">
                                    <button type="submit" class="btn btn-primary btn-sm px-4" :disabled="savingAddr">
                                        <span v-if="savingAddr" class="spinner-border spinner-border-sm me-1"></span>
                                        Lưu địa chỉ
                                    </button>
                                    <button type="button" class="btn btn-outline-secondary btn-sm"
                                        @click="showAddressForm = false">Hủy</button>
                                </div>
                            </form>
                        </div>

                        <!-- Danh sách địa chỉ -->
                        <div v-if="addresses.length === 0 && !showAddressForm"
                            class="text-center text-muted py-4">
                            <div class="fs-3 mb-2">📍</div>
                            <p>Bạn chưa có địa chỉ nào. Thêm địa chỉ để đặt hàng nhanh hơn.</p>
                        </div>

                        <div v-for="addr in addresses" :key="addr.id"
                            class="border rounded p-3 mb-3"
                            :class="addr.isDefault ? 'border-primary' : ''">
                            <div class="d-flex justify-content-between align-items-start">
                                <div>
                                    <div class="d-flex align-items-center gap-2 mb-1">
                                        <span class="fw-bold">{{ addr.fullName }}</span>
                                        <span class="text-muted">|</span>
                                        <span class="text-muted small">{{ addr.phone }}</span>
                                        <span v-if="addr.isDefault"
                                            class="badge bg-primary bg-opacity-10 text-primary border border-primary small">
                                            Mặc định
                                        </span>
                                    </div>
                                    <div class="text-muted small">
                                        {{ addr.address }}, {{ addr.ward }}, {{ addr.district }}, {{ addr.province }}
                                    </div>
                                </div>
                                <div class="d-flex gap-2 ms-3 flex-shrink-0">
                                    <button v-if="!addr.isDefault" class="btn btn-outline-primary btn-sm"
                                        @click="setDefault(addr.id)">Mặc định</button>
                                    <button class="btn btn-outline-danger btn-sm"
                                        @click="deleteAddress(addr.id)">Xóa</button>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- Tab: Đổi mật khẩu -->
                    <div v-else-if="activeTab === 'password'" class="card border-0 shadow-sm p-4">
                        <h5 class="fw-bold mb-4">🔒 Đổi mật khẩu</h5>

                        <div v-if="profile?.provider !== 'LOCAL'"
                            class="alert alert-info d-flex align-items-center gap-2">
                            <span class="fs-5">ℹ️</span>
                            <div>Tài khoản của bạn đăng nhập qua <strong>Google</strong>.
                                Vui lòng thay đổi mật khẩu trong cài đặt Google.</div>
                        </div>

                        <template v-else>
                            <div v-if="pwSuccess" class="alert alert-success py-2">{{ pwSuccess }}</div>
                            <div v-if="pwError" class="alert alert-danger py-2">{{ pwError }}</div>

                            <form @submit.prevent="changePassword" style="max-width: 440px">
                                <div class="mb-3">
                                    <label class="form-label fw-semibold">Mật khẩu hiện tại *</label>
                                    <div class="input-group">
                                        <input v-model="pwForm.currentPassword"
                                            :type="showPw.current ? 'text' : 'password'"
                                            class="form-control"
                                            :class="{ 'is-invalid': pwErrors.currentPassword }"
                                            placeholder="Nhập mật khẩu hiện tại">
                                        <button type="button" class="btn btn-outline-secondary"
                                            @click="showPw.current = !showPw.current">
                                            {{ showPw.current ? '🙈' : '👁️' }}
                                        </button>
                                        <div class="invalid-feedback">{{ pwErrors.currentPassword }}</div>
                                    </div>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label fw-semibold">Mật khẩu mới *</label>
                                    <div class="input-group">
                                        <input v-model="pwForm.newPassword"
                                            :type="showPw.new ? 'text' : 'password'"
                                            class="form-control"
                                            :class="{ 'is-invalid': pwErrors.newPassword }"
                                            placeholder="Ít nhất 6 ký tự">
                                        <button type="button" class="btn btn-outline-secondary"
                                            @click="showPw.new = !showPw.new">
                                            {{ showPw.new ? '🙈' : '👁️' }}
                                        </button>
                                        <div class="invalid-feedback">{{ pwErrors.newPassword }}</div>
                                    </div>
                                </div>
                                <div class="mb-4">
                                    <label class="form-label fw-semibold">Xác nhận mật khẩu mới *</label>
                                    <div class="input-group">
                                        <input v-model="pwForm.confirmPassword"
                                            :type="showPw.confirm ? 'text' : 'password'"
                                            class="form-control"
                                            :class="{ 'is-invalid': pwErrors.confirmPassword }"
                                            placeholder="Nhập lại mật khẩu mới">
                                        <button type="button" class="btn btn-outline-secondary"
                                            @click="showPw.confirm = !showPw.confirm">
                                            {{ showPw.confirm ? '🙈' : '👁️' }}
                                        </button>
                                        <div class="invalid-feedback">{{ pwErrors.confirmPassword }}</div>
                                    </div>
                                </div>
                                <button type="submit" class="btn btn-primary px-4" :disabled="savingPw">
                                    <span v-if="savingPw" class="spinner-border spinner-border-sm me-2"></span>
                                    Đổi mật khẩu
                                </button>
                            </form>
                        </template>
                    </div>

                </template>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'
import { useAuthStore } from '../stores/authStore'
import api from '../api/axios'
import { loadAllProvinces } from '../composables/useProvinces'

const BACKEND = import.meta.env.VITE_API_URL || 'http://localhost:8080'

function resolveAvatarUrl(url) {
    if (!url) return null
    if (url.startsWith('http')) return url
    return `${BACKEND}${url}`
}

const authStore = useAuthStore()
const loading = ref(true)
const profile = ref(null)
const addresses = ref([])
const activeTab = ref('info')

const tabs = [
    { key: 'info', label: 'Thông tin cá nhân', icon: '👤' },
    { key: 'address', label: 'Địa chỉ của tôi', icon: '📍' },
    { key: 'password', label: 'Đổi mật khẩu', icon: '🔒' },
]

const initials = computed(() => {
    const name = profile.value?.fullName || profile.value?.email || '?'
    return name.charAt(0).toUpperCase()
})

// ==================== Avatar ====================
const avatarInput = ref(null)
const avatarFile = ref(null)
const avatarPreview = ref(null)
const uploadingAvatar = ref(false)
const avatarError = ref('')

function triggerAvatarInput() { avatarInput.value?.click() }

function onAvatarSelected(e) {
    const file = e.target.files?.[0]
    if (!file) return
    if (file.size > 5 * 1024 * 1024) { avatarError.value = 'Ảnh tối đa 5MB'; return }
    avatarError.value = ''
    avatarFile.value = file
    avatarPreview.value = URL.createObjectURL(file)
}

function cancelAvatar() {
    avatarFile.value = null
    avatarPreview.value = null
    avatarError.value = ''
    avatarInput.value.value = ''
}

async function uploadAvatar() {
    if (!avatarFile.value) return
    uploadingAvatar.value = true
    avatarError.value = ''
    const formData = new FormData()
    formData.append('file', avatarFile.value)
    try {
        const res = await api.post('/users/me/avatar', formData, {
            headers: { 'Content-Type': 'multipart/form-data' }
        })
        const fullUrl = resolveAvatarUrl(res.data.data.avatarUrl)
        profile.value = { ...profile.value, avatarUrl: res.data.data.avatarUrl }
        authStore.user = { ...authStore.user, avatarUrl: fullUrl }
        localStorage.setItem('user', JSON.stringify(authStore.user))
        cancelAvatar()
    } catch (e) {
        avatarError.value = e.response?.data?.message || 'Upload thất bại'
    } finally {
        uploadingAvatar.value = false
    }
}

// ==================== Profile info ====================
const infoForm = reactive({ fullName: '', phone: '', dateOfBirth: '' })
const infoErrors = reactive({ fullName: '', phone: '' })
const infoSuccess = ref('')
const infoError = ref('')
const savingInfo = ref(false)

function populateInfoForm() {
    infoForm.fullName = profile.value?.fullName || ''
    infoForm.phone = profile.value?.phone || ''
    infoForm.dateOfBirth = profile.value?.dateOfBirth || ''
}

const VN_PHONE_REGEX = /^0[3-9][0-9]{8}$/

async function saveProfile() {
    infoErrors.fullName = ''
    infoErrors.phone = ''
    infoSuccess.value = ''
    infoError.value = ''
    if (!infoForm.fullName.trim()) { infoErrors.fullName = 'Họ tên không được để trống'; return }
    if (infoForm.phone && !VN_PHONE_REGEX.test(infoForm.phone)) { infoErrors.phone = 'SĐT không hợp lệ (VD: 0912345678)'; return }
    savingInfo.value = true
    try {
        const res = await api.put('/users/me', {
            fullName: infoForm.fullName.trim(),
            phone: infoForm.phone || null,
            dateOfBirth: infoForm.dateOfBirth || null,
        })
        profile.value = { ...profile.value, ...res.data.data }
        authStore.user = { ...authStore.user, fullName: profile.value.fullName }
        localStorage.setItem('user', JSON.stringify(authStore.user))
        infoSuccess.value = 'Cập nhật thông tin thành công!'
        setTimeout(() => { infoSuccess.value = '' }, 3000)
    } catch (e) {
        infoError.value = e.response?.data?.message || 'Cập nhật thất bại'
    } finally {
        savingInfo.value = false
    }
}

// ==================== Provinces ====================
const allProvinces = ref([])
const provinces = computed(() => allProvinces.value)
const districts = ref([])
const wards = ref([])
const loadingDistricts = ref(false)
const loadingWards = ref(false)

async function fetchProvinces() {
    allProvinces.value = await loadAllProvinces()
}

function onProvinceChange() {
    addrForm.districtCode = ''
    addrForm.district = ''
    addrForm.wardCode = ''
    addrForm.ward = ''
    wards.value = []
    if (!addrForm.provinceCode) { districts.value = []; return }
    const p = allProvinces.value.find(x => x.Id === addrForm.provinceCode)
    addrForm.province = p?.Name || ''
    districts.value = p?.Districts || []
}

function onDistrictChange() {
    addrForm.wardCode = ''
    addrForm.ward = ''
    wards.value = []
    if (!addrForm.districtCode) return
    const p = allProvinces.value.find(x => x.Id === addrForm.provinceCode)
    const d = (p?.Districts || []).find(x => x.Id === addrForm.districtCode)
    addrForm.district = d?.Name || ''
    wards.value = d?.Wards || []
}

function onWardChange() {
    const p = allProvinces.value.find(x => x.Id === addrForm.provinceCode)
    const d = (p?.Districts || []).find(x => x.Id === addrForm.districtCode)
    const w = (d?.Wards || []).find(x => x.Id === addrForm.wardCode)
    addrForm.ward = w?.Name || ''
}

// ==================== Addresses ====================
const showAddressForm = ref(false)
const addrForm = reactive({
    fullName: '', phone: '',
    provinceCode: '', province: '',
    districtCode: '', district: '',
    wardCode: '', ward: '',
    address: '', isDefault: false
})
const addrErrors = reactive({ fullName: '', phone: '', province: '', district: '', ward: '', address: '' })
const addrSuccess = ref('')
const addrError = ref('')
const savingAddr = ref(false)

function toggleAddressForm() {
    showAddressForm.value = !showAddressForm.value
    if (showAddressForm.value) {
        Object.assign(addrForm, {
            fullName: '', phone: '',
            provinceCode: '', province: '',
            districtCode: '', district: '',
            wardCode: '', ward: '',
            address: '', isDefault: false
        })
        districts.value = []
        wards.value = []
        Object.keys(addrErrors).forEach(k => { addrErrors[k] = '' })
    }
}

function validateAddrForm() {
    let ok = true
    const checks = { fullName: addrForm.fullName, phone: addrForm.phone, province: addrForm.province, district: addrForm.district, ward: addrForm.ward, address: addrForm.address }
    Object.entries(checks).forEach(([k, v]) => {
        if (!v?.trim()) { addrErrors[k] = 'Trường này không được để trống'; ok = false }
        else addrErrors[k] = ''
    })
    if (addrForm.phone && !VN_PHONE_REGEX.test(addrForm.phone)) {
        addrErrors.phone = 'SĐT không hợp lệ (VD: 0912345678)'
        ok = false
    }
    return ok
}

async function addAddress() {
    addrSuccess.value = ''
    addrError.value = ''
    if (!validateAddrForm()) return
    savingAddr.value = true
    try {
        await api.post('/users/me/addresses', {
            fullName: addrForm.fullName,
            phone: addrForm.phone,
            province: addrForm.province,
            district: addrForm.district,
            ward: addrForm.ward,
            address: addrForm.address,
            isDefault: addrForm.isDefault,
        })
        await fetchAddresses()
        showAddressForm.value = false
        addrSuccess.value = 'Đã thêm địa chỉ mới!'
        setTimeout(() => { addrSuccess.value = '' }, 3000)
    } catch (e) {
        addrError.value = e.response?.data?.message || 'Thêm địa chỉ thất bại'
    } finally {
        savingAddr.value = false
    }
}

async function setDefault(id) {
    try {
        await api.patch(`/users/me/addresses/${id}/default`)
        await fetchAddresses()
    } catch (e) { addrError.value = e.response?.data?.message || 'Không thể đặt mặc định' }
}

async function deleteAddress(id) {
    if (!confirm('Bạn có chắc muốn xóa địa chỉ này?')) return
    try {
        await api.delete(`/users/me/addresses/${id}`)
        await fetchAddresses()
    } catch (e) { addrError.value = e.response?.data?.message || 'Xóa địa chỉ thất bại' }
}

async function fetchAddresses() {
    const res = await api.get('/users/me/addresses')
    addresses.value = res.data.data || []
}

// ==================== Change password ====================
const pwForm = reactive({ currentPassword: '', newPassword: '', confirmPassword: '' })
const pwErrors = reactive({ currentPassword: '', newPassword: '', confirmPassword: '' })
const pwSuccess = ref('')
const pwError = ref('')
const savingPw = ref(false)
const showPw = reactive({ current: false, new: false, confirm: false })

async function changePassword() {
    Object.keys(pwErrors).forEach(k => { pwErrors[k] = '' })
    pwSuccess.value = ''
    pwError.value = ''
    let ok = true
    if (!pwForm.currentPassword) { pwErrors.currentPassword = 'Nhập mật khẩu hiện tại'; ok = false }
    if (!pwForm.newPassword || pwForm.newPassword.length < 6) { pwErrors.newPassword = 'Mật khẩu mới ít nhất 6 ký tự'; ok = false }
    if (pwForm.newPassword !== pwForm.confirmPassword) { pwErrors.confirmPassword = 'Mật khẩu xác nhận không khớp'; ok = false }
    if (!ok) return
    savingPw.value = true
    try {
        await api.put('/users/me/password', { currentPassword: pwForm.currentPassword, newPassword: pwForm.newPassword })
        Object.assign(pwForm, { currentPassword: '', newPassword: '', confirmPassword: '' })
        pwSuccess.value = 'Đổi mật khẩu thành công!'
        setTimeout(() => { pwSuccess.value = '' }, 3000)
    } catch (e) {
        pwError.value = e.response?.data?.message || 'Đổi mật khẩu thất bại'
    } finally {
        savingPw.value = false
    }
}

// ==================== Init ====================
onMounted(async () => {
    try {
        const [meRes, addrRes] = await Promise.all([
            api.get('/users/me'),
            api.get('/users/me/addresses'),
            fetchProvinces(),
        ])
        profile.value = meRes.data.data
        addresses.value = addrRes.data.data || []
        populateInfoForm()
    } finally {
        loading.value = false
    }
})
</script>

<style scoped>
.avatar-wrap {
    position: relative;
    width: 88px;
    height: 88px;
    cursor: pointer;
}

.avatar-img {
    width: 88px;
    height: 88px;
    object-fit: cover;
    border-radius: 50%;
}

.avatar-initials {
    width: 88px;
    height: 88px;
    background: linear-gradient(135deg, #0d6efd, #6f42c1);
    color: white;
    font-size: 2rem;
    font-weight: 700;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
}

.avatar-overlay {
    position: absolute;
    inset: 0;
    border-radius: 50%;
    background: rgba(0, 0, 0, .45);
    color: white;
    font-size: 1.4rem;
    display: flex;
    align-items: center;
    justify-content: center;
    opacity: 0;
    transition: opacity .2s;
}

.avatar-wrap:hover .avatar-overlay { opacity: 1; }

.list-group-item.active {
    background-color: #0d6efd;
    border-color: #0d6efd;
    color: white;
}

.list-group-item:not(.active) { color: #212529; }
</style>
