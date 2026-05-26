<!-- src/views/LaptopListView.vue -->
<template>
    <div class="container py-4">
        <div class="row g-4">

            <!-- Sidebar lọc -->
            <div class="col-lg-3">
                <!-- Đổi thành -->
                <div class="card border-0 shadow-sm p-3 sticky-top"
                    style="top: 60px; z-index: 100; max-height: calc(100vh - 70px); overflow-y: auto;">
                    <h5 class="fw-bold mb-3">🔍 Bộ lọc</h5>

                    <!-- Lọc theo Brand -->
                    <div class="mb-4">
                        <h6 class="fw-bold text-muted small text-uppercase">Thương hiệu</h6>
                        <div v-for="brand in brands" :key="brand.id" class="form-check">
                            <input class="form-check-input" type="checkbox" :id="`brand-${brand.id}`" :value="brand.id"
                                v-model="filters.brandIds">
                            <label class="form-check-label" :for="`brand-${brand.id}`">
                                {{ brand.name }}
                            </label>
                        </div>
                    </div>

                    <!-- Lọc theo Category -->
                    <div class="mb-4">
                        <h6 class="fw-bold text-muted small text-uppercase">Danh mục</h6>
                        <div v-for="cat in categories" :key="cat.id" class="form-check">
                            <input class="form-check-input" type="radio" :id="`cat-${cat.id}`" :value="cat.id"
                                v-model="filters.categoryId">
                            <label class="form-check-label" :for="`cat-${cat.id}`">
                                {{ cat.name }}
                            </label>
                        </div>
                        <div class="form-check">
                            <input class="form-check-input" type="radio" id="cat-all" :value="null"
                                v-model="filters.categoryId">
                            <label class="form-check-label" for="cat-all">Tất cả</label>
                        </div>
                    </div>

                    <!-- Lọc theo Giá -->
                    <div class="mb-4">
                        <h6 class="fw-bold text-muted small text-uppercase">Khoảng giá</h6>
                        <div v-for="range in priceRanges" :key="range.label" class="form-check">
                            <input class="form-check-input" type="radio" :id="`price-${range.label}`" :value="range"
                                v-model="filters.priceRange">
                            <label class="form-check-label" :for="`price-${range.label}`">
                                {{ range.label }}
                            </label>
                        </div>
                        <div class="form-check">
                            <input class="form-check-input" type="radio" id="price-all" :value="null"
                                v-model="filters.priceRange">
                            <label class="form-check-label" for="price-all">Tất cả</label>
                        </div>
                    </div>

                    <!-- Nút reset -->
                    <button class="btn btn-outline-secondary btn-sm w-100" @click="resetFilters">
                        Xóa bộ lọc
                    </button>
                </div>
            </div>

            <!-- Danh sách laptop -->
            <div class="col-lg-9">

                <!-- Toolbar -->
                <div class="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
                    <p class="mb-0 text-muted">
                        Tìm thấy <strong>{{ totalElements }}</strong> sản phẩm
                        <span v-if="keyword">cho "<strong>{{ keyword }}</strong>"</span>
                    </p>
                    <select v-model="filters.sort" class="form-select form-select-sm" style="width: auto">
                        <option value="createdAt,desc">Mới nhất</option>
                        <option value="basePrice,asc">Giá thấp → cao</option>
                        <option value="basePrice,desc">Giá cao → thấp</option>
                        <option value="name,asc">Tên A → Z</option>
                    </select>
                </div>

                <!-- Loading -->
                <div v-if="loading" class="text-center py-5">
                    <div class="spinner-border text-primary"></div>
                    <p class="mt-2 text-muted">Đang tải...</p>
                </div>

                <!-- Không có kết quả -->
                <div v-else-if="laptops.length === 0" class="text-center py-5">
                    <div class="fs-1">😕</div>
                    <h5>Không tìm thấy sản phẩm</h5>
                    <p class="text-muted">Thử thay đổi bộ lọc hoặc từ khóa tìm kiếm</p>
                    <button class="btn btn-primary" @click="resetFilters">Xóa bộ lọc</button>
                </div>

                <!-- Grid laptop -->
                <div v-else>
                    <div class="row g-3">
                        <div v-for="laptop in laptops" :key="laptop.id" class="col-6 col-md-4">
                            <LaptopCard :laptop="laptop" />
                        </div>
                    </div>

                    <!-- Phân trang -->
                    <nav class="mt-4" v-if="totalPages > 1">
                        <ul class="pagination justify-content-center">
                            <li class="page-item" :class="{ disabled: currentPage === 0 }">
                                <button class="page-link" @click="goToPage(currentPage - 1)">«</button>
                            </li>
                            <li v-for="page in totalPages" :key="page" class="page-item"
                                :class="{ active: currentPage === page - 1 }">
                                <button class="page-link" @click="goToPage(page - 1)">{{ page }}</button>
                            </li>
                            <li class="page-item" :class="{ disabled: currentPage === totalPages - 1 }">
                                <button class="page-link" @click="goToPage(currentPage + 1)">»</button>
                            </li>
                        </ul>
                    </nav>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, watch, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { productApi } from '../api/productApi'
