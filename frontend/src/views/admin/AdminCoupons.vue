<!-- src/views/admin/AdminCoupons.vue -->
<template>
    <div>
        <!-- Toolbar -->
        <div class="card border-0 shadow-sm p-3 mb-3">
            <div class="d-flex gap-2 justify-content-between flex-wrap">
                <input v-model="keyword" class="form-control form-control-sm" style="width:250px"
                    placeholder="Tìm mã giảm giá..." @input="fetchCoupons">
                <button class="btn btn-primary btn-sm" @click="openForm()">+ Tạo mã mới</button>
            </div>
        </div>

        <!-- Table -->
        <div class="card border-0 shadow-sm">
            <div class="card-body p-0">
                <div v-if="loading" class="text-center py-4">
                    <div class="spinner-border text-primary"></div>
                </div>
                <div v-else class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>Mã</th>
                                <th>Mô tả</th>
                                <th>Loại</th>
                                <th>Giá trị</th>
                                <th>Điều kiện</th>
                                <th>Thời hạn</th>
                                <th>Đã dùng</th>
                                <th>Tình trạng</th>
                                <th>Trạng thái</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr v-for="c in coupons" :key="c.id">
                                <td>
                                    <span class="badge bg-dark fs-6 fw-bold font-monospace">
                                        {{ c.code }}
                                    </span>
                                </td>
                                <td class="small">{{ c.description }}</td>
                                <td>
                                    <div class="d-flex flex-column gap-1">
                                        <!-- <div>
                                            <span class="badge me-1" :class="couponTypeBadge(c.couponType)">{{
                                                couponTypeShort(c.couponType) }}</span>
                                            <span v-if="c.discountType === 'PERCENT'" class="badge bg-info">%</span>
                                            <span v-else class="badge bg-warning text-dark">₫</span>
                                        </div> -->
                                        <small v-if="c.couponType === 'BRAND' && c.brandId" class="text-muted">
                                            🏷 {{ getBrandName(c.brandId) }}
                                        </small>
                                        <small v-if="c.couponType === 'CATEGORY' && c.categoryId" class="text-muted">
                                            💻 {{ getCategoryName(c.categoryId) }}
                                        </small>
                                    </div>
                                </td>
                                <td class="fw-bold text-danger">
                                    <span v-if="c.discountType === 'PERCENT'">
                                        {{ c.discountValue }}%
                                        <span v-if="c.maxDiscount" class="text-muted fw-normal small">
                                            (tối đa {{ formatPrice(c.maxDiscount) }})
                                        </span>
                                    </span>
                                    <span v-else>{{ formatPrice(c.discountValue) }}</span>
                                </td>
                                <td class="small text-muted">
                                    <span v-if="c.minOrderAmount">
                                        Từ {{ formatPrice(c.minOrderAmount) }}
                                    </span>
                                    <span v-else>Không giới hạn</span>
                                </td>
                                <td class="small">
                                    <div v-if="c.startDate || c.endDate">
                                        <div v-if="c.startDate">Từ: {{ formatDate(c.startDate) }}</div>
                                        <div v-if="c.endDate" :class="isExpired(c.endDate) ? 'text-danger' : ''">
                                            Đến: {{ formatDate(c.endDate) }}
                                            <span v-if="isExpired(c.endDate)"> (Hết hạn)</span>
                                        </div>
                                    </div>
                                    <span v-else class="text-muted">Không giới hạn</span>
                                </td>
                                <td>
                                    <span :class="usageClass(c)">
                                        {{ c.usedCount }}{{ c.usageLimit ? '/' + c.usageLimit : '' }}
                                    </span>
                                </td>
                                <td>
                                    <span :class="statusBadgeClass(c)">{{ statusLabel(c) }}</span>
                                </td>
                                <td>
                                    <div class="form-check form-switch mb-0">
                                        <input class="form-check-input" type="checkbox" :checked="c.isActive"
                                            @change="toggleCoupon(c)">
                                    </div>
                                </td>
                                <td>
                                    <div class="d-flex gap-1">
                                        <button class="btn btn-sm btn-outline-primary" @click="openForm(c)">Sửa</button>
                                        <button class="btn btn-sm btn-outline-danger"
                                            @click="deleteCoupon(c)">Xóa</button>
                                    </div>
                                </td>
                            </tr>
                            <tr v-if="coupons.length === 0">
                                <td colspan="9" class="text-center text-muted py-4">Chưa có mã giảm giá</td>
                            </tr>
                        </tbody>
                    </table>
                </div>

                <!-- Phân trang -->
                <div class="p-3 border-top d-flex justify-content-between align-items-center" v-if="totalPages > 0">
                    <small class="text-muted">Tổng {{ totalElements }} mã</small>
                    <nav v-if="totalPages > 1">
                        <ul class="pagination pagination-sm mb-0">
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
        </div>

        <!-- Modal thêm/sửa -->
        <div v-if="showForm" class="modal d-block" style="background:rgba(0,0,0,0.5)">
            <div class="modal-dialog modal-lg modal-dialog-centered modal-dialog-scrollable">
                <div class="modal-content border-0">
                    <div class="modal-header">
                        <h5 class="modal-title fw-bold">
                            {{ editing ? 'Sửa mã giảm giá' : 'Tạo mã giảm giá mới' }}
                        </h5>
                        <button class="btn-close" @click="showForm = false"></button>
                    </div>
                    <div class="modal-body">
                        <div class="row g-3">
                            <!-- Mã -->
                            <div class="col-md-6">
                                <label class="form-label fw-bold">Mã giảm giá *</label>
                                <input v-model="form.code" class="form-control text-uppercase"
                                    placeholder="VD: SUMMER30" maxlength="50"
                                    @input="form.code = form.code.toUpperCase()">
                                <small class="text-muted">Chỉ dùng chữ hoa, số và dấu gạch dưới</small>
                            </div>

                            <!-- Mô tả -->
                            <div class="col-md-6">
                                <label class="form-label fw-bold">Mô tả *</label>
                                <input v-model="form.description" class="form-control"
                                    placeholder="Giảm 10% cho đơn hàng đầu tiên">
                            </div>

                            <!-- Loại mã -->
                            <div class="col-12">
                                <label class="form-label fw-bold">Loại mã giảm giá *</label>
                                <div class="d-flex flex-wrap gap-2">
                                    <label v-for="t in couponTypes" :key="t.value" class="coupon-type-label"
                                        :class="{ active: form.couponType === t.value }">
                                        <input type="radio" v-model="form.couponType" :value="t.value" class="d-none">
                                        <span class="coupon-type-icon">{{ t.icon }}</span>
                                        <span>{{ t.label }}</span>
                                    </label>
                                </div>
                                <small class="text-muted mt-1 d-block">{{ couponTypeDesc(form.couponType) }}</small>
                            </div>

                            <!-- Thương hiệu (BRAND) -->
                            <div v-if="form.couponType === 'BRAND'" class="col-md-6">
                                <label class="form-label fw-bold">Thương hiệu áp dụng *</label>
                                <select v-model="form.brandId" class="form-select">
                                    <option :value="null">-- Chọn thương hiệu --</option>
                                    <option v-for="b in brands" :key="b.id" :value="b.id">{{ b.name }}</option>
                                </select>
                            </div>

                            <!-- Danh mục (CATEGORY) -->
                            <div v-if="form.couponType === 'CATEGORY'" class="col-md-6">
                                <label class="form-label fw-bold">Danh mục áp dụng *</label>
                                <select v-model="form.categoryId" class="form-select">
                                    <option :value="null">-- Chọn danh mục --</option>
                                    <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
                                </select>
                            </div>

                            <!-- Tự động phát (WELCOME, BIRTHDAY) -->
                            <div v-if="form.couponType === 'WELCOME' || form.couponType === 'BIRTHDAY'"
                                class="col-md-6">
                                <label class="form-label fw-bold">Tự động phát mã</label>
                                <div class="form-check form-switch mt-2">
                                    <input class="form-check-input" type="checkbox" v-model="form.autoIssue"
                                        id="autoIssue">
                                    <label class="form-check-label" for="autoIssue">
                                        {{ form.couponType === 'WELCOME'
                                            ? 'Tự phát khi đăng ký tài khoản'
                                            : 'Tự phát vào tháng sinh nhật' }}
                                    </label>
                                </div>
                            </div>

                            <!-- Loại giảm -->
                            <div class="col-md-4">
                                <label class="form-label fw-bold">Loại giảm *</label>
                                <select v-model="form.discountType" class="form-select">
                                    <option value="PERCENT">Theo % (phần trăm)</option>
                                    <option value="FIXED">Số tiền cố định</option>
                                </select>
                            </div>

                            <!-- Giá trị giảm -->
                            <div class="col-md-4">
                                <label class="form-label fw-bold">
                                    Giá trị giảm *
                                    <span class="text-muted fw-normal">
                                        ({{ form.discountType === 'PERCENT' ? '%' : 'đồng' }})
                                    </span>
                                </label>
                                <input v-model.number="form.discountValue" type="number" class="form-control"
                                    placeholder="10" :max="form.discountType === 'PERCENT' ? 100 : null">
                            </div>

                            <!-- Giảm tối đa (chỉ hiện khi PERCENT) -->
                            <div class="col-md-4">
                                <label class="form-label fw-bold">
                                    Giảm tối đa
                                    <span class="text-muted fw-normal small">(chỉ dùng với %)</span>
                                </label>
                                <input v-model.number="form.maxDiscount" type="number" class="form-control"
                                    :disabled="form.discountType === 'FIXED'" placeholder="VD: 500000">
                            </div>

                            <!-- Đơn tối thiểu -->
                            <div class="col-md-4">
                                <label class="form-label fw-bold">Đơn hàng tối thiểu</label>
                                <input v-model.number="form.minOrderAmount" type="number" class="form-control"
                                    placeholder="Để trống = không giới hạn">
                            </div>

                            <!-- Giới hạn lượt dùng -->
                            <div class="col-md-4">
                                <label class="form-label fw-bold">Giới hạn lượt dùng</label>
                                <input v-model.number="form.usageLimit" type="number" class="form-control"
                                    placeholder="Để trống = không giới hạn">
                            </div>

                            <!-- Trạng thái -->
                            <div class="col-md-4">
                                <label class="form-label fw-bold">Trạng thái</label>
                                <select v-model="form.isActive" class="form-select">
                                    <option :value="true">Đang hoạt động</option>
                                    <option :value="false">Tạm tắt</option>
                                </select>
                            </div>

                            <!-- Ngày bắt đầu -->
                            <div class="col-md-6">
                                <label class="form-label fw-bold">Ngày bắt đầu</label>
                                <input v-model="form.startDate" type="datetime-local" class="form-control">
                                <small v-if="form.startDate" class="text-muted">
                                    {{ formatDateInput(form.startDate) }}
                                </small>
                            </div>

                            <!-- Ngày kết thúc -->
                            <div class="col-md-6">
                                <label class="form-label fw-bold">Ngày kết thúc</label>
                                <input v-model="form.endDate" type="datetime-local" class="form-control"
                                    :class="endDateError ? 'is-invalid' : ''" @input="validateEndDate">
                                <div v-if="endDateError" class="invalid-feedback">{{ endDateError }}</div>
                                <small v-else-if="form.endDate" class="text-muted">
                                    {{ formatDateInput(form.endDate) }}
                                </small>
                            </div>

                            <!-- Preview -->
                            <div class="col-12" v-if="form.discountValue">
                                <div class="alert alert-info py-2 mb-0 small">
                                    <strong>Preview:</strong>
                                    Mã <code>{{ form.code || '???' }}</code>
                                    giảm
                                    <strong>
                                        {{ form.discountType === 'PERCENT'
                                            ? form.discountValue + '%'
                                            : formatPrice(form.discountValue) }}
                                    </strong>
                                    <span v-if="form.discountType === 'PERCENT' && form.maxDiscount">
                                        (tối đa {{ formatPrice(form.maxDiscount) }})
                                    </span>
                                    <span v-if="form.minOrderAmount">
                                        cho đơn từ {{ formatPrice(form.minOrderAmount) }}
                                    </span>
                                    <span v-if="form.usageLimit">
                                        — giới hạn {{ form.usageLimit }} lượt
                                    </span>
                                </div>
                            </div>
                        </div>

                        <div v-if="formError" class="alert alert-danger mt-3 py-2 small">
                            {{ formError }}
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button class="btn btn-secondary" @click="showForm = false">Hủy</button>
                        <button class="btn btn-primary" @click="save" :disabled="saving">
                            <span v-if="saving" class="spinner-border spinner-border-sm me-1"></span>
                            {{ saving ? 'Đang lưu...' : 'Lưu' }}
                        </button>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../../api/axios'

