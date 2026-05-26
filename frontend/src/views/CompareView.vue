<!-- src/views/CompareView.vue -->
<template>
    <div class="container py-4">
        <div class="d-flex justify-content-between align-items-center mb-4">
            <h4 class="fw-bold mb-0">So sánh sản phẩm</h4>
            <button v-if="compareStore.count > 0" class="btn btn-outline-secondary btn-sm"
                @click="compareStore.clear">Xóa tất cả</button>
        </div>

        <!-- Empty state -->
        <div v-if="compareStore.count === 0" class="text-center py-5">
            <div class="fs-1">⚖️</div>
            <h5 class="mt-2">Chưa có sản phẩm nào để so sánh</h5>
            <p class="text-muted">Vào danh sách sản phẩm và nhấn "So sánh" để thêm sản phẩm</p>
            <RouterLink to="/laptops" class="btn btn-primary">Xem laptop</RouterLink>
        </div>

        <!-- Need at least 2 -->
        <div v-else-if="compareStore.count < 2" class="alert alert-info">
            Vui lòng thêm ít nhất 2 sản phẩm để so sánh. Hiện có {{ compareStore.count }} sản phẩm.
            <RouterLink to="/laptops" class="ms-2 fw-bold">Thêm sản phẩm</RouterLink>
        </div>

        <!-- Comparison table -->
        <div v-else>
            <div v-if="loading" class="text-center py-5">
                <div class="spinner-border text-primary"></div>
            </div>
            <div v-else class="table-responsive">
                <table class="table table-bordered align-middle" style="min-width: 600px">
                    <colgroup>
                        <col style="width: 160px">
                        <col v-for="l in laptops" :key="l.id">
                    </colgroup>
                    <thead class="table-light">
                        <tr>
                            <th class="text-muted small text-uppercase">Sản phẩm</th>
                            <th v-for="l in laptops" :key="l.id" class="text-center">
                                <div class="position-relative">
                                    <button class="btn-close position-absolute top-0 end-0"
                                        style="font-size: 0.6rem"
                                        @click="compareStore.remove(l.slug)"></button>
                                    <img :src="l.thumbnail || '/placeholder.jpg'" :alt="l.name"
                                        class="rounded mb-2" style="width: 100px; height: 80px; object-fit: cover">
                                    <div class="fw-bold small">{{ l.name }}</div>
                                    <div class="text-danger fw-bold">{{ formatPrice(l.basePrice) }}</div>
                                    <RouterLink :to="`/laptops/${l.slug}`"
                                        class="btn btn-outline-primary btn-sm mt-1 w-100">
                                        Xem chi tiết
                                    </RouterLink>
                                </div>
                            </th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr v-for="row in specRows" :key="row.key">
                            <td class="text-muted small fw-bold bg-light">{{ row.label }}</td>
                            <td v-for="l in laptops" :key="l.id" class="text-center small">
                                <span v-if="getSpec(l, row.key)" v-html="getSpec(l, row.key)"></span>
                                <span v-else class="text-muted">—</span>
                            </td>
                        </tr>

                        <!-- Dynamic option types from variants -->
                        <tr v-for="optType in allOptionTypes" :key="optType">
                            <td class="text-muted small fw-bold bg-light">{{ optType }}</td>
                            <td v-for="l in laptops" :key="l.id" class="text-center small">
                                <div class="d-flex flex-wrap gap-1 justify-content-center">
                                    <span v-for="val in getOptionValues(l, optType)" :key="val"
                                        class="badge bg-secondary">{{ val }}</span>
                                </div>
                            </td>
                        </tr>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted, watch, computed } from 'vue'
import { useCompareStore } from '../stores/compareStore'
import { productApi } from '../api/productApi'

const compareStore = useCompareStore()
const laptops = ref([])
const loading = ref(false)

const specRows = [
    { key: 'brandName', label: 'Thương hiệu' },
    { key: 'categoryName', label: 'Danh mục' },
    { key: 'os', label: 'Hệ điều hành' },
    { key: 'panelType', label: 'Loại màn hình' },
    { key: 'isTouchscreen', label: 'Cảm ứng' },
    { key: 'weight', label: 'Trọng lượng' },
    { key: 'avgRating', label: 'Đánh giá' },
]

const allOptionTypes = computed(() => {
    const types = new Set()
    laptops.value.forEach(l => {
        l.variants?.forEach(v => {
            v.options?.forEach(o => types.add(o.type))
        })
    })
    return [...types]
})

function getSpec(laptop, key) {
    const v = laptop[key]
    if (v == null) return null
    if (key === 'isTouchscreen') return v ? '<span class="badge bg-success">Có</span>' : '<span class="badge bg-secondary">Không</span>'
    if (key === 'weight') return `${v} kg`
    if (key === 'avgRating') {
        if (!laptop.reviewCount) return null
        return `${Number(v).toFixed(1)} ⭐ (${laptop.reviewCount})`
    }
    return String(v)
}

function getOptionValues(laptop, optType) {
    const vals = new Set()
    laptop.variants?.forEach(v => {
        v.options?.forEach(o => {
            if (o.type === optType) vals.add(o.value)
        })
    })
    return [...vals]
}

function formatPrice(price) {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price)
}

async function loadLaptops() {
    if (compareStore.count === 0) { laptops.value = []; return }
    loading.value = true
    try {
        const results = await Promise.all(
            compareStore.slugs.map(slug => productApi.getLaptopBySlug(slug).then(r => r.data.data))
        )
        laptops.value = results
    } catch (e) {
        console.error(e)
    } finally {
        loading.value = false
    }
}

onMounted(loadLaptops)
watch(() => compareStore.slugs, loadLaptops, { deep: true })
</script>
