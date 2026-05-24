<!-- src/views/admin/AdminProductDetail.vue -->
<template>
    <div v-if="laptop">
        <!-- Header -->
        <div class="d-flex align-items-center gap-3 mb-3">
            <button class="btn btn-sm btn-outline-secondary" @click="$router.back()">← Quay lại</button>
            <div class="d-flex align-items-center gap-2">
                <img :src="laptop.thumbnail || 'https://placehold.co/40x30'"
                    style="width:40px;height:30px;object-fit:contain" class="rounded border">
                <div>
                    <h5 class="mb-0 fw-bold">{{ laptop.name }}</h5>
                    <small class="text-muted">{{ laptop.brandName }} · {{ laptop.categoryName }}</small>
                </div>
            </div>
            <span class="badge bg-danger ms-auto fs-6">{{ formatPrice(laptop.basePrice) }}</span>
        </div>

        <!-- Tabs -->
        <ul class="nav nav-tabs mb-3">
            <li class="nav-item">
                <button class="nav-link" :class="{ active: tab === 'info' }" @click="tab = 'info'">
                    📋 Thông tin
                </button>
            </li>
            <li class="nav-item">
                <button class="nav-link" :class="{ active: tab === 'variants' }" @click="tab = 'variants'">
                    ⚙️ Biến thể
                    <span class="badge bg-secondary ms-1">{{ variants.length }}</span>
                </button>
            </li>
            <li class="nav-item">
                <button class="nav-link" :class="{ active: tab === 'serials' }" @click="tab = 'serials'; loadSerialTab()">
                    🔖 Serial / Kho
                    <span class="badge ms-1" :class="totalStock > 0 ? 'bg-success' : 'bg-secondary'">
                        {{ totalStock }}
                    </span>
                </button>
            </li>
        </ul>

        <!-- ===== TAB THÔNG TIN ===== -->
        <div v-if="tab === 'info'" class="card border-0 shadow-sm">
            <div class="card-body">
                <div class="row g-3">
                    <div class="col-md-8">
                        <label class="form-label fw-bold">Tên laptop *</label>
                        <input v-model="form.name" class="form-control" @input="autoSlug">
                    </div>
                    <div class="col-md-4">
                        <label class="form-label fw-bold">Slug (tự động)</label>
                        <input v-model="form.slug" class="form-control bg-light" readonly>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label fw-bold">Thương hiệu *</label>
                        <select v-model="form.brandId" class="form-select">
                            <option :value="null">-- Chọn --</option>
                            <option v-for="b in brands" :key="b.id" :value="b.id">{{ b.name }}</option>
                        </select>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label fw-bold">Danh mục *</label>
                        <select v-model="form.categoryId" class="form-select">
                            <option :value="null">-- Chọn --</option>
                            <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
                        </select>
                    </div>
                    <div class="col-12">
                        <label class="form-label fw-bold">Mô tả</label>
                        <textarea v-model="form.description" class="form-control" rows="4"></textarea>
                    </div>
                    <div class="col-12">
                        <label class="form-label fw-bold">Ảnh đại diện</label>
                        <div class="d-flex gap-3 align-items-start">
                            <div class="flex-grow-1">
                                <div class="mb-2">
                                    <label class="form-label small text-muted mb-1">Tải từ máy tính</label>
                                    <input type="file" accept="image/*" class="form-control form-control-sm"
                                        @change="onFileChange">
                                    <small v-if="thumbnailFile" class="text-success">✓ {{ thumbnailFile.name }}</small>
                                </div>
                                <div>
                                    <label class="form-label small text-muted mb-1">Hoặc dán URL</label>
                                    <input v-model="urlInput" class="form-control form-control-sm"
                                        placeholder="https://..." @input="onUrlInput">
                                </div>
                            </div>
                            <div v-if="thumbnailPreview" class="flex-shrink-0">
                                <img :src="thumbnailPreview" style="height:100px;width:140px;object-fit:contain"
                                    class="border rounded p-1">
                            </div>
                        </div>
                    </div>
                </div>
                <div v-if="infoError" class="alert alert-danger mt-3 py-2 small">{{ infoError }}</div>
                <div class="mt-3">
                    <button class="btn btn-primary" @click="saveInfo" :disabled="savingInfo">
                        <span v-if="savingInfo" class="spinner-border spinner-border-sm me-1"></span>
                        {{ savingInfo ? 'Đang lưu...' : '💾 Lưu thông tin' }}
                    </button>
                </div>
            </div>
        </div>

        <!-- ===== TAB BIẾN THỂ ===== -->
        <div v-if="tab === 'variants'">
            <!-- Bảng variants -->
            <div class="card border-0 shadow-sm mb-3">
                <div class="card-body p-0">
                    <div v-if="loadingVariants" class="text-center py-4">
                        <div class="spinner-border text-primary"></div>
                    </div>
                    <table v-else class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>SKU</th>
                                <th>Cấu hình</th>
                                <th>Giá gốc</th>
                                <th>Giá KM</th>
                                <th>Tồn kho</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr v-for="v in variants" :key="v.id"
                                :class="editingVariant?.id === v.id ? 'table-primary' : ''">
                                <td class="font-monospace small">{{ v.sku }}</td>
                                <td class="small">{{ v.variantInfo }}</td>
                                <td class="small">{{ formatPrice(v.price) }}</td>
                                <td>
                                    <span v-if="v.salePrice" class="text-danger small fw-bold">
                                        {{ formatPrice(v.salePrice) }}
                                    </span>
                                    <span v-else class="text-muted">—</span>
                                </td>
                                <td>
                                    <div class="d-flex align-items-center gap-1">
                                        <span class="badge" :class="v.stock > 0 ? 'bg-success' : 'bg-danger'">
                                            {{ v.stock }}
                                        </span>
                                        <button class="btn btn-outline-secondary btn-sm p-0 px-1" title="Xem serials"
                                            style="font-size:0.7rem" @click="goToSerialTab(v.id)">
                                            🔖
                                        </button>
                                    </div>
                                </td>
                                <td>
                                    <div class="d-flex gap-1">
                                        <button class="btn btn-sm btn-outline-primary"
                                            @click="openVariantForm(v)">Sửa</button>
                                        <button class="btn btn-sm btn-outline-danger"
                                            @click="deleteVariant(v)">Xóa</button>
                                    </div>
                                </td>
                            </tr>
                            <tr v-if="variants.length === 0">
                                <td colspan="6" class="text-center text-muted py-4">Chưa có biến thể nào</td>
                            </tr>
                        </tbody>
                    </table>
                </div>
            </div>

            <!-- Form thêm/sửa variant -->
            <div class="card shadow-sm" :class="editingVariant ? 'border-primary' : 'border-0'">
                <div class="card-header bg-white fw-bold border-0 pt-3">
                    {{ editingVariant ? '✏️ Sửa biến thể: ' + editingVariant.sku : '➕ Thêm biến thể mới' }}
                </div>
                <div class="card-body pt-2">
                    <div class="row g-3">
                        <div class="col-md-4">
                            <label class="form-label fw-bold small">SKU (tự động)</label>
                            <input v-model="variantForm.sku" class="form-control form-control-sm bg-light" readonly>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label fw-bold small">Giá gốc *</label>
                            <div class="input-group input-group-sm">
                                <input v-model.number="variantForm.price" type="number" class="form-control"
                                    placeholder="35000000" @input="onPriceInput">
                                <span class="input-group-text">₫</span>
                            </div>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label fw-bold small">Giá khuyến mãi</label>
                            <div class="input-group input-group-sm mb-1">
                                <input v-model.number="variantForm.salePrice" type="number" class="form-control"
                                    :class="salePriceError ? 'is-invalid' : ''" placeholder="Giá KM..."
                                    @input="onSalePriceInput">
                                <span class="input-group-text">₫</span>
                            </div>
                            <div class="input-group input-group-sm">
                                <input v-model.number="discountPercent" type="number" min="1" max="99"
                                    class="form-control" placeholder="Hoặc % giảm" @input="applyDiscount">
                                <span class="input-group-text">%</span>
                            </div>
                            <div v-if="salePriceError" class="text-danger small mt-1">{{ salePriceError }}</div>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label fw-bold small">Tồn kho</label>
                            <input :value="variantForm.stock" type="number"
                                class="form-control form-control-sm bg-light" readonly>
                            <small class="text-muted">Tự động tính từ serial</small>
                        </div>
                        <div class="col-12">
                            <label class="form-label fw-bold small">Cấu hình</label>
                            <div class="row g-2">
                                <div v-for="ot in optionTypes" :key="ot.id" class="col-md-4 col-lg-3">
                                    <label class="form-label small text-muted mb-1">{{ ot.displayName }}</label>
                                    <select v-model="variantForm.selectedOptions[ot.id]"
                                        class="form-select form-select-sm">
                                        <option :value="null">-- Chọn --</option>
                                        <option v-for="ov in ot.values" :key="ov.id" :value="ov.id">
                                            {{ ov.value }}
                                        </option>
                                    </select>
                                </div>
                            </div>
                        </div>
                    </div>
                    <div v-if="variantError" class="alert alert-danger mt-3 py-2 small">{{ variantError }}</div>
                    <div class="mt-3 d-flex gap-2">
                        <button class="btn btn-primary btn-sm" @click="saveVariant" :disabled="savingVariant">
                            <span v-if="savingVariant" class="spinner-border spinner-border-sm me-1"></span>
                            {{ savingVariant ? 'Đang lưu...' : (editingVariant ? 'Cập nhật' : 'Thêm biến thể') }}
                        </button>
                        <button v-if="editingVariant" class="btn btn-secondary btn-sm"
                            @click="cancelVariantEdit">Hủy</button>
                    </div>
                </div>
            </div>
        </div>

        <!-- ===== TAB SERIAL / KHO ===== -->
        <div v-if="tab === 'serials'">
            <!-- Filter + nút nhập -->
            <div class="card border-0 shadow-sm p-3 mb-3">
                <div class="d-flex gap-2 flex-wrap justify-content-between align-items-center">
                    <div class="d-flex gap-2 flex-wrap">
                        <select v-model="serialFilterVariant" class="form-select form-select-sm" style="width:220px"
                            @change="fetchSerials">
                            <option value="">Tất cả cấu hình</option>
                            <option v-for="v in variants" :key="v.id" :value="v.id">
                                {{ v.variantInfo }} ({{ v.sku }})
                            </option>
                        </select>
                        <select v-model="serialFilterStatus" class="form-select form-select-sm" style="width:150px"
                            @change="fetchSerials">
                            <option value="">Tất cả trạng thái</option>
                            <option v-for="s in serialStatuses" :key="s.value" :value="s.value">
                                {{ s.icon }} {{ s.label }}
                            </option>
                        </select>
                        <input v-model="serialKeyword" class="form-control form-control-sm" style="width:180px"
                            placeholder="Tìm serial..." @input="onSerialSearch">
                    </div>
                    <button class="btn btn-primary btn-sm" @click="openImportModal">
                        + Nhập serial
                    </button>
                </div>
            </div>

            <!-- Stat cards -->
            <div class="row g-2 mb-3">
                <div v-for="s in serialStatuses" :key="s.value" class="col">
                    <div class="card border-0 shadow-sm p-2 text-center" style="cursor:pointer"
                        :class="serialFilterStatus === s.value ? 'border border-primary' : ''"
                        @click="serialFilterStatus = serialFilterStatus === s.value ? '' : s.value; fetchSerials()">
                        <div>{{ s.icon }}</div>
                        <div class="fw-bold">{{ serialStatCount[s.value] || 0 }}</div>
                        <div class="small text-muted" style="font-size:0.7rem">{{ s.label }}</div>
                    </div>
                </div>
            </div>

            <!-- Bảng serial -->
            <div class="card border-0 shadow-sm">
                <div class="card-body p-0">
                    <div v-if="loadingSerials" class="text-center py-4">
                        <div class="spinner-border text-primary"></div>
                    </div>
                    <div v-else class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="table-light">
                                <tr>
                                    <th>Serial Number</th>
                                    <th>Cấu hình</th>
                                    <th>Giá nhập</th>
                                    <th>Trạng thái</th>
                                    <th>Ngày nhập</th>
                                    <th>Ngày bán</th>
                                    <th>Ghi chú</th>
                                    <th></th>
                                </tr>
                            </thead>
                            <tbody>
                                <tr v-for="s in serials" :key="s.id">
                                    <td class="font-monospace fw-bold small">{{ s.serialNumber }}</td>
                                    <td class="small text-muted">{{ s.variantSku }}</td>
                                    <td class="small">{{ formatPrice(s.importPrice) }}</td>
                                    <td>
                                        <span class="badge" :class="serialStatusBadge(s.status)">
                                            {{ serialStatusLabel(s.status) }}
                                        </span>
                                    </td>
                                    <td class="small text-muted">{{ formatDate(s.importedAt) }}</td>
                                    <td class="small text-muted">{{ s.soldAt ? formatDate(s.soldAt) : '—' }}</td>
                                    <td class="small text-muted">{{ s.note || '—' }}</td>
                                    <td>
                                        <div class="d-flex gap-1">
                                            <button v-if="s.status !== 'SOLD'"
                                                class="btn btn-sm btn-outline-warning py-0 px-1"
                                                style="font-size:0.75rem" @click="openStatusModal(s)">Đổi</button>
                                            <button v-if="s.status !== 'SOLD'"
                                                class="btn btn-sm btn-outline-danger py-0 px-1"
                                                style="font-size:0.75rem" @click="deleteSerial(s)">Xóa</button>
                                        </div>
                                    </td>
                                </tr>
                                <tr v-if="serials.length === 0">
                                    <td colspan="8" class="text-center text-muted py-4">
                                        Chưa có serial nào
                                    </td>
                                </tr>
                            </tbody>
                        </table>
                    </div>
                    <div class="p-3 border-top d-flex justify-content-between align-items-center">
                        <small class="text-muted">Tổng {{ serialTotal }} serial</small>
                        <nav v-if="serialTotalPages > 1">
                            <ul class="pagination pagination-sm mb-0">
                                <li class="page-item" :class="{ disabled: serialPage === 0 }">
                                    <button class="page-link" @click="goSerialPage(serialPage - 1)">«</button>
                                </li>
                                <li v-for="p in serialTotalPages" :key="p" class="page-item"
                                    :class="{ active: serialPage === p - 1 }">
                                    <button class="page-link" @click="goSerialPage(p - 1)">{{ p }}</button>
                                </li>
                                <li class="page-item" :class="{ disabled: serialPage === serialTotalPages - 1 }">
                                    <button class="page-link" @click="goSerialPage(serialPage + 1)">»</button>
                                </li>
                            </ul>
                        </nav>
                    </div>
                </div>
            </div>
        </div>

        <!-- ===== MODAL NHẬP SERIAL ===== -->
        <div v-if="showImport" class="modal d-block" style="background:rgba(0,0,0,0.5)">
            <div class="modal-dialog modal-lg modal-dialog-centered">
                <div class="modal-content border-0">
                    <div class="modal-header">
                        <h5 class="modal-title fw-bold">Nhập serial — {{ laptop.name }}</h5>
                        <button class="btn-close" @click="showImport = false"></button>
                    </div>
                    <div class="modal-body">
                        <div class="row g-3">
                            <div class="col-md-6">
                                <label class="form-label fw-bold">Cấu hình *</label>
                                <select v-model="importForm.variantId" class="form-select"
                                    @change="loadImportVariantStock">
                                    <option value="">-- Chọn cấu hình --</option>
                                    <option v-for="v in variants" :key="v.id" :value="v.id">
                                        {{ v.variantInfo }} ({{ v.sku }})
                                    </option>
                                </select>
                                <div v-if="importVariantStock" class="d-flex gap-2 mt-1">
                                    <span class="badge bg-success small">🟢 {{ importVariantStock.available }}</span>
                                    <span class="badge bg-primary small">🔵 {{ importVariantStock.sold }}</span>
                                    <span v-if="importVariantStock.defective > 0" class="badge bg-danger small">🔴 {{
                                        importVariantStock.defective }}</span>
                                </div>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label fw-bold">Giá nhập *</label>
                                <div class="input-group">
                                    <input v-model.number="importForm.importPrice" type="number" class="form-control"
                                        placeholder="25000000">
                                    <span class="input-group-text">₫</span>
                                </div>
                                <small v-if="importForm.importPrice" class="text-muted">
                                    = {{ formatPrice(importForm.importPrice) }}
                                </small>
                            </div>
                            <div class="col-12">
                                <label class="form-label fw-bold">
                                    Danh sách serial
                                    <span class="text-muted fw-normal small">(mỗi dòng 1 serial)</span>
                                </label>
                                <div class="d-flex gap-2 mb-2 align-items-center">
                                    <input v-model.number="generateCount" type="number" min="1" max="100"
                                        class="form-control form-control-sm" style="width:80px">
                                    <button class="btn btn-sm btn-outline-success" @click="generateSerials"
                                        :disabled="!generateCount || generateCount < 1">
                                        ⚡ Generate
                                    </button>
                                    <small class="text-muted">Format Dell: <code>XXXXXXX</code></small>
                                </div>
                                <textarea v-model="importForm.serialsText" class="form-control font-monospace" rows="7"
                                    placeholder="ABC1234&#10;XYZ5678&#10;..." @input="updateImportCount"></textarea>
                                <div class="d-flex justify-content-between mt-1">
                                    <small class="text-muted">{{ importCount }} serial sẽ nhập</small>
                                    <small v-if="importDupeCount > 0" class="text-warning">
                                        ⚠️ {{ importDupeCount }} trùng trong danh sách
                                    </small>
                                </div>
                            </div>
                            <div class="col-12">
                                <label class="form-label">Ghi chú</label>
                                <input v-model="importForm.note" class="form-control form-control-sm"
                                    placeholder="Lô nhập tháng 3/2026...">
                            </div>
                        </div>
                        <div v-if="importResult > 0" class="alert alert-success mt-3 py-2 small">
                            ✓ Đã nhập thành công {{ importResult }} serial
                        </div>
                        <div v-if="importError" class="alert alert-warning mt-3 py-2 small">{{ importError }}</div>
                    </div>
                    <div class="modal-footer">
                        <button class="btn btn-secondary" @click="showImport = false">Đóng</button>
                        <button class="btn btn-primary" @click="saveImport" :disabled="savingImport">
                            <span v-if="savingImport" class="spinner-border spinner-border-sm me-1"></span>
                            Nhập hàng
                        </button>
                    </div>
                </div>
            </div>
        </div>

        <!-- ===== MODAL ĐỔI TRẠNG THÁI SERIAL ===== -->
        <div v-if="showStatusModal && selectedSerial" class="modal d-block" style="background:rgba(0,0,0,0.5)">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content border-0">
                    <div class="modal-header">
                        <h5 class="modal-title fw-bold">Đổi trạng thái serial</h5>
                        <button class="btn-close" @click="showStatusModal = false"></button>
                    </div>
                    <div class="modal-body">
                        <p class="small text-muted mb-3">
                            Serial: <strong class="font-monospace">{{ selectedSerial.serialNumber }}</strong>
                        </p>
                        <div class="mb-3">
                            <label class="form-label fw-bold">Trạng thái mới</label>
                            <select v-model="statusForm.status" class="form-select">
                                <option v-for="s in serialStatuses.filter(x => x.value !== 'SOLD')" :key="s.value"
                                    :value="s.value">
                                    {{ s.icon }} {{ s.label }}
                                </option>
                            </select>
                        </div>
                        <div>
                            <label class="form-label">Ghi chú</label>
                            <input v-model="statusForm.note" class="form-control" placeholder="Lý do đổi trạng thái...">
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button class="btn btn-secondary" @click="showStatusModal = false">Hủy</button>
                        <button class="btn btn-warning" @click="saveStatus" :disabled="savingStatus">Cập nhật</button>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <div v-else class="text-center py-5">
        <div class="spinner-border text-primary"></div>
    </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '../../api/axios'