const coupons = ref([])
const loading = ref(false)
const saving = ref(false)
const showForm = ref(false)
const editing = ref(null)
const keyword = ref('')
const currentPage = ref(0)
const totalPages = ref(0)
const totalElements = ref(0)
const formError = ref('')
const brands = ref([])
const categories = ref([])
const endDateError = ref('')

const defaultForm = () => ({
    code: '', description: '', discountType: 'PERCENT',
    discountValue: null, maxDiscount: null, minOrderAmount: null,
    usageLimit: null, startDate: '', endDate: '', isActive: true,
    couponType: 'GENERAL', brandId: null, categoryId: null, autoIssue: false
})

const form = ref(defaultForm())

onMounted(() => { fetchCoupons(); fetchBrandsCategories() })

const couponTypes = [
    { value: 'GENERAL', label: 'Thông thường', icon: '🎟' },
    { value: 'WELCOME', label: 'Chào mừng', icon: '👋' },
    { value: 'BIRTHDAY', label: 'Sinh nhật', icon: '🎂' },
    { value: 'BRAND', label: 'Thương hiệu', icon: '🏷' },
    { value: 'CATEGORY', label: 'Dòng máy', icon: '💻' },
]

function couponTypeDesc(type) {
    const map = {
        GENERAL: 'Áp dụng cho tất cả đơn hàng, khách nhập mã khi checkout',
        WELCOME: 'Tự động phát khi khách đăng ký tài khoản mới',
        BIRTHDAY: 'Tự động phát vào tháng sinh nhật của khách hàng',
        BRAND: 'Chỉ áp dụng cho laptop của một thương hiệu cụ thể',
        CATEGORY: 'Chỉ áp dụng cho laptop thuộc một danh mục cụ thể',
    }
    return map[type] || ''
}

