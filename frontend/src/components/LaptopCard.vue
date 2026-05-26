<!-- src/components/LaptopCard.vue -->
<template>
    <div class="card h-100 shadow-sm border-0 laptop-card">
        <RouterLink :to="`/laptops/${laptop.slug}`" class="text-decoration-none">
            <img :src="laptop.thumbnail || '/placeholder.jpg'" :alt="laptop.name" class="card-img-top"
                style="height: 200px; object-fit: cover;">
        </RouterLink>

        <div class="card-body d-flex flex-column">
            <!-- Brand badge -->
            <span class="badge bg-secondary mb-2" style="width: fit-content">
                {{ laptop.brandName }}
            </span>

            <!-- Tên laptop -->
            <RouterLink :to="`/laptops/${laptop.slug}`" class="text-decoration-none text-dark">
                <h6 class="card-title fw-bold">{{ laptop.name }}</h6>
            </RouterLink>

            <!-- Giá -->
            <div class="mt-auto">
                <p class="text-muted small mb-1">Giá từ</p>
                <span class="text-danger fw-bold fs-5">
                    {{ formatPrice(laptop.basePrice) }}
                </span>
                <RouterLink :to="`/laptops/${laptop.slug}`" class="btn btn-outline-primary btn-sm w-100 mt-2">
                    Xem chi tiết
                </RouterLink>
                <button class="btn btn-sm w-100 mt-1"
                    :class="inCompare ? 'btn-warning' : 'btn-outline-secondary'"
                    :disabled="!inCompare && compareStore.isFull"
                    @click.prevent="compareStore.toggle(laptop.slug)">
                    {{ inCompare ? '✓ Đang so sánh' : (compareStore.isFull ? 'Đã đủ 3 SP' : '⚖️ So sánh') }}
                </button>
            </div>
        </div>
    </div>
</template>

<script setup>
import { computed } from 'vue'
import { useCompareStore } from '../stores/compareStore'

const compareStore = useCompareStore()

const props = defineProps({
    laptop: {
        type: Object,
        required: true
    }
})

const inCompare = computed(() => compareStore.isInCompare(props.laptop.slug))

function formatPrice(price) {
    return new Intl.NumberFormat('vi-VN', {
        style: 'currency',
        currency: 'VND'
    }).format(price)
}
</script>

<style scoped>
.laptop-card {
    transition: transform 0.2s, box-shadow 0.2s;
}

.laptop-card:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12) !important;
}
</style>