const route = useRoute()
const router = useRouter()

const tab = ref('info')
const laptop = ref(null)
const brands = ref([])
const categories = ref([])
const variants = ref([])
const optionTypes = ref([])

// ===== INFO =====
const form = ref({})
const infoError = ref('')
const savingInfo = ref(false)
const thumbnailFile = ref(null)
const thumbnailPreview = ref('')
const urlInput = ref('')

// ===== VARIANTS =====
const loadingVariants = ref(false)
const savingVariant = ref(false)
const editingVariant = ref(null)
const variantError = ref('')
const salePriceError = ref('')
const discountPercent = ref('')
const defaultVariantForm = () => ({ sku: '', price: null, salePrice: null, stock: 0, selectedOptions: {} })
const variantForm = ref(defaultVariantForm())

// ===== SERIALS =====
const serials = ref([])
const loadingSerials = ref(false)
const serialFilterVariant = ref('')
const serialFilterStatus = ref('')
const serialKeyword = ref('')
const serialPage = ref(0)
const serialTotalPages = ref(0)
const serialTotal = ref(0)
const serialStatCount = ref({})

const showImport = ref(false)
const savingImport = ref(false)
const importError = ref('')
const importResult = ref(0)
const importCount = ref(0)
const importDupeCount = ref(0)
const generateCount = ref(10)
const importVariantStock = ref(null)
const importForm = ref({ variantId: '', importPrice: null, serialsText: '', note: '' })