function couponTypeBadge(type) {
    const map = {
        GENERAL: 'bg-secondary',
        WELCOME: 'bg-success',
        BIRTHDAY: 'bg-pink text-white',
        BRAND: 'bg-primary',
        CATEGORY: 'bg-warning text-dark',
    }
    return map[type] || 'bg-secondary'
}

function getBrandName(id) {
    return brands.value.find(b => b.id === id)?.name || id
}

function getCategoryName(id) {
    return categories.value.find(c => c.id === id)?.name || id
}

function couponTypeShort(type) {
    const map = { GENERAL: 'Thường', WELCOME: 'Chào mừng', BIRTHDAY: 'Sinh nhật', BRAND: 'Thương hiệu', CATEGORY: 'Dòng máy' }
    return map[type] || type
}

async function fetchBrandsCategories() {
    try {
        const [bRes, cRes] = await Promise.all([
            api.get('/laptops/brands'),
            api.get('/laptops/categories')
        ])
        brands.value = bRes.data.data || []
        categories.value = cRes.data.data || []
    } catch (e) { console.error(e) }
}

async function fetchCoupons() {
    loading.value = true
    try {
        const res = await api.get('/coupons', {
            params: { keyword: keyword.value || null, page: currentPage.value, size: 10 }
        })
        const data = res.data.data
        coupons.value = data.content || []
        totalPages.value = data.totalPages || 0
        totalElements.value = data.totalElements || 0
    } catch (e) { console.error(e) }
    finally { loading.value = false }
}

