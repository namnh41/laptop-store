<!-- src/App.vue -->
<template>
  <div>
    <Navbar />
    <main>
      <RouterView />
    </main>
    <Footer />
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useCartStore } from './stores/cartStore'
import Navbar from './components/Navbar.vue'
import Footer from './components/Footer.vue'

const cartStore = useCartStore()

// Load giỏ hàng khi app khởi động
onMounted(() => {
  cartStore.fetchCart()
})
</script>