const showStatusModal = ref(false)
const selectedSerial = ref(null)
const savingStatus = ref(false)
const statusForm = ref({ status: 'AVAILABLE', note: '' })

const serialStatuses = [
    { value: 'AVAILABLE', label: 'Còn hàng', icon: '🟢' },
    { value: 'SOLD', label: 'Đã bán', icon: '🔵' },
    { value: 'DEFECTIVE', label: 'Lỗi/Hỏng', icon: '🔴' },
    { value: 'RETURNED', label: 'Trả hàng', icon: '🟡' },
]

const totalStock = computed(() =>
    variants.value.reduce((sum, v) => sum + (v.stock || 0), 0)
)

let serialSearchTimer = null

onMounted(async () => {
    const id = route.params.id
    await Promise.all([fetchLaptop(id), fetchBrands(), fetchCategories(), fetchOptionTypes()])
    await fetchVariants()
})

// Tự gen SKU khi chọn option
watch(() => ({ ...variantForm.value.selectedOptions }), autoGenSku, { deep: true })

async function fetchLaptop(id) {
    try {
        const res = await api.get('/laptops/id/' + id)
        laptop.value = res.data.data
        fillForm(laptop.value)
    } catch (e) {
        // fallback: lấy từ list
        const res = await api.get('/laptops', { params: { page: 0, size: 100 } })
        laptop.value = (res.data.data?.content || []).find(l => l.id == id)
        if (laptop.value) fillForm(laptop.value)
    }
}

