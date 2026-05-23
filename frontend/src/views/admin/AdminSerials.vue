src/views/admin/AdminSerials.vue
<template>
    <div>
        <!-- Toolbar -->
        <div class="card border-0 shadow-sm p-3 mb-3">
            <div class="d-flex gap-2 flex-wrap justify-content-between">
                <div class="d-flex gap-2 flex-wrap">
                    <input v-model="keyword" class="form-control form-control-sm" style="width:220px"
                        placeholder="Tìm serial number..." @input="fetchSerials">
                    <select v-model="filterStatus" class="form-select form-select-sm" style="width:150px"
                        @change="fetchSerials">
                        <option value="">Tất cả trạng thái</option>
                        <option v-for="s in statuses" :key="s.value" :value="s.value">{{ s.label }}</option>
                    </select>
                    <select v-model="filterLaptopId" class="form-select form-select-sm" style="width:200px"
                        @change="onFilterLaptopChange">
                        <option value="">Tất cả sản phẩm</option>
                        <option v-for="l in laptopOptions" :key="l.id" :value="l.id">
                            {{ l.name }}
                        </option>
                    </select>
                    <select v-if="filterVariants.length > 0" v-model="filterVariantId"
                        class="form-select form-select-sm" style="width:200px" @change="fetchSerials">
                        <option value="">Tất cả cấu hình</option>
                        <option v-for="v in filterVariants" :key="v.id" :value="v.id">
                            {{ v.variantInfo }} ({{ v.sku }})
                        </option>
                    </select>
                </div>
                <div class="d-flex gap-2 align-items-center">
                    <button class="btn btn-sm btn-primary" @click="openImport">
                        + Nhập serial
                    </button>
                </div>
            </div>
        </div>

        <!-- Stat cards -->
        <div class="row g-3 mb-3">
            <div v-for="s in statuses" :key="s.value" class="col">
                <div class="card border-0 shadow-sm text-center p-3">
                    <div class="fs-4">{{ s.icon }}</div>
                    <div class="fw-bold fs-5">{{ statCount[s.value] || 0 }}</div>
                    <div class="small text-muted">{{ s.label }}</div>
                </div>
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
                                <th>Serial Number</th>
                                <th>Laptop / Variant</th>
                                <th>Giá nhập</th>
                                <th>Trạng thái</th>
                                <th>Ngày nhập</th>
                                <th>Ngày bán</th>
                                <th>Ghi chú</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr v-for="s in serials" :key="s.id">
                                <td>
                                    <span class="font-monospace fw-bold">{{ s.serialNumber }}</span>
                                </td>
                                <td class="small">
                                    <div class="fw-bold">{{ s.laptopName }}</div>
                                    <div class="text-muted">{{ s.variantSku }}</div>
                                </td>
                                <td class="small">{{ formatPrice(s.importPrice) }}</td>
                                <td>
                                    <span class="badge" :class="statusBadge(s.status)">
                                        {{ statusLabel(s.status) }}
                                    </span>
                                </td>
                                <td class="small text-muted">{{ formatDate(s.importedAt) }}</td>
                                <td class="small text-muted">
                                    {{ s.soldAt ? formatDate(s.soldAt) : '—' }}
                                </td>
                                <td class="small text-muted">{{ s.note || '—' }}</td>
                                <td>
                                    <div class="d-flex gap-1">
                                        <button v-if="s.status !== 'SOLD'" class="btn btn-sm btn-outline-warning"
                                            @click="openStatusModal(s)">
                                            Đổi trạng thái
                                        </button>
                                        <button v-if="s.status !== 'SOLD'" class="btn btn-sm btn-outline-danger"
                                            @click="deleteSerial(s)">
                                            Xóa
                                        </button>
                                        <span v-if="s.orderId" class="badge bg-light text-dark border small">
                                            Đơn #{{ s.orderId }}
                                        </span>
                                    </div>
                                </td>
                            </tr>
                            <tr v-if="serials.length === 0">
                                <td colspan="8" class="text-center text-muted py-4">
                                    Chưa có serial number nào
                                </td>
                            </tr>
                        </tbody>
                    </table>
                </div>

                <!-- Footer: tổng + phân trang -->
                <div class="p-3 border-top d-flex justify-content-between align-items-center">
                    <small class="text-muted">Tổng {{ totalCount }} serial</small>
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



        <!-- ===== MODAL NHẬP SERIAL ===== -->
        <div v-if="showImportBatch" class="modal d-block" style="background:rgba(0,0,0,0.5)">
            <div class="modal-dialog modal-dialog-centered modal-lg">
                <div class="modal-content border-0">
                    <div class="modal-header">
                        <h5 class="modal-title fw-bold">Nhập serial number</h5>
                        <button class="btn-close" @click="showImportBatch = false"></button>
                    </div>
                    <div class="modal-body">
                        <div class="row g-3">
                            <div class="col-md-6">
                                <label class="form-label fw-bold">Laptop / Variant *</label>
                                <select v-model="batchForm.laptopId" class="form-select" @change="loadVariantsForBatch">
                                    <option value="">-- Chọn laptop --</option>
                                    <option v-for="l in laptopOptions" :key="l.id" :value="l.id">
                                        {{ l.name }}
                                    </option>
                                </select>
                                <select v-if="batchVariants.length > 0" v-model="batchForm.variantId"
                                    class="form-select mt-2" @change="loadVariantStock">
                                    <option value="">-- Chọn cấu hình --</option>
                                    <option v-for="v in batchVariants" :key="v.id" :value="v.id">
                                        {{ v.variantInfo }} ({{ v.sku }})
                                    </option>
                                </select>
                                <div v-if="batchForm.variantId && variantStockInfo !== null"
                                    class="mt-1 small d-flex gap-2">
                                    <span class="badge bg-success">🟢 Còn hàng: {{ variantStockInfo.available }}</span>
                                    <span class="badge bg-primary">🔵 Đã bán: {{ variantStockInfo.sold }}</span>
                                    <span v-if="variantStockInfo.defective > 0" class="badge bg-danger">
                                        🔴 Lỗi: {{ variantStockInfo.defective }}
                                    </span>
                                </div>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label fw-bold">Giá nhập chung *</label>
                                <div class="input-group">
                                    <input v-model.number="batchForm.importPrice" type="number" class="form-control"
                                        placeholder="25000000">
                                    <span class="input-group-text">₫</span>
                                </div>
                                <small v-if="batchForm.importPrice" class="text-muted">
                                    = {{ formatPrice(batchForm.importPrice) }}
                                </small>
                            </div>
                            <div class="col-12">
                                <label class="form-label fw-bold">
                                    Danh sách serial
                                    <span class="text-muted fw-normal"></span>
                                </label>
                                <div class="d-flex gap-2 mb-2 align-items-center">
                                    <input v-model.number="generateCount" type="number" min="1" max="100"
                                        class="form-control form-control-sm" style="width:90px" placeholder="SL">
                                    <button class="btn btn-sm btn-outline-success" @click="generateSerials"
                                        :disabled="!generateCount || generateCount < 1">
                                        ⚡ Generate {{ generateCount || '' }} serial
                                    </button>
                                </div>
                                <textarea v-model="batchForm.serialsText" class="form-control font-monospace" rows="8"
                                    placeholder="5CD1234567&#10;5CD1234568&#10;5CD1234569&#10;(mỗi dòng 1 serial)"
                                    @input="updateBatchCount"></textarea>
                                <div class="d-flex justify-content-between mt-1">
                                    <small class="text-muted">{{ batchCount }} serial sẽ được nhập</small>
                                    <div class="d-flex gap-2 align-items-center">
                                        <small v-if="duplicateCount > 0" class="text-warning">
                                            ⚠️ {{ duplicateCount }} trùng trong danh sách
                                        </small>
                                        <!-- <button class="btn btn-outline-secondary btn-sm py-0" style="font-size:0.7rem"
                                            @click="checkDbDuplicates" :disabled="checkingDb || batchCount === 0">
                                            <span v-if="checkingDb" class="spinner-border spinner-border-sm"></span>
                                            <span v-else>🔍 Kiểm tra trùng DB</span>
                                        </button> -->
                                    </div>
                                </div>
                                <div v-if="dbDuplicates.length > 0" class="alert alert-warning py-2 mt-2 small">
                                    <strong>{{ dbDuplicates.length }} serial đã tồn tại trong hệ thống:</strong>
                                    <div class="font-monospace mt-1">{{ dbDuplicates.join(', ') }}</div>
                                    <button class="btn btn-sm btn-outline-warning mt-1" @click="removeDbDuplicates">
                                        Xóa các serial trùng khỏi danh sách
                                    </button>
                                </div>
                                <div v-else-if="dbDuplicates !== null && !checkingDb && batchCount > 0 && checkedDb"
                                    class="text-success small mt-1">
                                    ✓ Không có serial nào trùng với database
                                </div>
                            </div>
                            <div class="col-12">
                                <label class="form-label">Ghi chú chung</label>
                                <input v-model="batchForm.note" class="form-control" placeholder="Lô nhập tháng 3/2026">
                            </div>
                        </div>
                        <div v-if="batchResult > 0" class="alert alert-success mt-3 py-2 small">
                            ✓ Đã nhập thành công {{ batchResult }} serial
                        </div>
                        <div v-if="batchError" class="alert alert-danger mt-3 py-2 small">{{ batchError }}</div>
                    </div>
                    <div class="modal-footer">
                        <button class="btn btn-secondary" @click="showImportBatch = false">Đóng</button>
                        <button class="btn btn-primary" @click="saveImportBatch" :disabled="saving">
                            <span v-if="saving" class="spinner-border spinner-border-sm me-1"></span>
                            Nhập hàng
                        </button>
                    </div>
                </div>
            </div>
        </div>

        <!-- ===== MODAL ĐỔI TRẠNG THÁI ===== -->
        <div v-if="showStatusModal && selectedSerial" class="modal d-block" style="background:rgba(0,0,0,0.5)">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content border-0">
                    <div class="modal-header">
                        <h5 class="modal-title fw-bold">Đổi trạng thái serial</h5>
                        <button class="btn-close" @click="showStatusModal = false"></button>
                    </div>
                    <div class="modal-body">
                        <p class="text-muted small mb-3">
                            Serial: <strong class="font-monospace">{{ selectedSerial.serialNumber }}</strong>
                        </p>
                        <div class="mb-3">
                            <label class="form-label fw-bold">Trạng thái mới</label>
                            <select v-model="statusForm.status" class="form-select">
                                <option v-for="s in statuses.filter(x => x.value !== 'SOLD')" :key="s.value"
                                    :value="s.value">
                                    {{ s.icon }} {{ s.label }}
                                </option>
                            </select>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Ghi chú</label>
                            <input v-model="statusForm.note" class="form-control" placeholder="Lý do đổi trạng thái...">
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button class="btn btn-secondary" @click="showStatusModal = false">Hủy</button>
                        <button class="btn btn-warning" @click="saveStatus" :disabled="saving">Cập nhật</button>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import api from '../../api/axios'

