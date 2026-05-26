<!-- src/views/HomeView.vue -->
<template>
    <div>
        <!-- ===== 1. HERO CAROUSEL ===== -->
        <div id="heroCarousel" class="carousel slide" data-bs-ride="carousel" data-bs-interval="5000">
            <div class="carousel-indicators">
                <button type="button" data-bs-target="#heroCarousel" data-bs-slide-to="0" class="active"></button>
                <button type="button" data-bs-target="#heroCarousel" data-bs-slide-to="1"></button>
                <button type="button" data-bs-target="#heroCarousel" data-bs-slide-to="2"></button>
            </div>
            <div class="carousel-inner">
                <div class="carousel-item active">
                    <div class="hero-slide hero-slide-1">
                        <div class="container hero-content">
                            <div class="hero-badge">🎒 Mùa Khai Trường 2026</div>
                            <h1 class="hero-title">Giảm Giá Đến <span class="highlight">30%</span></h1>
                            <p class="hero-desc">Laptop học sinh, sinh viên — Cấu hình mạnh, giá cực tốt</p>
                            <div class="d-flex gap-3 flex-wrap">
                                <RouterLink to="/laptops" class="btn btn-primary btn-lg px-4">Mua ngay</RouterLink>
                                <RouterLink to="/laptops?categoryId=2" class="btn btn-outline-light btn-lg px-4">Khám phá</RouterLink>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="carousel-item">
                    <div class="hero-slide hero-slide-2">
                        <div class="container hero-content">
                            <div class="hero-badge">🎮 Gaming Zone</div>
                            <h1 class="hero-title">Chiến Không <span class="highlight-red">Giới Hạn</span></h1>
                            <p class="hero-desc">RTX 4060 · 165Hz · 32GB RAM — Sẵn sàng cho mọi trận đấu</p>
                            <div class="d-flex gap-3 flex-wrap">
                                <RouterLink to="/laptops?categoryId=1" class="btn btn-danger btn-lg px-4">Xem Gaming</RouterLink>
                                <RouterLink to="/laptops" class="btn btn-outline-light btn-lg px-4">Tất cả sản phẩm</RouterLink>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="carousel-item">
                    <div class="hero-slide hero-slide-3">
                        <div class="container hero-content">
                            <div class="hero-badge">💼 Doanh Nhân</div>
                            <h1 class="hero-title">Ultrabook <span class="highlight-gold">Đẳng Cấp</span></h1>
                            <p class="hero-desc">Mỏng nhẹ · Pin 20h · Màn hình OLED sắc nét tuyệt đối</p>
                            <div class="d-flex gap-3 flex-wrap">
                                <RouterLink to="/laptops?categoryId=5" class="btn btn-warning btn-lg px-4 text-dark">Xem ngay</RouterLink>
                                <RouterLink to="/laptops" class="btn btn-outline-light btn-lg px-4">Tất cả</RouterLink>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
            <button class="carousel-control-prev" type="button" data-bs-target="#heroCarousel" data-bs-slide="prev">
                <span class="carousel-control-prev-icon"></span>
            </button>
            <button class="carousel-control-next" type="button" data-bs-target="#heroCarousel" data-bs-slide="next">
                <span class="carousel-control-next-icon"></span>
            </button>
        </div>

        <!-- ===== 2. 4 CAM KẾT VÀNG ===== -->
        <section class="bg-white border-bottom py-4">
            <div class="container">
                <div class="row g-3 text-center">
                    <div v-for="c in commitments" :key="c.icon" class="col-6 col-md-3">
                        <div class="commitment-item">
                            <div class="commitment-icon">{{ c.icon }}</div>
                            <div class="fw-bold small mt-1">{{ c.title }}</div>
                            <div class="text-muted commitment-desc">{{ c.desc }}</div>
                        </div>
                    </div>
                </div>
            </div>
        </section>

        <!-- ===== 3. BỘ LỌC NHANH ===== -->
        <section class="py-5 bg-light">
            <div class="container">
                <h2 class="section-title text-center mb-4">Bạn cần laptop để làm gì?</h2>
                <div class="row g-3 justify-content-center mb-5">
                    <div v-for="need in needFilters" :key="need.label" class="col-6 col-md-4 col-lg-2">
                        <RouterLink :to="need.link" class="need-card text-decoration-none">
                            <div class="need-icon">{{ need.icon }}</div>
                            <div class="need-label">{{ need.label }}</div>
                        </RouterLink>
                    </div>
                </div>

                <h2 class="section-title text-center mb-4">Mức giá bạn mong muốn?</h2>
                <div class="d-flex gap-3 flex-wrap justify-content-center">
                    <RouterLink v-for="p in priceFilters" :key="p.label"
                        :to="p.link" class="btn btn-outline-primary px-4 py-2 price-btn">
                        {{ p.label }}
                    </RouterLink>
                </div>
            </div>
        </section>

        <!-- ===== 4. KHỐI SẢN PHẨM ===== -->
        <section class="py-5">
            <div class="container">
                <div class="d-flex justify-content-between align-items-center mb-4 flex-wrap gap-2">
                    <h2 class="section-title mb-0">Sản phẩm nổi bật</h2>
                    <div class="d-flex gap-2 align-items-center">
                        <div class="btn-group">
                            <button class="btn btn-sm"
                                :class="activeTab === 'featured' ? 'btn-primary' : 'btn-outline-primary'"
                                @click="activeTab = 'featured'">
                                ⭐ Nổi bật
                            </button>
                            <button class="btn btn-sm"
                                :class="activeTab === 'new' ? 'btn-primary' : 'btn-outline-primary'"
                                @click="activeTab = 'new'">
                                🆕 Mới nhất
                            </button>
                        </div>
                        <RouterLink to="/laptops" class="btn btn-sm btn-outline-secondary">Xem tất cả →</RouterLink>
                    </div>
                </div>

                <div v-if="loadingLaptops" class="text-center py-5">
                    <div class="spinner-border text-primary"></div>
                </div>
                <div v-else class="row g-4">
                    <div v-for="laptop in activeTab === 'featured' ? featuredLaptops : newLaptops"
                        :key="laptop.id" class="col-6 col-md-4 col-lg-3">
                        <LaptopCard :laptop="laptop" />
                    </div>
                </div>
            </div>
        </section>

        <!-- ===== 5. GAMING & MACBOOK SECTION ===== -->
        <section class="py-4 bg-light">
            <div class="container">
                <div class="row g-4">
                    <div class="col-md-6">
                        <RouterLink to="/laptops?categoryId=1" class="segment-card segment-gaming text-decoration-none d-block">
                            <div class="segment-overlay">
                                <div class="segment-label">🎮 Góc Gaming</div>
                                <div class="segment-sub">RTX series · High refresh rate</div>
                                <div class="btn btn-danger btn-sm mt-2">Khám phá</div>
                            </div>
                        </RouterLink>
                    </div>
                    <div class="col-md-6">
                        <RouterLink to="/laptops?categoryId=5" class="segment-card segment-ultrabook text-decoration-none d-block">
                            <div class="segment-overlay">
                                <div class="segment-label">💎 Ultrabook</div>
                                <div class="segment-sub">Mỏng nhẹ · Pin trâu · Sang trọng</div>
                                <div class="btn btn-warning btn-sm mt-2 text-dark">Khám phá</div>
                            </div>
                        </RouterLink>
                    </div>
                </div>
            </div>
        </section>

        <!-- ===== 6. CHỌN THEO THƯƠNG HIỆU ===== -->
        <section class="py-5">
            <div class="container">
                <h2 class="section-title text-center mb-4">Chọn Laptop Theo Thương Hiệu</h2>
                <div v-if="loadingBrands" class="text-center py-3">
                    <div class="spinner-border text-primary spinner-border-sm"></div>
                </div>
                <div v-else class="brand-grid">
                    <RouterLink v-for="brand in brands" :key="brand.id"
                        :to="`/laptops?brandId=${brand.id}`"
                        class="brand-item text-decoration-none">
                        <div class="brand-logo">{{ brand.name.charAt(0) }}</div>
                        <div class="brand-name">{{ brand.name }}</div>
                    </RouterLink>
                </div>
            </div>
        </section>

        <!-- ===== 7. ĐÁNH GIÁ KHÁCH HÀNG ===== -->
        <section class="py-5 bg-light">
            <div class="container">
                <h2 class="section-title text-center mb-5">Khách Hàng Nói Gì?</h2>
                <div class="row g-4">
                    <div v-for="review in testimonials" :key="review.name" class="col-md-4">
                        <div class="testimonial-card">
                            <div class="stars mb-2">★★★★★</div>
                            <p class="testimonial-text">"{{ review.text }}"</p>
                            <div class="d-flex align-items-center gap-2 mt-3">
                                <div class="testimonial-avatar">{{ review.name.charAt(0) }}</div>
                                <div>
                                    <div class="fw-bold small">{{ review.name }}</div>
                                    <div class="text-muted" style="font-size:0.75rem">{{ review.product }}</div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </section>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { productApi } from '../api/productApi'