function fillForm(l) {
    form.value = {
        name: l.name,
        slug: l.slug,
        brandId: brands.value.find(b => b.name === l.brandName)?.id || null,
        categoryId: categories.value.find(c => c.name === l.categoryName)?.id || null,
        description: l.description || '',
        thumbnail: l.thumbnail || '',
    }
    thumbnailPreview.value = l.thumbnail || ''
    urlInput.value = l.thumbnail?.startsWith('http') ? l.thumbnail : ''
}

async function fetchBrands() {
    const res = await api.get('/laptops/brands')
    brands.value = res.data.data || []
}

async function fetchCategories() {
    const res = await api.get('/laptops/categories')
    categories.value = res.data.data || []
}

async function fetchOptionTypes() {
    const res = await api.get('/laptops/option-types')
    optionTypes.value = res.data.data || []
}

async function fetchVariants() {
    if (!laptop.value) return
    loadingVariants.value = true
    try {
        const res = await api.get('/laptops/' + laptop.value.id + '/variants')
        variants.value = res.data.data || []
    } catch (e) { console.error(e) }
    finally { loadingVariants.value = false }
}

// ===== INFO =====
async function saveInfo() {
    if (!form.value.name || !form.value.brandId || !form.value.categoryId) {
        infoError.value = 'Vui lòng nhập đầy đủ tên, thương hiệu và danh mục'
        return
    }
    savingInfo.value = true
    infoError.value = ''
    if (thumbnailFile.value) form.value.thumbnail = ''
    try {
        await api.put('/laptops/' + laptop.value.id, form.value)
        await fetchLaptop(laptop.value.id)
        alert('Đã lưu thông tin!')
    } catch (e) {
        infoError.value = e.response?.data?.message || 'Có lỗi xảy ra'
    } finally { savingInfo.value = false }
}

