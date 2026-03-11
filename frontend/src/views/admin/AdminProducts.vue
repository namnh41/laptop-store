<!-- src/views/admin/AdminProducts.vue -->
<template>
    <div>
        <!-- Toolbar -->
        <div class="card border-0 shadow-sm p-3 mb-3">
            <div class="d-flex gap-2 flex-wrap justify-content-between">
                <div class="d-flex gap-2 flex-wrap">
                    <input v-model="keyword" class="form-control form-control-sm" style="width:220px"
                        placeholder="Tìm laptop..." @input="fetchLaptops">
                    <select v-model="filterBrand" class="form-select form-select-sm" style="width:140px"
                        @change="fetchLaptops">
                        <option value="">Tất cả brand</option>
                        <option v-for="b in brands" :key="b.id" :value="b.id">{{ b.name }}</option>
                    </select>
                    <select v-model="filterCategory" class="form-select form-select-sm" style="width:150px"
                        @change="fetchLaptops">
                        <option value="">Tất cả danh mục</option>
                        <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
                    </select>
                </div>
                <button class="btn btn-primary btn-sm" @click="openLaptopForm()">+ Thêm laptop</button>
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
                                <th>Ảnh</th>
                                <th>Tên laptop</th>
                                <th>Brand</th>
                                <th>Danh mục</th>
                                <th>Giá từ</th>
                                <th>Biến thể</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr v-for="laptop in laptops" :key="laptop.id">
                                <td>
                                    <img :src="laptop.thumbnail || 'https://placehold.co/60x45'"
                                        style="width:60px;height:45px;object-fit:cover" class="rounded">
                                </td>
                                <td>
                                    <p class="fw-bold mb-0">{{ laptop.name }}</p>
                                    <small class="text-muted">{{ laptop.slug }}</small>
                                </td>
                                <td><span class="badge bg-secondary">{{ laptop.brandName }}</span></td>
                                <td>{{ laptop.categoryName }}</td>
                                <td class="text-danger fw-bold">{{ formatPrice(laptop.basePrice) }}</td>
                                <td>
                                    <button class="btn btn-sm btn-outline-info" @click="openVariants(laptop)">
                                        {{ laptop.variantCount || 0 }} biến thể
                                    </button>
                                </td>
                                <td>
                                    <div class="d-flex gap-1">
                                        <button class="btn btn-sm btn-outline-primary"
                                            @click="openLaptopForm(laptop)">Sửa</button>
                                        <button class="btn btn-sm btn-outline-danger"
                                            @click="deleteLaptop(laptop)">Xóa</button>
                                    </div>
                                </td>
                            </tr>
                            <tr v-if="laptops.length === 0">
                                <td colspan="7" class="text-center text-muted py-4">Không có sản phẩm</td>
                            </tr>
                        </tbody>
                    </table>
                </div>

                <!-- Phân trang -->
                <div class="p-3 border-top d-flex justify-content-between align-items-center" v-if="totalPages > 0">
                    <small class="text-muted">Tổng {{ totalElements }} sản phẩm</small>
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

        <!-- ========== MODAL THÊM/SỬA LAPTOP ========== -->
        <div v-if="showLaptopForm" class="modal d-block" style="background:rgba(0,0,0,0.5)">
            <div class="modal-dialog modal-lg modal-dialog-centered modal-dialog-scrollable">
                <div class="modal-content border-0">
                    <div class="modal-header">
                        <h5 class="modal-title fw-bold">
                            {{ editingLaptop ? 'Sửa laptop' : 'Thêm laptop mới' }}
                        </h5>
                        <button class="btn-close" @click="showLaptopForm = false"></button>
                    </div>
                    <div class="modal-body">
                        <div class="row g-3">
                            <div class="col-md-8">
                                <label class="form-label fw-bold">Tên laptop *</label>
                                <input v-model="laptopForm.name" class="form-control" placeholder="Dell XPS 15 9530"
                                    @input="autoSlug">
                            </div>
                            <div class="col-md-4">
                                <label class="form-label fw-bold">Slug</label>
                                <input v-model="laptopForm.slug" class="form-control bg-light" readonly>
                            </div>
                            <div class="col-md-4">
                                <label class="form-label fw-bold">Thương hiệu *</label>
                                <select v-model="laptopForm.brandId" class="form-select">
                                    <option :value="null">-- Chọn --</option>
                                    <option v-for="b in brands" :key="b.id" :value="b.id">{{ b.name }}</option>
                                </select>
                            </div>
                            <div class="col-md-4">
                                <label class="form-label fw-bold">Danh mục *</label>
                                <select v-model="laptopForm.categoryId" class="form-select">
                                    <option :value="null">-- Chọn --</option>
                                    <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
                                </select>
                            </div>
                            <div class="col-md-4">
                                <label class="form-label fw-bold">Tấm nền</label>
                                <input v-model="laptopForm.panelType" class="form-control"
                                    placeholder="IPS, OLED, AMOLED...">
                            </div>
                            <div class="col-md-4">
                                <label class="form-label fw-bold">Hệ điều hành</label>
                                <input v-model="laptopForm.os" class="form-control" placeholder="Windows 11, macOS...">
                            </div>
                            <div class="col-md-4">
                                <label class="form-label fw-bold">Khối lượng (kg)</label>
                                <input v-model.number="laptopForm.weight" type="number" step="0.01" class="form-control"
                                    placeholder="1.5">
                            </div>
                            <div class="col-md-4">
                                <label class="form-label fw-bold">Màn hình cảm ứng</label>
                                <select v-model="laptopForm.isTouchscreen" class="form-select">
                                    <option :value="false">Không</option>
                                    <option :value="true">Có</option>
                                </select>
                            </div>
                            <div class="col-12">
                                <label class="form-label fw-bold">Ảnh đại diện</label>
                                <div class="d-flex gap-3 align-items-start">
                                    <div class="flex-grow-1">
                                        <div class="mb-2">
                                            <label class="form-label small text-muted mb-1">Tải từ máy tính</label>
                                            <input type="file" accept="image/*" class="form-control form-control-sm"
                                                @change="onThumbnailFileChange">
                                            <small v-if="thumbnailFile" class="text-success">
                                                ✓ {{ thumbnailFile.name }}
                                            </small>
                                        </div>
                                        <div>
                                            <label class="form-label small text-muted mb-1">Hoặc dán URL</label>
                                            <input v-model="laptopUrlInput" class="form-control form-control-sm"
                                                placeholder="https://..." @input="onUrlInput">
                                        </div>
                                    </div>
                                    <div v-if="thumbnailPreview" class="flex-shrink-0">
                                        <img :src="thumbnailPreview" style="height:90px;width:120px;object-fit:contain"
                                            class="border rounded p-1">
                                    </div>
                                </div>
                            </div>
                            <div class="col-12">
                                <label class="form-label fw-bold">Mô tả</label>
                                <textarea v-model="laptopForm.description" class="form-control" rows="3"
                                    placeholder="Mô tả chi tiết sản phẩm..."></textarea>
                            </div>
                        </div>
                        <div v-if="laptopError" class="alert alert-danger mt-3 py-2 small">
                            {{ laptopError }}
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button class="btn btn-secondary" @click="showLaptopForm = false">Hủy</button>
                        <button class="btn btn-primary" @click="saveLaptop" :disabled="savingLaptop">
                            <span v-if="savingLaptop" class="spinner-border spinner-border-sm me-1"></span>
                            {{ savingLaptop ? 'Đang lưu...' : 'Lưu' }}
                        </button>
                    </div>
                </div>
            </div>
        </div>

        <!-- ========== MODAL QUẢN LÝ BIẾN THỂ ========== -->
        <div v-if="showVariants" class="modal d-block" style="background:rgba(0,0,0,0.5)">
            <div class="modal-dialog modal-xl modal-dialog-centered modal-dialog-scrollable">
                <div class="modal-content border-0">
                    <div class="modal-header">
                        <div>
                            <h5 class="modal-title fw-bold">Biến thể — {{ selectedLaptop?.name }}</h5>
                            <small class="text-muted">Quản lý cấu hình và tồn kho</small>
                        </div>
                        <button class="btn-close" @click="showVariants = false"></button>
                    </div>
                    <div class="modal-body">

                        <!-- Danh sách variant -->
                        <div v-if="loadingVariants" class="text-center py-3">
                            <div class="spinner-border text-primary"></div>
                        </div>
                        <table v-else class="table table-sm align-middle mb-3">
                            <thead class="table-light">
                                <tr>
                                    <th>SKU</th>
                                    <th>Cấu hình</th>
                                    <th>Giá</th>
                                    <th>Giá KM</th>
                                    <th>Tồn kho</th>
                                    <th>Thao tác</th>
                                </tr>
                            </thead>
                            <tbody>
                                <tr v-for="v in variants" :key="v.id">
                                    <td class="small text-muted">{{ v.sku }}</td>
                                    <td class="small">{{ v.variantInfo }}</td>
                                    <td>{{ formatPrice(v.price) }}</td>
                                    <td>
                                        <span v-if="v.salePrice" class="text-danger">
                                            {{ formatPrice(v.salePrice) }}
                                        </span>
                                        <span v-else class="text-muted">—</span>
                                    </td>
                                    <td>
                                        <!-- Inline edit stock -->
                                        <div class="input-group input-group-sm" style="width:100px">
                                            <input v-model.number="v.stock" type="number" min="0" class="form-control"
                                                @change="updateStock(v)">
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
                                    <td colspan="6" class="text-center text-muted py-3">Chưa có biến thể</td>
                                </tr>
                            </tbody>
                        </table>

                        <!-- Form thêm variant -->
                        <div class="card border-primary border-opacity-25 p-3">
                            <h6 class="fw-bold mb-3">
                                {{ editingVariant ? '✏️ Sửa biến thể' : '➕ Thêm biến thể mới' }}
                            </h6>
                            <div class="row g-2">
                                <div class="col-md-4">
                                    <label class="form-label small fw-bold">SKU</label>
                                    <input v-model="variantForm.sku" class="form-control form-control-sm bg-light"
                                        readonly placeholder="Tự động từ cấu hình...">
                                </div>
                                <div class="col-md-4">
                                    <label class="form-label small fw-bold">Giá gốc *</label>
                                    <input v-model.number="variantForm.price" type="number"
                                        class="form-control form-control-sm" placeholder="35000000"
                                        @input="onPriceInput">
                                </div>
                                <div class="col-md-4">
                                    <label class="form-label small fw-bold">Giá khuyến mãi</label>
                                    <div class="input-group input-group-sm mb-1">
                                        <input v-model.number="variantForm.salePrice" type="number"
                                            class="form-control form-control-sm"
                                            :class="salePriceError ? 'is-invalid' : ''" placeholder="Nhập giá KM..."
                                            @input="onSalePriceInput">
                                        <span class="input-group-text">₫</span>
                                    </div>
                                    <div class="input-group input-group-sm">
                                        <input v-model.number="discountPercent" type="number" min="1" max="99"
                                            class="form-control form-control-sm" placeholder="Hoặc nhập % giảm"
                                            @input="applyDiscount">
                                        <span class="input-group-text">%</span>
                                    </div>
                                    <div v-if="salePriceError" class="text-danger small mt-1">{{ salePriceError }}</div>
                                </div>
                                <div class="col-md-4">
                                    <label class="form-label small fw-bold">Tồn kho *</label>
                                    <input v-model.number="variantForm.stock" type="number"
                                        class="form-control form-control-sm" placeholder="10">
                                </div>
                                <div class="col-12">
                                    <label class="form-label small fw-bold">Cấu hình</label>
                                    <div class="row g-2">
                                        <div v-for="ot in optionTypes" :key="ot.id" class="col-md-4">
                                            <label class="form-label small text-muted">{{ ot.displayName }}</label>
                                            <select v-model="variantForm.selectedOptions[ot.id]"
                                                class="form-select form-select-sm">
                                                <option :value="null">-- Không chọn --</option>
                                                <option v-for="ov in ot.values" :key="ov.id" :value="ov.id">
                                                    {{ ov.value }}
                                                </option>
                                            </select>
                                        </div>
                                    </div>
                                </div>
                            </div>
                            <div v-if="variantError" class="alert alert-danger mt-2 py-2 small">
                                {{ variantError }}
                            </div>
                            <div class="mt-3 d-flex gap-2">
                                <button class="btn btn-primary btn-sm" @click="saveVariant" :disabled="savingVariant">
                                    <span v-if="savingVariant" class="spinner-border spinner-border-sm me-1"></span>
                                    {{ savingVariant ? 'Đang lưu...' : (editingVariant ? 'Cập nhật' : 'Thêm biến thể')
                                    }}
                                </button>
                                <button v-if="editingVariant" class="btn btn-secondary btn-sm"
                                    @click="cancelVariantEdit">Hủy</button>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import api from '../../api/axios'