function openForm(coupon = null) {
    editing.value = coupon
    formError.value = ''
    endDateError.value = ''
    if (coupon) {
        form.value = {
            code: coupon.code,
            description: coupon.description,
            discountType: coupon.discountType,
            discountValue: coupon.discountValue,
            maxDiscount: coupon.maxDiscount || null,
            minOrderAmount: coupon.minOrderAmount || null,
            usageLimit: coupon.usageLimit || null,
            startDate: coupon.startDate ? coupon.startDate.slice(0, 16) : '',
            endDate: coupon.endDate ? coupon.endDate.slice(0, 16) : '',
            isActive: coupon.isActive,
            couponType: coupon.couponType || 'GENERAL',
            brandId: coupon.brandId || null,
            categoryId: coupon.categoryId || null,
            autoIssue: coupon.autoIssue || false,
        }
    } else {
        form.value = defaultForm()
    }
    showForm.value = true
}

async function save() {
    if (!form.value.code || !form.value.description || !form.value.discountValue) {
        formError.value = 'Vui lòng nhập đầy đủ mã, mô tả và giá trị giảm'
        return
    }
    if (form.value.discountType === 'PERCENT' &&
        (form.value.discountValue <= 0 || form.value.discountValue > 100)) {
        formError.value = 'Phần trăm giảm phải từ 1 đến 100'
        return
    }
    if (form.value.maxDiscount !== null && form.value.maxDiscount !== '' &&
        (!Number.isInteger(form.value.maxDiscount) || form.value.maxDiscount <= 0)) {
        formError.value = 'Giảm tối đa phải là số nguyên dương'
        return
    }
    if (form.value.minOrderAmount !== null && form.value.minOrderAmount !== '' &&
        (!Number.isInteger(form.value.minOrderAmount) || form.value.minOrderAmount <= 0)) {
        formError.value = 'Đơn hàng tối thiểu phải là số nguyên dương'
        return
    }
    if (form.value.usageLimit !== null && form.value.usageLimit !== '' &&
        (!Number.isInteger(form.value.usageLimit) || form.value.usageLimit <= 0)) {
        formError.value = 'Giới hạn lượt dùng phải là số nguyên dương'
        return
    }
    if (endDateError.value) return

    saving.value = true
    formError.value = ''
    try {
        const payload = {
            ...form.value,
            startDate: form.value.startDate || null,
            endDate: form.value.endDate || null,
        }
        if (editing.value) {
            await api.put('/coupons/' + editing.value.id, payload)
        } else {
            await api.post('/coupons', payload)
        }
        showForm.value = false
        await fetchCoupons()
    } catch (e) {
        formError.value = e.response?.data?.message || 'Có lỗi xảy ra'
    } finally { saving.value = false }
}