function autoSlug() {
    form.value.slug = form.value.name.toLowerCase()
        .normalize('NFD').replace(/[\u0300-\u036f]/g, '')
        .replace(/đ/g, 'd').replace(/[^a-z0-9\s-]/g, '')
        .trim().replace(/\s+/g, '-')
}

function onFileChange(e) {
    const file = e.target.files[0]
    if (!file) return
    thumbnailFile.value = file
    urlInput.value = ''
    const reader = new FileReader()
    reader.onload = () => { thumbnailPreview.value = reader.result }
    reader.readAsDataURL(file)
}

function onUrlInput() {
    thumbnailFile.value = null
    thumbnailPreview.value = urlInput.value
    form.value.thumbnail = urlInput.value
}

// ===== VARIANTS =====
function openVariantForm(v) {
    editingVariant.value = v
    const selectedOptions = {}
    if (v.options) {
        v.options.forEach(opt => {
            const ot = optionTypes.value.find(t => t.name === opt.type)
            if (ot) selectedOptions[ot.id] = opt.id
        })
    }
    variantForm.value = { sku: v.sku, price: v.price, salePrice: v.salePrice || null, stock: v.stock, selectedOptions }
    discountPercent.value = v.salePrice && v.price
        ? Math.round((1 - v.salePrice / v.price) * 100) : ''
    variantError.value = ''
    salePriceError.value = ''
}