import LaptopCard from '../components/LaptopCard.vue'

const featuredLaptops = ref([])
const newLaptops = ref([])
const brands = ref([])
const loadingLaptops = ref(false)
const loadingBrands = ref(false)
const activeTab = ref('featured')

const commitments = [
    { icon: '✅', title: '100% Chính Hãng', desc: 'Cam kết hàng xịn, full box' },
    { icon: '🔄', title: 'Bảo hành 1 đổi 1', desc: 'Trong 30 ngày đầu tiên' },
    { icon: '⚡', title: 'Giao hỏa tốc 2h', desc: 'Nội thành Hà Nội & TP.HCM' },
    { icon: '💳', title: 'Trả góp 0%', desc: 'Qua thẻ tín dụng, ví điện tử' },
]

const needFilters = [
    { icon: '🎮', label: 'Chơi Game', link: '/laptops?categoryId=1' },
    { icon: '📚', label: 'Học tập', link: '/laptops?categoryId=2' },
    { icon: '🎨', label: 'Đồ hoạ', link: '/laptops?categoryId=3' },
    { icon: '💼', label: 'Văn phòng', link: '/laptops?categoryId=4' },
    { icon: '🪶', label: 'Mỏng nhẹ', link: '/laptops?categoryId=5' },
    { icon: '💰', label: 'Giá tốt', link: '/laptops?maxPrice=15000000' },
]