import { productApi } from '../../api/productApi'

const laptops = ref([])
const brands = ref([])
const categories = ref([])
const variants = ref([])
const optionTypes = ref([])

const loading = ref(false)
const loadingVariants = ref(false)
const savingLaptop = ref(false)
const thumbnailFile = ref(null)
const thumbnailPreview = ref('')
const laptopUrlInput = ref('')
const savingVariant = ref(false)

const keyword = ref('')
const filterBrand = ref('')
const filterCategory = ref('')
const currentPage = ref(0)
const totalPages = ref(0)
const totalElements = ref(0)

const showLaptopForm = ref(false)
const showVariants = ref(false)

const editingLaptop = ref(null)
const editingVariant = ref(null)
const selectedLaptop = ref(null)

const laptopError = ref('')
const variantError = ref('')
const salePriceError = ref('')
const discountPercent = ref('')

const defaultLaptopForm = () => ({
    name: '', slug: '', brandId: null, categoryId: null,
    panelType: '', os: '', weight: null,
    isTouchscreen: false, thumbnail: '', description: ''
})

const defaultVariantForm = () => ({
    sku: '', price: null, salePrice: null, stock: 0, selectedOptions: {}
})

const laptopForm = ref(defaultLaptopForm())
const variantForm = ref(defaultVariantForm())

