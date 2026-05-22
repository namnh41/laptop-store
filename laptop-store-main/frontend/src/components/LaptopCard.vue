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
            </div>
        </div>
    </div>
</template>

<script setup>
defineProps({
    laptop: {
        type: Object,
        required: true
    }
})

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