const serials = ref([])
const loading = ref(false)
const saving = ref(false)
const keyword = ref('')
const filterStatus = ref('')
const filterLaptopId = ref('')
const filterVariantId = ref('')
const filterVariants = ref([]) // variants của laptop đang filter
const currentPage = ref(0)
const totalPages = ref(0)
const totalElements = ref(0)
const totalCount = ref(0) // tổng không filter status
const statCount = ref({})
const laptopOptions = ref([])
const route = useRoute()

const showImportBatch = ref(false)
const showStatusModal = ref(false)
const selectedSerial = ref(null)
const batchError = ref('')
const batchResult = ref(null)
const batchCount = ref(0)
const generateCount = ref(10)
const duplicateCount = ref(0)
const dbDuplicates = ref([]) // serial đã tồn tại trong DB
const checkingDb = ref(false)
const checkedDb = ref(false)
const variantStockInfo = ref(null)

const batchVariants = ref([])
const batchForm = ref({ laptopId: '', variantId: '', serialsText: '', importPrice: null, note: '' })
const statusForm = ref({ status: 'AVAILABLE', note: '' })

const statuses = [
    { value: 'AVAILABLE', label: 'Còn hàng', icon: '🟢' },
    { value: 'SOLD', label: 'Đã bán', icon: '🔵' },
    { value: 'DEFECTIVE', label: 'Lỗi/Hỏng', icon: '🔴' },
    { value: 'RETURNED', label: 'Trả hàng', icon: '🟡' },
]