async function toggleCoupon(coupon) {
    try {
        await api.patch('/coupons/' + coupon.id + '/toggle')
        coupon.isActive = !coupon.isActive
    } catch (e) { alert('Lỗi cập nhật trạng thái') }
}

async function deleteCoupon(coupon) {
    if (!confirm('Xóa mã ' + coupon.code + '?')) return
    try {
        await api.delete('/coupons/' + coupon.id)
        await fetchCoupons()
    } catch (e) { alert('Lỗi xóa mã') }
}

function validateEndDate() {
    endDateError.value = ''
    if (form.value.startDate && form.value.endDate &&
        form.value.endDate <= form.value.startDate) {
        endDateError.value = 'Ngày kết thúc phải sau ngày bắt đầu'
    }
}

function goToPage(page) {
    if (page < 0 || page >= totalPages.value) return
    currentPage.value = page
    fetchCoupons()
}

function statusLabel(c) {
    if (!c.isActive) return 'Đã tắt'
    if (c.usageLimit && c.usedCount >= c.usageLimit) return 'Hết lượt'
    if (c.endDate && new Date(c.endDate) < new Date()) return 'Hết hạn'
    if (c.startDate && new Date(c.startDate) > new Date()) return 'Chưa mở'
    return 'Còn hiệu lực'
}

function statusBadgeClass(c) {
    const label = statusLabel(c)
    if (label === 'Còn hiệu lực') return 'badge bg-success'
    if (label === 'Chưa mở') return 'badge bg-info'
    return 'badge bg-secondary'
}

function formatDateInput(dateStr) {
    if (!dateStr) return ''
    const dt = new Date(dateStr)
    return dt.toLocaleDateString('vi-VN', {
        day: '2-digit', month: '2-digit', year: 'numeric',
        hour: '2-digit', minute: '2-digit'
    })
}

function formatPrice(p) {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p)
}

function formatDate(d) {
    return new Date(d).toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit' })
}

function isExpired(endDate) {
    return new Date(endDate) < new Date()
}

function usageClass(c) {
    if (!c.usageLimit) return 'text-muted'
    const ratio = c.usedCount / c.usageLimit
    if (ratio >= 1) return 'badge bg-danger'
    if (ratio >= 0.8) return 'badge bg-warning text-dark'
    return 'badge bg-success'
}
</script>