function cancelVariantEdit() {
    editingVariant.value = null
    variantForm.value = defaultVariantForm()
    discountPercent.value = ''
    salePriceError.value = ''
    variantError.value = ''
}

async function saveVariant() {
    if (!variantForm.value.sku || !variantForm.value.price) {
        variantError.value = 'Vui lòng nhập đủ thông tin giá'
        return
    }
    if (salePriceError.value) { variantError.value = salePriceError.value; return }
    const selectedIds = Object.values(variantForm.value.selectedOptions).filter(Boolean)
    if (selectedIds.length < optionTypes.value.length) {
        const missing = optionTypes.value
            .filter(ot => !variantForm.value.selectedOptions[ot.id])
            .map(ot => ot.displayName).join(', ')
        variantError.value = 'Vui lòng chọn đủ cấu hình: ' + missing
        return
    }
    savingVariant.value = true
    variantError.value = ''
    try {
        const payload = {
            sku: variantForm.value.sku, price: variantForm.value.price,
            salePrice: variantForm.value.salePrice || null, optionValueIds: selectedIds
        }
        if (editingVariant.value) {
            await api.put('/laptops/variants/' + editingVariant.value.id, payload)
        } else {
            await api.post('/laptops/' + laptop.value.id + '/variants', payload)
        }
        cancelVariantEdit()
        await fetchVariants()
        await fetchLaptop(laptop.value.id)
    } catch (e) {
        variantError.value = e.response?.data?.message || 'Có lỗi xảy ra'
    } finally { savingVariant.value = false }
}

async function deleteVariant(v) {
    if (!confirm('Xóa biến thể ' + v.sku + '?')) return
    try {
        await api.delete('/laptops/variants/' + v.id)
        await fetchVariants()
        await fetchLaptop(laptop.value.id)
    } catch (e) { alert(e.response?.data?.message || 'Lỗi xóa') }
}

function shortenOptionValue(typeName, value) {
    if (!value) return ''
    const v = value.trim()
    if (typeName === 'CPU') {
        const intelMatch = v.match(/Intel Core (i\d)[- ](\S+)/i)
        if (intelMatch) return `${intelMatch[1].toUpperCase()}-${intelMatch[2].toUpperCase()}`
        const amdMatch = v.match(/AMD Ryzen (\d) (\S+)/i)
        if (amdMatch) return `R${amdMatch[1]}-${amdMatch[2].toUpperCase()}`
        return v.replace(/[^A-Z0-9]/gi, '').toUpperCase().slice(0, 10)
    }
    if (typeName === 'RAM') return v.replace(/\s/g, '').toUpperCase()
    if (typeName === 'Storage') {
        const match = v.match(/(\d+)(GB|TB)/i)
        return match ? `${match[1]}${match[2].toUpperCase()}` : v.replace(/[^A-Z0-9]/gi, '').toUpperCase().slice(0, 6)
    }
    if (typeName === 'Screen Size') return v.replace('.', '').replace(/[^0-9]/g, '')
    if (typeName === 'Color') return v.toUpperCase().slice(0, 5)
    return v.replace(/[^A-Z0-9]/gi, '').toUpperCase().slice(0, 6)
}

