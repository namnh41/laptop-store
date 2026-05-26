<!-- src/components/CompareBar.vue -->
<template>
    <Transition name="slide-up">
        <div v-if="compareStore.count > 0"
            class="position-fixed bottom-0 start-0 end-0 bg-white border-top shadow-lg py-2 px-3"
            style="z-index: 1050">
            <div class="container d-flex align-items-center justify-content-between flex-wrap gap-2">
                <div class="d-flex align-items-center gap-3 flex-wrap">
                    <span class="fw-bold text-primary small">So sánh ({{ compareStore.count }}/3)</span>
                    <div class="d-flex gap-2">
                        <div v-for="slug in compareStore.slugs" :key="slug"
                            class="d-flex align-items-center gap-1 bg-light rounded px-2 py-1">
                            <span class="small text-truncate" style="max-width: 140px">{{ slug }}</span>
                            <button class="btn btn-sm p-0 text-muted" @click="compareStore.remove(slug)"
                                style="line-height: 1; font-size: 14px">&times;</button>
                        </div>
                        <!-- Empty slots -->
                        <div v-for="i in (3 - compareStore.count)" :key="'empty-' + i"
                            class="d-flex align-items-center justify-content-center bg-light border border-dashed rounded px-3 py-1"
                            style="min-width: 100px; border-style: dashed !important">
                            <span class="text-muted small">Chọn sản phẩm</span>
                        </div>
                    </div>
                </div>
                <div class="d-flex gap-2">
                    <RouterLink to="/compare" class="btn btn-primary btn-sm fw-bold"
                        :class="{ disabled: compareStore.count < 2 }">
                        So sánh ngay
                    </RouterLink>
                    <button class="btn btn-outline-secondary btn-sm" @click="compareStore.clear">Xóa tất cả</button>
                </div>
            </div>
        </div>
    </Transition>
</template>

<script setup>
import { useCompareStore } from '../stores/compareStore'
const compareStore = useCompareStore()
</script>

<style scoped>
.slide-up-enter-active, .slide-up-leave-active {
    transition: transform 0.25s ease;
}
.slide-up-enter-from, .slide-up-leave-to {
    transform: translateY(100%);
}
</style>