onMounted(async () => {
    await Promise.all([fetchLaptops(), fetchBrands(), fetchCategories(), fetchOptionTypes()])
})

async function fetchLaptops() {
    loading.value = true
    try {
        const params = { page: currentPage.value, size: 10 }
        if (keyword.value) params.keyword = keyword.value
        if (filterBrand.value) params.brandId = filterBrand.value
        if (filterCategory.value) params.categoryId = filterCategory.value
        const res = await productApi.getLaptops(params)
        const data = res.data.data
        laptops.value = data.content || []
        totalPages.value = data.totalPages || 0
        totalElements.value = data.totalElements || 0
    } catch (e) { console.error(e) }
    finally { loading.value = false }
}

async function fetchBrands() {
    const res = await api.get('/brands')
    brands.value = res.data.data || []
}

async function fetchCategories() {
    const res = await api.get('/categories')
    categories.value = res.data.data || []
}

async function fetchOptionTypes() {
    try {
        const res = await api.get('/laptops/option-types')
        optionTypes.value = res.data.data || []
    } catch (e) { console.error(e) }
}

async function fetchVariants(laptopId) {
    loadingVariants.value = true
    try {
        const res = await api.get('/laptops/' + laptopId + '/variants')
        variants.value = res.data.data || []
    } catch (e) { console.error(e) }
    finally { loadingVariants.value = false }
}