onMounted(async () => {
    await fetchLaptopOptions()
    if (route.query.variantId) {
        const vid = Number(route.query.variantId)
        filterVariantId.value = vid
        // Lấy laptopId từ variantId → set dropdown laptop + load variants
        try {
            const lidRes = await api.get('/laptops/variants/' + vid + '/laptop-id')
            const laptopId = lidRes.data.data
            if (laptopId) {
                filterLaptopId.value = laptopId
                const vRes = await api.get('/laptops/' + laptopId + '/variants')
                filterVariants.value = vRes.data.data || []
            }
        } catch (e) { console.error(e) }
    }
    await fetchSerials()
    await fetchStatCount()
})

async function fetchSerials() {
    loading.value = true
    try {
        const params = { page: currentPage.value, size: 20 }
        if (keyword.value) params.keyword = keyword.value
        if (filterStatus.value) params.status = filterStatus.value
        if (filterLaptopId.value) params.laptopId = filterLaptopId.value
        if (filterVariantId.value) params.variantId = filterVariantId.value
        const res = await api.get('/serials', { params })
        const data = res.data.data
        serials.value = data.content || []
        totalPages.value = data.totalPages || 0
        totalElements.value = data.totalElements || 0
        // Đếm tổng không filter status để hiển thị ở footer
        if (filterStatus.value) {
            const totalParams = { ...params }
            delete totalParams.status
            delete totalParams.page
            const totalRes = await api.get('/serials', { params: { ...totalParams, page: 0, size: 1 } })
            totalCount.value = totalRes.data.data?.totalElements || 0
        } else {
            totalCount.value = data.totalElements || 0
        }
    } catch (e) {
        console.error('fetchSerials error:', e.response?.status, e.response?.data)
        alert('Lỗi tải serial: ' + (e.response?.data?.message || e.message))
    }
    finally { loading.value = false }
}