function autoGenSku() {
    const nameParts = laptop.value?.name?.split(' ') || []
    const laptopPart = nameParts.slice(0, 3)
        .map(p => p.toUpperCase().normalize('NFD').replace(/[̀-ͯ]/g, '').replace(/[^A-Z0-9]/g, ''))
        .filter(Boolean).join('-').slice(0, 12) || 'LAPTOP'
    const optionPart = optionTypes.value
        .map(ot => {
            const id = variantForm.value.selectedOptions[ot.id]
            if (!id) return null
            const ov = ot.values.find(v => v.id === id)
            return shortenOptionValue(ot.name, ov?.value)
        }).filter(Boolean).join('-')
    variantForm.value.sku = optionPart ? `${laptopPart}-${optionPart}` : laptopPart
}

function onPriceInput() { discountPercent.value = ''; variantForm.value.salePrice = null; salePriceError.value = '' }

function onSalePriceInput() {
    salePriceError.value = ''
    discountPercent.value = ''
    if (!variantForm.value.salePrice) return
    if (!Number.isInteger(variantForm.value.salePrice) || variantForm.value.salePrice <= 0) {
        salePriceError.value = 'Giá KM phải là số nguyên dương'; return
    }
    if (variantForm.value.price && variantForm.value.salePrice >= variantForm.value.price) {
        salePriceError.value = 'Giá KM phải thấp hơn giá gốc'
    } else if (variantForm.value.price) {
        discountPercent.value = Math.round((1 - variantForm.value.salePrice / variantForm.value.price) * 100)
    }
}

function applyDiscount() {
    salePriceError.value = ''
    if (!discountPercent.value) { variantForm.value.salePrice = null; return }
    if (!Number.isInteger(discountPercent.value) || discountPercent.value <= 0 || discountPercent.value >= 100) {
        salePriceError.value = 'Phần trăm phải từ 1-99'; variantForm.value.salePrice = null; return
    }
    if (!variantForm.value.price) { salePriceError.value = 'Nhập giá gốc trước'; return }
    variantForm.value.salePrice = Math.round(variantForm.value.price * (1 - discountPercent.value / 100))
}

// ===== SERIALS =====
function loadSerialTab() {
    fetchSerials()
    fetchSerialStatCount()
    // Load variants nếu chưa có
    if (variants.value.length === 0) fetchVariants()
}

function goToSerialTab(variantId) {
    serialFilterVariant.value = variantId
    tab.value = 'serials'
    loadSerialTab()
}

async function fetchSerials() {
    loadingSerials.value = true
    try {
        const params = { page: serialPage.value, size: 20 }
        if (serialFilterVariant.value) params.variantId = serialFilterVariant.value
        else params.laptopId = laptop.value.id
        if (serialFilterStatus.value) params.status = serialFilterStatus.value
        if (serialKeyword.value) params.keyword = serialKeyword.value
        const res = await api.get('/serials', { params })
        const data = res.data.data
        serials.value = data.content || []
        serialTotalPages.value = data.totalPages || 0
        // Đếm tổng không filter status
        if (serialFilterStatus.value) {
            const totalParams = { ...params }
            delete totalParams.status
            totalParams.page = 0; totalParams.size = 1
            const tr = await api.get('/serials', { params: totalParams })
            serialTotal.value = tr.data.data?.totalElements || 0
        } else {
            serialTotal.value = data.totalElements || 0
        }
    } catch (e) { console.error(e) }
    finally { loadingSerials.value = false }
}

async function fetchSerialStatCount() {
    try {
        const baseParams = serialFilterVariant.value
            ? { variantId: serialFilterVariant.value }
            : { laptopId: laptop.value.id }
        const results = await Promise.all(
            serialStatuses.map(s => api.get('/serials', {
                params: { ...baseParams, status: s.value, page: 0, size: 1 }
            }))
        )
        serialStatuses.forEach((s, i) => {
            serialStatCount.value[s.value] = results[i].data.data?.totalElements || 0
        })
    } catch (e) { console.error(e) }
}

function onSerialSearch() {
    clearTimeout(serialSearchTimer)
    serialSearchTimer = setTimeout(fetchSerials, 300)
}

function goSerialPage(page) {
    if (page < 0 || page >= serialTotalPages.value) return
    serialPage.value = page
    fetchSerials()
}

