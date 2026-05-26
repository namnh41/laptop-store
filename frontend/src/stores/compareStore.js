// src/stores/compareStore.js
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

const MAX = 3
const LS_KEY = 'compare_slugs'

export const useCompareStore = defineStore('compare', () => {
    const slugs = ref(JSON.parse(localStorage.getItem(LS_KEY) || '[]'))

    const count = computed(() => slugs.value.length)
    const isFull = computed(() => slugs.value.length >= MAX)

    function isInCompare(slug) {
        return slugs.value.includes(slug)
    }

    function toggle(slug) {
        const idx = slugs.value.indexOf(slug)
        if (idx >= 0) {
            slugs.value.splice(idx, 1)
        } else if (slugs.value.length < MAX) {
            slugs.value.push(slug)
        }
        _save()
    }

    function remove(slug) {
        slugs.value = slugs.value.filter(s => s !== slug)
        _save()
    }

    function clear() {
        slugs.value = []
        _save()
    }

    function _save() {
        localStorage.setItem(LS_KEY, JSON.stringify(slugs.value))
    }

    return { slugs, count, isFull, isInCompare, toggle, remove, clear }
})