// ========== LAPTOP ==========
function openLaptopForm(laptop = null) {
    editingLaptop.value = laptop
    if (laptop) {
        // Tìm brandId và categoryId từ danh sách
        const brand = brands.value.find(b => b.name === laptop.brandName)
        const category = categories.value.find(c => c.name === laptop.categoryName)
        laptopForm.value = {
            name: laptop.name,
            slug: laptop.slug,
            brandId: brand?.id || null,
            categoryId: category?.id || null,
            panelType: laptop.panelType || '',
            os: laptop.os || '',
            weight: laptop.weight || null,
            isTouchscreen: laptop.isTouchscreen || false,
            thumbnail: laptop.thumbnail || '',
            description: laptop.description || ''
        }
    } else {
        laptopForm.value = defaultLaptopForm()
    }
    thumbnailFile.value = null
    thumbnailPreview.value = laptop?.thumbnail || ''
    laptopUrlInput.value = laptop?.thumbnail?.startsWith('http') ? laptop.thumbnail : ''
    laptopError.value = ''
    showLaptopForm.value = true
}

async function saveLaptop() {
    if (!laptopForm.value.name) {
        laptopError.value = 'Vui lòng nhập tên laptop'
        return
    }
    if (!laptopForm.value.brandId || !laptopForm.value.categoryId) {
        laptopError.value = 'Vui lòng chọn thương hiệu và danh mục'
        return
    }
    savingLaptop.value = true
    laptopError.value = ''
    try {
        // Nếu chọn file từ máy thì chưa upload (chờ tích hợp Cloudinary)
        if (thumbnailFile.value) {
            laptopForm.value.thumbnail = ''
        }
        // Nếu nhập URL thì đã set qua onUrlInput

        if (editingLaptop.value) {
            await api.put('/laptops/' + editingLaptop.value.id, laptopForm.value)
        } else {
            await api.post('/laptops', laptopForm.value)
        }
        showLaptopForm.value = false
        thumbnailFile.value = null
        await fetchLaptops()
    } catch (e) {
        const msg = e.response?.data?.message || ''
        if (msg.includes('đã tồn tại') || msg.includes('duplicate') || msg.includes('Duplicate')) {
            laptopError.value = 'Laptop này đã tồn tại trong hệ thống!'
        } else {
            laptopError.value = msg || 'Có lỗi xảy ra'
        }
    } finally { savingLaptop.value = false }
}