async function fetchStatCount() {
    try {
        // Đếm theo filter đang active
        const baseParams = {}
        if (filterLaptopId.value) baseParams.laptopId = filterLaptopId.value
        if (filterVariantId.value) baseParams.variantId = filterVariantId.value

        const results = await Promise.all(
            statuses.map(s => api.get('/serials', {
                params: { ...baseParams, status: s.value, page: 0, size: 1 }
            }))
        )
        statuses.forEach((s, i) => {
            statCount.value[s.value] = results[i].data.data?.totalElements || 0
        })
    } catch (e) { console.error(e) }
}

async function fetchLaptopOptions() {
    try {
        // Lấy danh sách laptop (có variantCount)
        const res = await api.get('/laptops', { params: { page: 0, size: 100 } })
        laptopOptions.value = res.data.data?.content || []
    } catch (e) { console.error(e) }
}

async function onFilterLaptopChange() {
    filterVariantId.value = ''
    filterVariants.value = []
    fetchSerials()
    if (!filterLaptopId.value) return
    try {
        const res = await api.get('/laptops/' + filterLaptopId.value + '/variants')
        filterVariants.value = res.data.data || []
    } catch (e) { console.error(e) }
}

async function loadVariantsForImport() {
    importForm.value.variantId = ''
    importVariants.value = []
    if (!importForm.value.laptopId) return
    try {
        const res = await api.get('/laptops/' + importForm.value.laptopId + '/variants')
        importVariants.value = res.data.data || []
    } catch (e) { console.error(e) }
}