async function openImportModal() {
    importForm.value = { variantId: serialFilterVariant.value || '', importPrice: null, serialsText: '', note: '' }
    importError.value = ''
    importResult.value = 0
    importCount.value = 0
    importDupeCount.value = 0
    generateCount.value = 10
    importVariantStock.value = null
    if (importForm.value.variantId) await loadImportVariantStock()
    showImport.value = true
}

async function loadImportVariantStock() {
    importVariantStock.value = null
    if (!importForm.value.variantId) return
    try {
        const [a, s, d] = await Promise.all([
            api.get('/serials', { params: { variantId: importForm.value.variantId, status: 'AVAILABLE', page: 0, size: 1 } }),
            api.get('/serials', { params: { variantId: importForm.value.variantId, status: 'SOLD', page: 0, size: 1 } }),
            api.get('/serials', { params: { variantId: importForm.value.variantId, status: 'DEFECTIVE', page: 0, size: 1 } }),
        ])
        importVariantStock.value = {
            available: a.data.data?.totalElements || 0,
            sold: s.data.data?.totalElements || 0,
            defective: d.data.data?.totalElements || 0,
        }
    } catch (e) { console.error(e) }
}

function generateSerials() {
    const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZ0123456789'
    const existing = new Set(importForm.value.serialsText.split('\n').map(s => s.trim()).filter(Boolean))
    const generated = []
    let attempts = 0
    while (generated.length < generateCount.value && attempts < 1000) {
        attempts++
        let serial = ''
        for (let i = 0; i < 7; i++) serial += chars[Math.floor(Math.random() * chars.length)]
        if (!existing.has(serial)) { existing.add(serial); generated.push(serial) }
    }
    const current = importForm.value.serialsText.trim()
    importForm.value.serialsText = current ? current + '\n' + generated.join('\n') : generated.join('\n')
    updateImportCount()
}

function updateImportCount() {
    const lines = importForm.value.serialsText.split('\n').map(s => s.trim()).filter(Boolean)
    const unique = new Set(lines)
    importCount.value = unique.size
    importDupeCount.value = lines.length - unique.size
}

async function saveImport() {
    if (!importForm.value.variantId || !importForm.value.importPrice || !importForm.value.serialsText.trim()) {
        importError.value = 'Vui lòng chọn cấu hình, nhập giá và danh sách serial'
        return
    }
    const serials = importForm.value.serialsText.split('\n').map(s => s.trim()).filter(Boolean)
    if (serials.length === 0) { importError.value = 'Danh sách serial trống'; return }
    savingImport.value = true
    importError.value = ''
    importResult.value = 0
    try {
        const res = await api.post('/serials/import/batch', {
            variantId: importForm.value.variantId,
            serials,
            importPrice: importForm.value.importPrice,
            note: importForm.value.note,
        })
        const data = res.data.data
        importResult.value = data?.imported || 0
        if (data?.imported === 0) {
            importError.value = 'Không nhập được serial nào. Tất cả đã tồn tại trong hệ thống.'
        } else {
            if (data?.skipped?.length > 0) {
                importError.value = `Bỏ qua ${data.skipped.length} serial đã tồn tại: ${data.skipped.join(', ')}`
            }
            importForm.value.serialsText = ''
            await fetchSerials()
            await fetchSerialStatCount()
            await fetchVariants()
            await fetchLaptop(laptop.value.id)
        }
    } catch (e) {
        importError.value = e.response?.data?.message || 'Lỗi nhập serial'
    } finally { savingImport.value = false }
}

function openStatusModal(serial) {
    selectedSerial.value = serial
    statusForm.value = { status: serial.status, note: '' }
    showStatusModal.value = true
}

async function saveStatus() {
    savingStatus.value = true
    try {
        await api.patch('/serials/' + selectedSerial.value.id + '/status', statusForm.value)
        showStatusModal.value = false
        await fetchSerials()
        await fetchSerialStatCount()
        await fetchVariants()
    } catch (e) { alert(e.response?.data?.message || 'Lỗi cập nhật') }
    finally { savingStatus.value = false }
}

async function deleteSerial(s) {
    if (!confirm('Xóa serial ' + s.serialNumber + '?')) return
    try {
        await api.delete('/serials/' + s.id)
        await fetchSerials()
        await fetchSerialStatCount()
        await fetchVariants()
    } catch (e) { alert(e.response?.data?.message || 'Lỗi xóa') }
}

function serialStatusLabel(s) { return serialStatuses.find(x => x.value === s)?.label || s }
function serialStatusBadge(s) {
    return { AVAILABLE: 'bg-success', SOLD: 'bg-primary', DEFECTIVE: 'bg-danger', RETURNED: 'bg-warning text-dark' }[s] || 'bg-secondary'
}

function formatPrice(p) {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p || 0)
}
function formatDate(d) {
    if (!d) return '—'
    return new Date(d).toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' })
}
</script>