function toBase64(file) {
    return new Promise((resolve, reject) => {
        const reader = new FileReader()
        reader.onload = () => resolve(reader.result)
        reader.onerror = reject
        reader.readAsDataURL(file)
    })
}

async function deleteLaptop(laptop) {
    if (!confirm('Xóa laptop ' + laptop.name + '?')) return
    try {
        await api.delete('/laptops/' + laptop.id)
        await fetchLaptops()
    } catch (e) {
        alert(e.response?.data?.message || 'Lỗi xóa sản phẩm')
    }
}

// ========== VARIANTS ==========
function openVariants(laptop) {
    selectedLaptop.value = laptop
    editingVariant.value = null
    variantForm.value = defaultVariantForm()
    variantError.value = ''
    showVariants.value = true
    fetchVariants(laptop.id)
}

function openVariantForm(variant) {
    editingVariant.value = variant

    // Map options hiện có vào selectedOptions: { optionTypeId: optionValueId }
    const selectedOptions = {}
    if (variant.options) {
        variant.options.forEach(opt => {
            const ot = optionTypes.value.find(t => t.name === opt.type)
            if (ot) selectedOptions[ot.id] = opt.id
        })
    }

    variantForm.value = {
        sku: variant.sku, price: variant.price,
        salePrice: variant.salePrice || null, stock: variant.stock,
        selectedOptions
    }

    // Tính % giảm nếu có salePrice
    if (variant.salePrice && variant.price) {
        discountPercent.value = Math.round((1 - variant.salePrice / variant.price) * 100)
    } else {
        discountPercent.value = ''
    }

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

// Map giá trị dài → ngắn cho SKU
function shortenOptionValue(typeName, value) {
    if (!value) return ''
    const v = value.trim()

    if (typeName === 'CPU') {
        // "Intel Core i7-13700H" → "I7-13700H"
        // "AMD Ryzen 7 7745HX"  → "R7-7745HX"
        const intelMatch = v.match(/Intel Core (i\d)[- ](\S+)/i)
        if (intelMatch) return `${intelMatch[1].toUpperCase()}-${intelMatch[2].toUpperCase()}`
        const amdMatch = v.match(/AMD Ryzen (\d) (\S+)/i)
        if (amdMatch) return `R${amdMatch[1]}-${amdMatch[2].toUpperCase()}`
        return v.replace(/[^A-Z0-9]/gi, '').toUpperCase().slice(0, 10)
    }

    if (typeName === 'RAM') {
        // "16GB" → "16GB"
        return v.replace(/\s/g, '').toUpperCase()
    }

    if (typeName === 'Storage') {
        // "256GB SSD" → "256"  "1TB SSD" → "1TB"
        const match = v.match(/(\d+)(GB|TB)/i)
        if (match) return `${match[1]}${match[2].toUpperCase()}`
        return v.replace(/[^A-Z0-9]/gi, '').toUpperCase().slice(0, 6)
    }

    if (typeName === 'Screen Size') {
        // "15.6 inch" → "156"
        return v.replace('.', '').replace(/[^0-9]/g, '')
    }

    if (typeName === 'Color') {
        // "Black" → "BLACK"
        return v.toUpperCase().slice(0, 5)
    }

    // Mặc định: bỏ ký tự đặc biệt, giữ tối đa 6 ký tự
    return v.replace(/[^A-Z0-9]/gi, '').toUpperCase().slice(0, 6)
}

// Tự gen SKU từ tên laptop + options đã chọn
function autoGenSku() {

    // Rút gọn tên laptop: "Dell XPS 15 9530" → "DELL-XPS15"
    const nameParts = selectedLaptop.value?.name?.split(' ') || []
    const laptopPart = nameParts.slice(0, 3)
        .map(p => p.toUpperCase()
            .normalize('NFD').replace(/[̀-ͯ]/g, '')
            .replace(/[^A-Z0-9]/g, ''))
        .filter(Boolean)
        .join('-')
        .slice(0, 12) || 'LAPTOP'

    const optionPart = optionTypes.value
        .map(ot => {
            const selectedId = variantForm.value.selectedOptions[ot.id]
            if (!selectedId) return null
            const ov = ot.values.find(v => v.id === selectedId)
            return shortenOptionValue(ot.name, ov?.value)
        })
        .filter(Boolean)
        .join('-')

    variantForm.value.sku = optionPart
        ? `${laptopPart}-${optionPart}`
        : laptopPart
}

function applyDiscount() {
    salePriceError.value = ''
    if (!discountPercent.value) {
        variantForm.value.salePrice = null
        return
    }
    if (!Number.isInteger(discountPercent.value) || discountPercent.value <= 0 || discountPercent.value >= 100) {
        salePriceError.value = 'Phần trăm giảm phải là số nguyên từ 1 đến 99'
        variantForm.value.salePrice = null
        return
    }
    if (!variantForm.value.price) {
        salePriceError.value = 'Vui lòng nhập giá gốc trước'
        return
    }
    variantForm.value.salePrice = Math.round(variantForm.value.price * (1 - discountPercent.value / 100))
}

function onSalePriceInput() {
    salePriceError.value = ''
    discountPercent.value = ''
    if (!variantForm.value.salePrice) return
    if (!Number.isInteger(variantForm.value.salePrice) || variantForm.value.salePrice <= 0) {
        salePriceError.value = 'Giá khuyến mãi phải là số nguyên dương'
        return
    }
    if (variantForm.value.price && variantForm.value.salePrice >= variantForm.value.price) {
        salePriceError.value = 'Giá khuyến mãi phải thấp hơn giá gốc'
    } else if (variantForm.value.price) {
        discountPercent.value = Math.round((1 - variantForm.value.salePrice / variantForm.value.price) * 100)
    }
}

function validateSalePrice() { }

function onPriceInput() {
    discountPercent.value = ''
    variantForm.value.salePrice = null
    salePriceError.value = ''
}

// Watcher tự gen SKU khi chọn option
watch(() => ({ ...variantForm.value.selectedOptions }), autoGenSku, { deep: true })

async function saveVariant() {
    if (!variantForm.value.sku || !variantForm.value.price) {
        variantError.value = 'Vui lòng nhập SKU và giá'
        return
    }
    if (salePriceError.value) {
        variantError.value = salePriceError.value
        return
    }
    // Bắt buộc chọn đủ tất cả option types
    const selectedIds = Object.values(variantForm.value.selectedOptions).filter(Boolean)
    if (selectedIds.length < optionTypes.value.length) {
        const missing = optionTypes.value
            .filter(ot => !variantForm.value.selectedOptions[ot.id])
            .map(ot => ot.displayName)
            .join(', ')
        variantError.value = `Vui lòng chọn đủ cấu hình: ${missing}`
        return
    }
    savingVariant.value = true
    variantError.value = ''
    try {
        const optionValueIds = selectedIds

        const payload = {
            sku: variantForm.value.sku,
            price: variantForm.value.price,
            salePrice: variantForm.value.salePrice || null,
            stock: variantForm.value.stock,
            optionValueIds: optionValueIds
        }

        if (editingVariant.value) {
            await api.put('/laptops/variants/' + editingVariant.value.id, payload)
        } else {
            await api.post('/laptops/' + selectedLaptop.value.id + '/variants', payload)
        }

        editingVariant.value = null
        variantForm.value = defaultVariantForm()
        discountPercent.value = ''
        salePriceError.value = ''
        await fetchVariants(selectedLaptop.value.id)
        await fetchLaptops()
    } catch (e) {
        variantError.value = e.response?.data?.message || 'Có lỗi xảy ra'
    } finally { savingVariant.value = false }
}

async function updateStock(variant) {
    try {
        await api.patch('/laptops/variants/' + variant.id + '/stock?stock=' + variant.stock)
    } catch (e) {
        alert('Lỗi cập nhật tồn kho')
    }
}

async function deleteVariant(variant) {
    if (!confirm('Xóa biến thể ' + variant.sku + '?')) return
    try {
        await api.delete('/laptops/variants/' + variant.id)
        await fetchVariants(selectedLaptop.value.id)
        await fetchLaptops()
    } catch (e) {
        alert(e.response?.data?.message || 'Lỗi xóa biến thể')
    }
}

// ========== HELPERS ==========
function goToPage(page) {
    if (page < 0 || page >= totalPages.value) return
    currentPage.value = page
    fetchLaptops()
}

function onThumbnailFileChange(e) {
    const file = e.target.files[0]
    if (!file) return
    thumbnailFile.value = file
    laptopUrlInput.value = ''
    // Chỉ dùng base64 để preview, không lưu vào form
    const reader = new FileReader()
    reader.onload = () => { thumbnailPreview.value = reader.result }
    reader.readAsDataURL(file)
}

function onUrlInput() {
    thumbnailFile.value = null
    thumbnailPreview.value = laptopUrlInput.value
    laptopForm.value.thumbnail = laptopUrlInput.value
}

function autoSlug() {
    laptopForm.value.slug = laptopForm.value.name.toLowerCase()
        .normalize('NFD').replace(/[\u0300-\u036f]/g, '')
        .replace(/đ/g, 'd').replace(/[^a-z0-9\s-]/g, '')
        .trim().replace(/\s+/g, '-')
}

function formatPrice(p) {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p)
}
</script>