async function checkDbDuplicates() {
    const lines = batchForm.value.serialsText
        .split('\n').map(s => s.trim().toUpperCase()).filter(s => s.length > 0)
    const unique = [...new Set(lines)]
    if (unique.length === 0) return

    checkingDb.value = true
    dbDuplicates.value = []
    try {
        const res = await api.post('/serials/check-duplicates', { serials: unique })
        dbDuplicates.value = res.data.data || []
        checkedDb.value = true
    } catch (e) {
        console.error(e)
    } finally { checkingDb.value = false }
}

function removeDbDuplicates() {
    const dupes = new Set(dbDuplicates.value)
    const cleaned = batchForm.value.serialsText
        .split('\n')
        .filter(s => !dupes.has(s.trim().toUpperCase()))
        .join('\n')
    batchForm.value.serialsText = cleaned
    dbDuplicates.value = []
    checkedDb.value = false
    updateBatchCount()
}

async function openImport() {
    batchError.value = ''
    batchResult.value = null
    batchCount.value = 0
    duplicateCount.value = 0
    generateCount.value = 1
    dbDuplicates.value = []
    checkedDb.value = false
    variantStockInfo.value = null

    // Pre-fill từ filter đang active
    batchForm.value = {
        laptopId: filterLaptopId.value || '',
        variantId: filterVariantId.value || '',
        serialsText: '',
        importPrice: null,
        note: ''
    }

    // Load variants nếu đã chọn laptop
    batchVariants.value = []
    if (batchForm.value.laptopId) {
        try {
            const res = await api.get('/laptops/' + batchForm.value.laptopId + '/variants')
            batchVariants.value = res.data.data || []
        } catch (e) { console.error(e) }
    }

    // Load stock nếu đã có variantId
    if (batchForm.value.variantId) await loadVariantStock()

    showImportBatch.value = true
}

async function loadVariantStock() {
    variantStockInfo.value = null
    if (!batchForm.value.variantId) return
    try {
        const res = await api.get('/serials', {
            params: { variantId: batchForm.value.variantId, page: 0, size: 1 }
        })
        // Đếm từng trạng thái
        const [avRes, soldRes, defRes] = await Promise.all([
            api.get('/serials', { params: { variantId: batchForm.value.variantId, status: 'AVAILABLE', page: 0, size: 1 } }),
            api.get('/serials', { params: { variantId: batchForm.value.variantId, status: 'SOLD', page: 0, size: 1 } }),
            api.get('/serials', { params: { variantId: batchForm.value.variantId, status: 'DEFECTIVE', page: 0, size: 1 } }),
        ])
        variantStockInfo.value = {
            available: avRes.data.data?.totalElements || 0,
            sold: soldRes.data.data?.totalElements || 0,
            defective: defRes.data.data?.totalElements || 0,
        }
    } catch (e) { console.error(e) }
}

async function loadVariantsForBatch() {
    batchForm.value.variantId = ''
    batchVariants.value = []
    if (!batchForm.value.laptopId) return
    try {
        const res = await api.get('/laptops/' + batchForm.value.laptopId + '/variants')
        batchVariants.value = res.data.data || []
    } catch (e) { console.error(e) }
}

function openImportOne() {
    importForm.value = { laptopId: '', variantId: '', serialNumber: '', importPrice: null, note: '' }
    importVariants.value = []
    importError.value = ''
    showImportOne.value = true
}

function openImportBatch() {
    batchForm.value = { laptopId: '', variantId: '', serialsText: '', importPrice: null, note: '' }
    batchVariants.value = []
    variantStockInfo.value = null
    batchError.value = ''
    batchResult.value = null
    batchCount.value = 0
    showImportBatch.value = true
}

