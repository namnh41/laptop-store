// src/api/productApi.js
import api from './axios'

export const productApi = {
    // Laptop
    getLaptops: (params) => api.get('/laptops', { params }),
    getLaptopBySlug: (slug) => api.get(`/laptops/${slug}`),

    // Brand & Category
    getBrands: () => api.get('/brands'),
    getCategories: () => api.get('/categories'),

    // Variants
    getVariants: (laptopId) => api.get(`/laptops/${laptopId}/variants`),
}

export const cartApi = {
    getCart: () => api.get('/cart'),
    addItem: (variantId, quantity) => api.post('/cart/items', { variantId, quantity }),
    updateItem: (variantId, quantity) => api.put(`/cart/items/${variantId}`, { quantity }),
    removeItem: (variantId) => api.delete(`/cart/items/${variantId}`),
    clearCart: () => api.delete('/cart'),
    mergeCart: () => api.post('/cart/merge'),
}

export const orderApi = {
    createOrder: (data) => api.post('/orders', data),
    getMyOrders: (page = 0) => api.get('/orders/my', { params: { page } }),
    getOrderByCode: (code) => api.get(`/orders/${code}`),
}