const priceFilters = [
    { label: 'Dưới 15 triệu', link: '/laptops?maxPrice=15000000' },
    { label: '15 – 25 triệu', link: '/laptops?minPrice=15000000&maxPrice=25000000' },
    { label: '25 – 40 triệu', link: '/laptops?minPrice=25000000&maxPrice=40000000' },
    { label: 'Trên 40 triệu', link: '/laptops?minPrice=40000000' },
]

const testimonials = [
    {
        name: 'Nguyễn Minh Tuấn',
        product: 'ASUS ROG Strix G16',
        text: 'Máy chạy mượt, màn đẹp, giao hàng nhanh. Mua ở đây yên tâm hơn nhiều so với mấy chỗ khác. Sẽ giới thiệu cho bạn bè.',
    },
    {
        name: 'Trần Thị Lan Anh',
        product: 'MacBook Air M3',
        text: 'Đặt hàng buổi sáng, trưa đã có máy. Nhân viên tư vấn nhiệt tình, máy đúng như mô tả. Cực kỳ hài lòng!',
    },
    {
        name: 'Phạm Đức Hùng',
        product: 'Dell XPS 15',
        text: 'Giá tốt hơn chính hãng 2 triệu, máy mới 100%, có hoá đơn đầy đủ. Bảo hành cũng ổn, đã dùng 6 tháng chưa có vấn đề gì.',
    },
]

onMounted(async () => {
    await Promise.all([fetchLaptops(), fetchBrands()])
})

async function fetchLaptops() {
    loadingLaptops.value = true
    try {
        const [r1, r2] = await Promise.all([
            productApi.getLaptops({ size: 8, page: 0 }),
            productApi.getLaptops({ size: 8, page: 0, sort: 'createdAt', direction: 'desc' }),
        ])
        featuredLaptops.value = r1.data.data.content || []
        newLaptops.value = r2.data.data.content || []
    } catch (e) {
        console.error(e)
    } finally {
        loadingLaptops.value = false
    }
}

async function fetchBrands() {
    loadingBrands.value = true
    try {
        const res = await productApi.getBrands()
        brands.value = res.data.data || []
    } catch (e) {
        console.error(e)
    } finally {
        loadingBrands.value = false
    }
}
</script>