function generateSerials() {
    const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZ0123456789' // bỏ I, O dễ nhầm
    const existing = new Set(
        batchForm.value.serialsText.split('\n').map(s => s.trim()).filter(Boolean)
    )
    const generated = []
    let attempts = 0
    while (generated.length < generateCount.value && attempts < 1000) {
        attempts++
        // Format Dell: 7 ký tự alphanumeric
        let serial = ''
        for (let i = 0; i < 7; i++) {
            serial += chars[Math.floor(Math.random() * chars.length)]
        }
        if (!existing.has(serial)) {
            existing.add(serial)
            generated.push(serial)
        }
    }
    const current = batchForm.value.serialsText.trim()
    batchForm.value.serialsText = current
        ? current + '\n' + generated.join('\n')
        : generated.join('\n')
    updateBatchCount()
}

function updateBatchCount() {
    const lines = batchForm.value.serialsText
        .split('\n').map(s => s.trim()).filter(s => s.length > 0)
    const unique = new Set(lines)
    batchCount.value = unique.size
    duplicateCount.value = lines.length - unique.size
    dbDuplicates.value = []
    checkedDb.value = false
}



async function saveImportBatch() {
    if (!batchForm.value.variantId || !batchForm.value.importPrice || !batchForm.value.serialsText.trim()) {
        batchError.value = 'Vui lòng chọn variant, nhập giá và danh sách serial'
        return
    }
    const serials = batchForm.value.serialsText
        .split('\n').map(s => s.trim()).filter(s => s.length > 0)
    if (serials.length === 0) { batchError.value = 'Danh sách serial trống'; return }

    saving.value = true
    batchError.value = ''
    batchResult.value = null
    try {
        const res = await api.post('/serials/import/batch', {
            variantId: batchForm.value.variantId,
            serials,
            importPrice: batchForm.value.importPrice,
            note: batchForm.value.note,
        })
        const data = res.data.data
        batchResult.value = data?.imported || 0
        if (data?.imported === 0) {
            batchError.value = 'Không nhập được serial nào. Tất cả serial đã tồn tại trong hệ thống.'
        } else {
            if (data?.skipped?.length > 0) {
                batchError.value = `Bỏ qua ${data.skipped.length} serial đã tồn tại: ${data.skipped.join(', ')}`
            }
            batchForm.value.serialsText = ''
            await fetchSerials()
            await fetchStatCount()
        }
    } catch (e) {
        batchError.value = e.response?.data?.message || 'Lỗi nhập serial'
    } finally { saving.value = false }
}

function openStatusModal(serial) {
    selectedSerial.value = serial
    statusForm.value = { status: serial.status, note: '' }
    showStatusModal.value = true
}

async function saveStatus() {
    saving.value = true
    try {
        await api.patch('/serials/' + selectedSerial.value.id + '/status', statusForm.value)
        showStatusModal.value = false
        await fetchSerials()
        await fetchStatCount()
    } catch (e) { alert(e.response?.data?.message || 'Lỗi cập nhật') }
    finally { saving.value = false }
}

async function deleteSerial(serial) {
    if (!confirm('Xóa serial ' + serial.serialNumber + '?')) return
    try {
        await api.delete('/serials/' + serial.id)
        await fetchSerials()
        await fetchStatCount()
    } catch (e) { alert(e.response?.data?.message || 'Lỗi xóa') }
}

function goToPage(page) {
    if (page < 0 || page >= totalPages.value) return
    currentPage.value = page
    fetchSerials()
}

function statusLabel(s) { return statuses.find(x => x.value === s)?.label || s }
function statusBadge(s) {
    const map = { AVAILABLE: 'bg-success', SOLD: 'bg-primary', DEFECTIVE: 'bg-danger', RETURNED: 'bg-warning text-dark' }
    return map[s] || 'bg-secondary'
}
function formatPrice(p) {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p || 0)
}
function formatDate(d) {
    if (!d) return '—'
    return new Date(d).toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' })
}
</script>