import LaptopCard from '../components/LaptopCard.vue'

const route = useRoute()

const laptops = ref([])
const brands = ref([])
const categories = ref([])
const loading = ref(false)
const currentPage = ref(0)
const totalPages = ref(0)
const totalElements = ref(0)

const keyword = computed(() => route.query.keyword || '')

const priceRanges = [
    { label: 'Dưới 10 triệu', min: 0, max: 10000000 },
    { label: '10 - 20 triệu', min: 10000000, max: 20000000 },
    { label: '20 - 30 triệu', min: 20000000, max: 30000000 },
    { label: '30 - 50 triệu', min: 30000000, max: 50000000 },
    { label: 'Trên 50 triệu', min: 50000000, max: null },
]

function priceRangeFromQuery(q) {
    if (!q.minPrice && !q.maxPrice) return null
    const min = q.minPrice ? Number(q.minPrice) : 0
    const max = q.maxPrice ? Number(q.maxPrice) : null
    return priceRanges.find(r => r.min === min && r.max === max)
        || { label: 'Tùy chỉnh', min, max }
}

const filters = ref({
    brandIds: route.query.brandId ? [Number(route.query.brandId)] : [],
    categoryId: route.query.categoryId ? Number(route.query.categoryId) : null,
    priceRange: priceRangeFromQuery(route.query),
    sort: 'createdAt,desc',
})

onMounted(async () => {
    await Promise.all([fetchBrands(), fetchCategories()])
    await fetchLaptops()
})

// Tự động fetch lại khi filter thay đổi
watch(filters, () => {
    currentPage.value = 0
    fetchLaptops()
}, { deep: true })

watch(() => route.query, () => {
    filters.value.categoryId = route.query.categoryId ? Number(route.query.categoryId) : null
    if (route.query.brandId) filters.value.brandIds = [Number(route.query.brandId)]
    else if (!route.query.brandId && filters.value.brandIds.length) filters.value.brandIds = []
    filters.value.priceRange = priceRangeFromQuery(route.query)
    fetchLaptops()
})

async function fetchLaptops() {
    loading.value = true
    try {
        const [sortField, sortDir] = filters.value.sort.split(',')
        const params = {
            page: currentPage.value,
            size: 12,
            sort: sortField,
            direction: sortDir,
            keyword: keyword.value || undefined,
        }

        // Lọc brand (lấy cái đầu tiên nếu chọn nhiều)
        if (filters.value.brandIds.length > 0) {
            params.brandId = filters.value.brandIds[0]
        }
        if (filters.value.categoryId) {
            params.categoryId = filters.value.categoryId
        }
        if (filters.value.priceRange) {
            params.minPrice = filters.value.priceRange.min
            params.maxPrice = filters.value.priceRange.max
        }

        const res = await productApi.getLaptops(params)
        const data = res.data.data
        laptops.value = data.content
        totalPages.value = data.totalPages
        totalElements.value = data.totalElements
    } catch (e) {
        console.error('Lỗi tải laptop:', e)
    } finally {
        loading.value = false
    }
}

async function fetchBrands() {
    const res = await productApi.getBrands()
    brands.value = res.data.data
}

async function fetchCategories() {
    const res = await productApi.getCategories()
    categories.value = res.data.data
}

function goToPage(page) {
    if (page < 0 || page >= totalPages.value) return
    currentPage.value = page
    fetchLaptops()
    window.scrollTo({ top: 0, behavior: 'smooth' })
}

function resetFilters() {
    filters.value = {
        brandIds: [],
        categoryId: null,
        priceRange: null,
        sort: 'createdAt,desc',
    }
}
</script>