<style scoped>
/* ===== HERO ===== */
.hero-slide {
    min-height: 480px;
    display: flex;
    align-items: center;
}
.hero-slide-1 { background: linear-gradient(135deg, #1a237e 0%, #7b1fa2 100%); }
.hero-slide-2 { background: linear-gradient(135deg, #0d1117 0%, #b71c1c 100%); }
.hero-slide-3 { background: linear-gradient(135deg, #1b2838 0%, #37474f 100%); }

.hero-content {
    color: #fff;
    padding: 60px 20px;
}
.hero-badge {
    display: inline-block;
    background: rgba(255,255,255,0.15);
    backdrop-filter: blur(4px);
    border: 1px solid rgba(255,255,255,0.3);
    padding: 6px 16px;
    border-radius: 999px;
    font-size: 0.9rem;
    font-weight: 600;
    margin-bottom: 20px;
}
.hero-title {
    font-size: clamp(2rem, 5vw, 3.5rem);
    font-weight: 800;
    line-height: 1.15;
    margin-bottom: 16px;
}
.hero-desc {
    font-size: 1.1rem;
    opacity: 0.85;
    margin-bottom: 28px;
    max-width: 520px;
}
.highlight      { color: #ffd600; }
.highlight-red  { color: #ff5252; }
.highlight-gold { color: #ffd600; }

/* ===== CAM KẾT ===== */
.commitment-item { padding: 8px 4px; }
.commitment-icon { font-size: 2rem; }
.commitment-desc { font-size: 0.72rem; margin-top: 2px; }

/* ===== SECTION TITLE ===== */
.section-title {
    font-size: 1.6rem;
    font-weight: 800;
    position: relative;
    display: inline-block;
}
.section-title::after {
    content: '';
    display: block;
    width: 48px;
    height: 4px;
    background: #0d6efd;
    border-radius: 2px;
    margin-top: 6px;
}
.text-center .section-title::after { margin: 6px auto 0; }

/* ===== BỘ LỌC NHANH ===== */
.need-card {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    background: #fff;
    border-radius: 16px;
    padding: 20px 8px;
    box-shadow: 0 2px 12px rgba(0,0,0,0.06);
    transition: transform 0.2s, box-shadow 0.2s;
    cursor: pointer;
    color: #212529;
}
.need-card:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 24px rgba(13,110,253,0.15);
    color: #0d6efd;
}
.need-icon { font-size: 2.2rem; margin-bottom: 8px; }
.need-label { font-size: 0.85rem; font-weight: 700; text-align: center; }

.price-btn {
    border-radius: 999px;
    font-weight: 600;
    transition: all 0.2s;
}
.price-btn:hover { background: #0d6efd; color: #fff; }

/* ===== SEGMENT CARDS ===== */
.segment-card {
    border-radius: 16px;
    min-height: 200px;
    position: relative;
    overflow: hidden;
    display: flex;
    align-items: flex-end;
}
.segment-gaming  { background: linear-gradient(135deg, #0d0d0d 0%, #b71c1c 100%); }
.segment-ultrabook { background: linear-gradient(135deg, #263238 0%, #546e7a 100%); }
.segment-overlay {
    padding: 24px;
    color: #fff;
    width: 100%;
}
.segment-label { font-size: 1.4rem; font-weight: 800; }
.segment-sub { font-size: 0.85rem; opacity: 0.8; margin-top: 4px; }

/* ===== BRAND ===== */
.brand-grid {
    display: flex;
    flex-wrap: wrap;
    gap: 16px;
    justify-content: center;
}
.brand-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 8px;
    padding: 16px 24px;
    background: #fff;
    border-radius: 12px;
    border: 2px solid #e9ecef;
    transition: all 0.2s;
    min-width: 100px;
    color: #212529;
}
.brand-item:hover {
    border-color: #0d6efd;
    transform: translateY(-2px);
    box-shadow: 0 4px 16px rgba(13,110,253,0.15);
    color: #0d6efd;
}
.brand-logo {
    width: 48px;
    height: 48px;
    border-radius: 50%;
    background: #0d6efd;
    color: #fff;
    font-size: 1.4rem;
    font-weight: 800;
    display: flex;
    align-items: center;
    justify-content: center;
}
.brand-name { font-size: 0.85rem; font-weight: 700; }

/* ===== TESTIMONIALS ===== */
.testimonial-card {
    background: #fff;
    border-radius: 16px;
    padding: 24px;
    box-shadow: 0 2px 16px rgba(0,0,0,0.07);
    height: 100%;
}
.stars { color: #ffc107; font-size: 1.1rem; letter-spacing: 2px; }
.testimonial-text { color: #444; font-size: 0.92rem; line-height: 1.6; font-style: italic; }
.testimonial-avatar {
    width: 40px; height: 40px;
    border-radius: 50%;
    background: #0d6efd;
    color: #fff;
    font-size: 1rem;
    font-weight: 700;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
}
</style>
