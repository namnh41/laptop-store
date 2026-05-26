<!-- src/views/admin/AdminProducts.vue -->
<template>
    <div>
        <!-- Tabs -->
        <ul class="nav nav-tabs mb-3">
            <li class="nav-item">
                <button class="nav-link" :class="{ active: tab === 'products' }" @click="tab = 'products'">
                    💻 Sản phẩm
                    <span class="badge bg-secondary ms-1">{{ totalElements }}</span>
                </button>
            </li>
            <li class="nav-item">
                <button class="nav-link" :class="{ active: tab === 'variants' }" @click="tab = 'variants'">
                    ⚙️ Cấu hình
                </button>
            </li>
            <li class="nav-item">
                <button class="nav-link" :class="{ active: tab === 'serials' }" @click="switchToSerials">
                    🔖 Kho hàng
                </button>
            </li>
        </ul>

        <!-- ===== TAB SẢN PHẨM ===== -->
        <div v-if="tab === 'products'">
            <div class="card border-0 shadow-sm p-3 mb-3">
                <div class="d-flex gap-2 flex-wrap justify-content-between">
                    <div class="d-flex gap-2 flex-wrap">
                        <input v-model="keyword" class="form-control form-control-sm" style="width:220px"
                            placeholder="🔍 Tìm laptop..." @input="onSearch">
                        <select v-model="filterBrand" class="form-select form-select-sm" style="width:140px"
                            @change="fetchLaptops">
                            <option value="">Tất cả thương hiệu</option>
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
                                    <th>Cấu hình</th>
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
                                        <p class="fw-bold mb-0 small">{{ laptop.name }}</p>
                                        <small class="text-muted">{{ laptop.slug }}</small>
                                    </td>
                                    <td><span class="badge bg-secondary">{{ laptop.brandName }}</span></td>
                                    <td class="small">{{ laptop.categoryName }}</td>
                                    <td class="text-danger fw-bold small">{{ formatPrice(laptop.basePrice) }}</td>
                                    <td>
                                        <button class="btn btn-sm btn-outline-info" @click="openVariantsTab(laptop)">
                                            ⚙️ {{ laptop.variantCount || 0 }} cấu hình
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
                    <div class="p-3 border-top d-flex justify-content-between align-items-center">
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
        </div>

        <!-- ===== TAB CẤU HÌNH ===== -->
        <div v-if="tab === 'variants'">
            <div class="card border-0 shadow-sm p-3 mb-3">
                <div class="d-flex gap-2 align-items-center flex-wrap">
                    <select v-model="variantFilterLaptop" class="form-select form-select-sm" style="width:250px"
                        @change="onVariantLaptopChange">
                        <option value="">-- Chọn sản phẩm --</option>
                        <option v-for="l in allLaptops" :key="l.id" :value="l.id">{{ l.name }}</option>
                    </select>
                    <span v-if="selectedLaptop" class="text-muted small">
                        Giá từ: <strong class="text-danger">{{ formatPrice(selectedLaptop.basePrice) }}</strong>
                    </span>
                </div>
            </div>

            <div v-if="!variantFilterLaptop" class="text-center text-muted py-5">
                <div class="fs-1">⚙️</div>
                <div>Chọn sản phẩm để quản lý cấu hình</div>
            </div>

            <div v-else>
                <!-- Bảng variants -->
                <div class="card border-0 shadow-sm mb-3">
                    <div class="card-body p-0">
                        <div v-if="loadingVariants" class="text-center py-4">
                            <div class="spinner-border text-primary"></div>
                        </div>
                        <table v-else class="table table-hover align-middle mb-0">
                            <thead class="table-light">
                                <tr>
                                    <th>SKU</th>
                                    <th>Cấu hình</th>
                                    <th>Giá gốc</th>
                                    <th>Giá KM</th>
                                    <th>Tồn kho</th>
                                    <th>Thao tác</th>
                                </tr>
                            </thead>
                            <tbody>
                                <tr v-for="v in variants" :key="v.id"
                                    :class="editingVariant?.id === v.id ? 'table-primary' : ''">
                                    <td class="font-monospace small">{{ v.sku }}</td>
                                    <td class="small">{{ v.variantInfo }}</td>
                                    <td class="small">{{ formatPrice(v.price) }}</td>
                                    <td>
                                        <span v-if="v.salePrice" class="text-danger small fw-bold">
                                            {{ formatPrice(v.salePrice) }}
                                        </span>
                                        <span v-else class="text-muted">—</span>
                                    </td>
                                    <td>
                                        <button class="btn btn-sm"
                                            :class="v.stock > 0 ? 'btn-outline-success' : 'btn-outline-danger'"
                                            @click="openSerialsTab(v)" title="Xem kho hàng">
                                            🔖 {{ v.stock }}
                                        </button>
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
                                    <td colspan="6" class="text-center text-muted py-3">Chưa có cấu hình</td>
                                </tr>
                            </tbody>
                        </table>
                    </div>
                </div>

                <!-- Form thêm/sửa variant -->
                <div class="card shadow-sm" :class="editingVariant ? 'border-primary' : 'border-0'">
                    <div class="card-header bg-white fw-bold border-0 pt-3">
                        {{ editingVariant ? '✏️ Sửa: ' + editingVariant.sku : '➕ Thêm cấu hình mới' }}
                    </div>
                    <div class="card-body pt-2">
                        <div class="row g-3">
                            <div class="col-md-4">
                                <label class="form-label small fw-bold">SKU</label>
                                <input v-model="variantForm.sku" class="form-control form-control-sm bg-light" readonly>
                            </div>
                            <div class="col-md-4">
                                <label class="form-label small fw-bold">Giá gốc *</label>
                                <div class="input-group input-group-sm">
                                    <input v-model.number="variantForm.price" type="number" class="form-control"
                                        placeholder="35000000" @input="onPriceInput">
                                    <span class="input-group-text">₫</span>
                                </div>
                                <small v-if="variantForm.price" class="text-muted">
                                    = {{ formatPrice(variantForm.price) }}
                                </small>
                            </div>
                            <div class="col-md-4">
                                <label class="form-label small fw-bold">Giá khuyến mãi</label>
                                <div class="input-group input-group-sm mb-1">
                                    <input v-model.number="variantForm.salePrice" type="number" class="form-control"
                                        :class="salePriceError ? 'is-invalid' : ''" placeholder="Giá KM..."
                                        @input="onSalePriceInput">
                                    <span class="input-group-text">₫</span>
                                </div>
                                <small v-if="variantForm.salePrice" class="text-muted">
                                    = {{ formatPrice(variantForm.salePrice) }}
                                </small>
                                <div class="input-group input-group-sm">
                                    <input v-model.number="discountPercent" type="number" min="1" max="99"
                                        class="form-control" placeholder="Hoặc % giảm" @input="applyDiscount">
                                    <span class="input-group-text">%</span>
                                </div>
                                <div v-if="salePriceError" class="text-danger small mt-1">{{ salePriceError }}</div>
                            </div>
                            <div class="col-md-4">
                                <label class="form-label small fw-bold">Tồn kho</label>
                                <input :value="variantForm.stock" type="number"
                                    class="form-control form-control-sm bg-light" readonly>
                            </div>
                            <div class="col-12">
                                <label class="form-label small fw-bold">Cấu hình</label>
                                <div class="row g-2">
                                    <div v-for="ot in optionTypes" :key="ot.id" class="col-md-4 col-lg-3">
                                        <label class="form-label small text-muted mb-1">{{ ot.displayName }}</label>
                                        <select v-model="variantForm.selectedOptions[ot.id]"
                                            class="form-select form-select-sm">
                                            <option :value="null">-- Chọn --</option>
                                            <option v-for="ov in ot.values" :key="ov.id" :value="ov.id">
                                                {{ ov.value }}
                                            </option>
                                        </select>
                                    </div>
                                </div>
                            </div>
                        </div>
                        <div v-if="variantError" class="alert alert-danger mt-3 py-2 small">{{ variantError }}</div>
                        <div class="mt-3 d-flex gap-2">
                            <button class="btn btn-primary btn-sm" @click="saveVariant" :disabled="savingVariant">
                                <span v-if="savingVariant" class="spinner-border spinner-border-sm me-1"></span>
                                {{ savingVariant ? 'Đang lưu...' : (editingVariant ? 'Cập nhật' : 'Thêm cấu hình') }}
                            </button>
                            <button v-if="editingVariant" class="btn btn-secondary btn-sm"
                                @click="cancelVariantEdit">Hủy</button>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- ===== TAB KHO HÀNG ===== -->
        <div v-if="tab === 'serials'">
            <div class="card border-0 shadow-sm p-3 mb-3">
                <div class="d-flex gap-2 flex-wrap justify-content-between align-items-center">
                    <div class="d-flex gap-2 flex-wrap align-items-center">
                        <div class="input-group input-group-sm" style="width:230px">
                            <input v-model="sKeyword" class="form-control" placeholder="Tìm serial..."
                                @input="onSerialSearch">
                            <button class="btn btn-outline-primary" type="button" title="Quét mã QR / Barcode"
                                @click="showQrScanner = true">
                                <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                    stroke-width="2.2">
                                    <rect x="3" y="3" width="7" height="7" rx="1" />
                                    <rect x="14" y="3" width="7" height="7" rx="1" />
                                    <rect x="3" y="14" width="7" height="7" rx="1" />
                                    <path d="M14 14h2v2m2 0h2v-2m0 4v2h-2m-4 0h2" />
                                </svg>
                            </button>
                        </div>
                        <QrScannerModal v-if="showQrScanner" @scanned="onQrScanned" @close="showQrScanner = false" />
                        <select v-model="sFilterLaptop" class="form-select form-select-sm" style="width:200px"
                            @change="onSerialLaptopChange">
                            <option value="">Tất cả sản phẩm</option>
                            <option v-for="l in allLaptops" :key="l.id" :value="l.id">{{ l.name }}</option>
                        </select>
                        <select v-if="sFilterVariants.length > 0" v-model="sFilterVariant"
                            class="form-select form-select-sm" style="width:200px"
                            @change="fetchSerials(); fetchSerialStatCount()">
                            <option value="">Tất cả cấu hình</option>
                            <option v-for="v in sFilterVariants" :key="v.id" :value="v.id">
                                {{ v.variantInfo }} ({{ v.sku }})
                            </option>
                        </select>
                        <select v-model="sFilterStatus" class="form-select form-select-sm" style="width:150px"
                            @change="fetchSerials">
                            <option value="">Tất cả trạng thái</option>
                            <option v-for="s in serialStatuses" :key="s.value" :value="s.value">
                                {{ s.icon }} {{ s.label }}
                            </option>
                        </select>
                    </div>
                    <div class="d-flex gap-2">
                        <button v-if="selectedSerialIds.length > 0" class="btn btn-sm btn-outline-secondary"
                            @click="printQrForSelected">
                            🖨️ In QR ({{ selectedSerialIds.length }})
                        </button>
                        <button class="btn btn-sm btn-primary" @click="openImport">+ Nhập serial</button>
                    </div>
                </div>
            </div>

            <!-- Stat cards -->
            <div class="row g-2 mb-3">
                <div v-for="s in serialStatuses" :key="s.value" class="col">
                    <div class="card border-0 shadow-sm p-2 text-center" style="cursor:pointer"
                        :class="sFilterStatus === s.value ? 'border border-primary' : ''"
                        @click="sFilterStatus = sFilterStatus === s.value ? '' : s.value; fetchSerials()">
                        <div>{{ s.icon }}</div>
                        <div class="fw-bold">{{ sStatCount[s.value] || 0 }}</div>
                        <div class="small text-muted" style="font-size:0.7rem">{{ s.label }}</div>
                    </div>
                </div>
            </div>

            <!-- Bảng serial -->
            <div class="card border-0 shadow-sm">
                <div class="card-body p-0">
                    <div v-if="loadingSerials" class="text-center py-4">
                        <div class="spinner-border text-primary"></div>
                    </div>
                    <div v-else class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="table-light">
                                <tr>
                                    <th style="width:36px">
                                        <input type="checkbox" v-model="selectAllSerials" @change="onToggleSelectAll">
                                    </th>
                                    <th>Serial Number</th>
                                    <th style="width:52px">QR</th>
                                    <th>Sản phẩm</th>
                                    <th>Cấu hình</th>
                                    <th>Giá nhập</th>
                                    <th>Trạng thái</th>
                                    <th>Ngày nhập</th>
                                    <th>Ngày bán</th>
                                    <th>Thao tác</th>
                                </tr>
                            </thead>
                            <tbody>
                                <tr v-for="s in serials" :key="s.id">
                                    <td>
                                        <input type="checkbox" :checked="selectedSerialIds.includes(s.id)"
                                            @change="toggleSerialSelect(s.id)">
                                    </td>
                                    <td class="font-monospace fw-bold small">{{ s.serialNumber }}</td>
                                    <td>
                                        <button class="btn btn-sm btn-outline-secondary py-0 px-1"
                                            style="font-size:0.7rem" title="Xem QR" @click="openQrModal(s)">
                                            <svg width="14" height="14" viewBox="0 0 24 24" fill="none"
                                                stroke="currentColor" stroke-width="2">
                                                <rect x="3" y="3" width="7" height="7" rx="1" />
                                                <rect x="14" y="3" width="7" height="7" rx="1" />
                                                <rect x="3" y="14" width="7" height="7" rx="1" />
                                                <path d="M14 14h2v2m2 0h2v-2m0 4v2h-2m-4 0h2" />
                                            </svg>
                                        </button>
                                    </td>
                                    <td class="small">{{ s.laptopName }}</td>
                                    <td class="small text-muted">{{ s.variantSku }}</td>
                                    <td class="small">{{ formatPrice(s.importPrice) }}</td>
                                    <td>
                                        <span class="badge" :class="serialBadge(s.status)">
                                            {{ serialLabel(s.status) }}
                                        </span>
                                    </td>
                                    <td class="small text-muted">{{ formatDate(s.importedAt) }}</td>
                                    <td class="small text-muted">{{ s.soldAt ? formatDate(s.soldAt) : '—' }}</td>
                                    <td>
                                        <div class="d-flex gap-1">
                                            <button v-if="s.status !== 'SOLD'"
                                                class="btn btn-sm btn-outline-warning py-0 px-1"
                                                style="font-size:0.75rem" @click="openStatusModal(s)">Đổi</button>
                                            <button v-if="s.status !== 'SOLD'"
                                                class="btn btn-sm btn-outline-danger py-0 px-1"
                                                style="font-size:0.75rem" @click="deleteSerial(s)">Xóa</button>
                                        </div>
                                    </td>
                                </tr>
                                <tr v-if="serials.length === 0">
                                    <td colspan="10" class="text-center text-muted py-4">Chưa có serial nào</td>
                                </tr>
                            </tbody>
                        </table>
                    </div>
                    <div class="p-3 border-top d-flex justify-content-between align-items-center">
                        <small class="text-muted">Tổng {{ sTotal }} serial</small>
                        <nav v-if="sTotalPages > 1">
                            <ul class="pagination pagination-sm mb-0">
                                <li class="page-item" :class="{ disabled: sPage === 0 }">
                                    <button class="page-link" @click="goSerialPage(sPage - 1)">«</button>
                                </li>
                                <li v-for="p in sTotalPages" :key="p" class="page-item"
                                    :class="{ active: sPage === p - 1 }">
                                    <button class="page-link" @click="goSerialPage(p - 1)">{{ p }}</button>
                                </li>
                                <li class="page-item" :class="{ disabled: sPage === sTotalPages - 1 }">
                                    <button class="page-link" @click="goSerialPage(sPage + 1)">»</button>
                                </li>
                            </ul>
                        </nav>
                    </div>
                </div>
            </div>
        </div>

        <!-- ===== MODAL THÊM/SỬA LAPTOP ===== -->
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
                                <label class="form-label fw-bold">Slug (tự động)</label>
                                <input v-model="laptopForm.slug" class="form-control bg-light" readonly>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label fw-bold">Thương hiệu *</label>
                                <select v-model="laptopForm.brandId" class="form-select">
                                    <option :value="null">-- Chọn --</option>
                                    <option v-for="b in brands" :key="b.id" :value="b.id">{{ b.name }}</option>
                                </select>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label fw-bold">Danh mục *</label>
                                <select v-model="laptopForm.categoryId" class="form-select">
                                    <option :value="null">-- Chọn --</option>
                                    <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
                                </select>
                            </div>
                            <div class="col-12">
                                <label class="form-label fw-bold">Mô tả</label>
                                <textarea v-model="laptopForm.description" class="form-control" rows="3"></textarea>
                            </div>
                            <div class="col-12">
                                <label class="form-label fw-bold">Ảnh đại diện</label>
                                <div class="d-flex gap-3 align-items-start">
                                    <div class="flex-grow-1">
                                        <div class="mb-2">
                                            <label class="form-label small text-muted mb-1">Tải từ máy tính</label>
                                            <input type="file" accept="image/*" class="form-control form-control-sm"
                                                @change="onThumbnailFileChange">
                                            <small v-if="thumbnailFile" class="text-success">✓ {{ thumbnailFile.name
                                            }}</small>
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
                        </div>
                        <div v-if="laptopError" class="alert alert-danger mt-3 py-2 small">{{ laptopError }}</div>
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

        <!-- ===== MODAL NHẬP SERIAL ===== -->
        <div v-if="showImport" class="modal d-block" style="background:rgba(0,0,0,0.5)">
            <div class="modal-dialog modal-lg modal-dialog-centered">
                <div class="modal-content border-0">
                    <div class="modal-header">
                        <h5 class="modal-title fw-bold">Nhập serial number</h5>
                        <button class="btn-close" @click="showImport = false"></button>
                    </div>
                    <div class="modal-body">
                        <div class="row g-3">
                            <div class="col-md-6">
                                <label class="form-label fw-bold">Sản phẩm *</label>
                                <select v-model="importLaptopId" class="form-select" @change="onImportLaptopChange">
                                    <option value="">-- Chọn laptop --</option>
                                    <option v-for="l in allLaptops" :key="l.id" :value="l.id">{{ l.name }}</option>
                                </select>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label fw-bold">Cấu hình *</label>
                                <select v-model="importForm.variantId" class="form-select" @change="loadImportStock"
                                    :disabled="!importLaptopId">
                                    <option value="">-- Chọn cấu hình --</option>
                                    <option v-for="v in importVariants" :key="v.id" :value="v.id">
                                        {{ v.variantInfo }} ({{ v.sku }})
                                    </option>
                                </select>
                                <div v-if="importStock" class="d-flex gap-2 mt-1">
                                    <span class="badge bg-success small">🟢 {{ importStock.available }}</span>
                                    <span class="badge bg-primary small">🔵 {{ importStock.sold }}</span>
                                </div>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label fw-bold">Giá nhập *</label>
                                <div class="input-group">
                                    <input v-model.number="importForm.importPrice" type="number" class="form-control"
                                        placeholder="25000000">
                                    <span class="input-group-text">₫</span>
                                </div>
                                <small v-if="importForm.importPrice" class="text-muted">
                                    = {{ formatPrice(importForm.importPrice) }}
                                </small>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label">Ghi chú</label>
                                <input v-model="importForm.note" class="form-control"
                                    placeholder="Lô nhập tháng 3/2026...">
                            </div>
                            <div class="col-12">
                                <label class="form-label fw-bold">
                                    Danh sách serial
                                </label>
                                <div class="d-flex gap-2 mb-2 align-items-center">
                                    <input v-model.number="generateCount" type="number" min="1" max="100"
                                        class="form-control form-control-sm" style="width:80px">
                                    <button class="btn btn-sm btn-outline-success" @click="generateSerials"
                                        :disabled="!generateCount || generateCount < 1">
                                        ⚡ Generate
                                    </button>
                                </div>
                                <textarea v-model="importForm.serialsText" class="form-control font-monospace" rows="7"
                                    placeholder="ABC1234&#10;XYZ5678&#10;..." @input="updateImportCount"></textarea>
                                <div class="d-flex justify-content-between mt-1">
                                    <small class="text-muted">{{ importCount }} serial sẽ nhập</small>
                                    <small v-if="importDupeCount > 0" class="text-warning">
                                        ⚠️ {{ importDupeCount }} trùng trong danh sách
                                    </small>
                                </div>
                            </div>
                        </div>
                        <div v-if="importResult > 0" class="alert alert-success mt-3 py-2 small">
                            ✓ Đã nhập thành công {{ importResult }} serial
                        </div>
                        <div v-if="importError" class="alert alert-warning mt-3 py-2 small">{{ importError }}</div>
                    </div>
                    <div class="modal-footer">
                        <button class="btn btn-secondary" @click="showImport = false">Đóng</button>
                        <button class="btn btn-primary" @click="saveImport" :disabled="savingImport">
                            <span v-if="savingImport" class="spinner-border spinner-border-sm me-1"></span>
                            Nhập hàng
                        </button>
                    </div>
                </div>
            </div>
        </div>

        <!-- ===== MODAL ĐỔI TRẠNG THÁI SERIAL ===== -->
        <div v-if="showStatusModal && selectedSerial" class="modal d-block" style="background:rgba(0,0,0,0.5)">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content border-0">
                    <div class="modal-header">
                        <h5 class="modal-title fw-bold">Đổi trạng thái serial</h5>
                        <button class="btn-close" @click="showStatusModal = false"></button>
                    </div>
                    <div class="modal-body">
                        <p class="small text-muted mb-3">
                            Serial: <strong class="font-monospace">{{ selectedSerial.serialNumber }}</strong>
                        </p>
                        <div class="mb-3">
                            <label class="form-label fw-bold">Trạng thái mới</label>
                            <select v-model="statusForm.status" class="form-select">
                                <option v-for="s in serialStatuses.filter(x => x.value !== 'SOLD')" :key="s.value"
                                    :value="s.value">
                                    {{ s.icon }} {{ s.label }}
                                </option>
                            </select>
                        </div>
                        <div>
                            <label class="form-label">Ghi chú</label>
                            <input v-model="statusForm.note" class="form-control" placeholder="Lý do đổi trạng thái...">
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button class="btn btn-secondary" @click="showStatusModal = false">Hủy</button>
                        <button class="btn btn-warning" @click="saveStatus" :disabled="savingStatus">Cập nhật</button>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- ===== MODAL XEM QR ===== -->
    <div v-if="showQrModal && qrModalSerial" class="modal d-block" style="background:rgba(0,0,0,0.6)"
        @click.self="showQrModal = false">
        <div class="modal-dialog modal-dialog-centered" style="max-width:360px">
            <div class="modal-content border-0 text-center p-4">
                <button class="btn-close ms-auto mb-2" @click="showQrModal = false"></button>
                <img v-if="qrModalUrl" :src="qrModalUrl" class="img-fluid mx-auto d-block" style="max-width:280px">
                <div class="font-monospace fw-bold fs-5 mt-3">{{ qrModalSerial.serialNumber }}</div>
                <div class="text-muted small mt-1">{{ qrModalSerial.laptopName }}</div>
                <div class="text-muted small">{{ qrModalSerial.variantSku }}</div>
                <button class="btn btn-sm btn-outline-secondary mt-3" @click="printSerials([qrModalSerial])">🖨️ In QR
                    này</button>
            </div>
        </div>
    </div>

    <!-- ===== MODAL XÁC NHẬN IN QR SAU NHẬP ===== -->
    <div v-if="showPrintConfirm" class="modal d-block" style="background:rgba(0,0,0,0.5)">
        <div class="modal-dialog modal-dialog-centered" style="max-width:400px">
            <div class="modal-content border-0">
                <div class="modal-header">
                    <h5 class="modal-title fw-bold">✅ Nhập hàng thành công</h5>
                </div>
                <div class="modal-body">
                    <p>Đã nhập <strong>{{ pendingPrintSerials.length }}</strong> serial. Bạn có muốn in mã QR không?</p>
                </div>
                <div class="modal-footer">
                    <button class="btn btn-secondary" @click="showPrintConfirm = false">Bỏ qua</button>
                    <button class="btn btn-primary"
                        @click="printSerials(pendingPrintSerials); showPrintConfirm = false">
                        🖨️ In QR ngay
                    </button>
                </div>
            </div>
        </div>
    </div>

    <!-- ===== TOAST THÔNG BÁO ===== -->
    <div class="position-fixed bottom-0 end-0 p-3" style="z-index:9999">
        <div v-if="toast.show" class="toast show align-items-center border-0"
            :class="toast.type === 'success' ? 'bg-success text-white' : toast.type === 'error' ? 'bg-danger text-white' : 'bg-warning text-dark'">
            <div class="d-flex">
                <div class="toast-body fw-bold">
                    {{ toast.type === 'success' ? '✓' : '✕' }} {{ toast.message }}
                </div>
                <button class="btn-close me-2 m-auto" :class="toast.type === 'warning' ? '' : 'btn-close-white'"
                    @click="toast.show = false"></button>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import api from '../../api/axios'
import QrScannerModal from '../../components/QrScannerModal.vue'
import QRCode from 'qrcode'

// ===== CHUNG =====
const tab = ref('products')
const brands = ref([])
const categories = ref([])
const allLaptops = ref([]) // dùng cho dropdown ở tab variant + serial

// ===== TAB SẢN PHẨM =====
const laptops = ref([])
const loading = ref(false)
const keyword = ref('')
const filterBrand = ref('')
const filterCategory = ref('')
const currentPage = ref(0)
const totalPages = ref(0)
const totalElements = ref(0)

const showLaptopForm = ref(false)
const editingLaptop = ref(null)
const savingLaptop = ref(false)
const laptopError = ref('')
const thumbnailFile = ref(null)
const thumbnailPreview = ref('')
const laptopUrlInput = ref('')

const defaultLaptopForm = () => ({
    name: '', slug: '', brandId: null, categoryId: null, description: '', thumbnail: ''
})
const laptopForm = ref(defaultLaptopForm())

// ===== TAB CẤU HÌNH =====
const variants = ref([])
const optionTypes = ref([])
const loadingVariants = ref(false)
const savingVariant = ref(false)
const editingVariant = ref(null)
const variantError = ref('')
const salePriceError = ref('')
const discountPercent = ref('')
const variantFilterLaptop = ref('')
const selectedLaptop = ref(null)

const defaultVariantForm = () => ({ sku: '', price: null, salePrice: null, stock: 0, selectedOptions: {} })
const variantForm = ref(defaultVariantForm())

// ===== TAB KHO HÀNG =====
const serials = ref([])
const loadingSerials = ref(false)
const sKeyword = ref('')
const showQrScanner = ref(false)

function onQrScanned(text) {
    showQrScanner.value = false
    sKeyword.value = text.trim()
    onSerialSearch()
}
const sFilterLaptop = ref('')
const sFilterVariant = ref('')
const sFilterVariants = ref([])
const sFilterStatus = ref('')
const sPage = ref(0)
const sTotalPages = ref(0)
const sTotal = ref(0)
const sStatCount = ref({})

const showImport = ref(false)
const savingImport = ref(false)
const importError = ref('')
const importResult = ref(0)
const importCount = ref(0)
const importDupeCount = ref(0)
const generateCount = ref(10)
const importLaptopId = ref('')
const importVariants = ref([])
const importStock = ref(null)
const importForm = ref({ variantId: '', importPrice: null, serialsText: '', note: '' })

const showStatusModal = ref(false)
const selectedSerial = ref(null)
const savingStatus = ref(false)
const statusForm = ref({ status: 'AVAILABLE', note: '' })

// QR
const selectedSerialIds = ref([])
const selectAllSerials = ref(false)
const showQrModal = ref(false)
const qrModalSerial = ref(null)
const qrModalUrl = ref('')
const showPrintConfirm = ref(false)
const pendingPrintSerials = ref([])

const serialStatuses = [
    { value: 'AVAILABLE', label: 'Còn hàng', icon: '🟢' },
    { value: 'SOLD', label: 'Đã bán', icon: '🔵' },
    { value: 'DEFECTIVE', label: 'Lỗi/Hỏng', icon: '🔴' },
    { value: 'RETURNED', label: 'Trả hàng', icon: '🟡' },
]

let searchTimer = null
let sSearchTimer = null

onMounted(async () => {
    await Promise.all([fetchLaptops(), fetchBrands(), fetchCategories(), fetchOptionTypes()])
    await fetchAllLaptops()
})

watch(() => ({ ...variantForm.value.selectedOptions }), autoGenSku, { deep: true })


// ===== TOAST =====
const toast = ref({ show: false, message: '', type: 'success' })
let toastTimer = null

function showToast(message, type = 'success') {
    clearTimeout(toastTimer)
    toast.value = { show: true, message, type }
    toastTimer = setTimeout(() => { toast.value.show = false }, 3000)
}

// ===== FETCH =====
async function fetchLaptops() {
    loading.value = true
    try {
        const params = { page: currentPage.value, size: 10 }
        if (keyword.value) params.keyword = keyword.value
        if (filterBrand.value) params.brandId = filterBrand.value
        if (filterCategory.value) params.categoryId = filterCategory.value
        const res = await api.get('/laptops', { params })
        const data = res.data.data
        laptops.value = data.content || []
        totalPages.value = data.totalPages || 0
        totalElements.value = data.totalElements || 0
    } catch (e) { console.error(e) }
    finally { loading.value = false }
}

async function fetchAllLaptops() {
    const res = await api.get('/laptops', { params: { page: 0, size: 200 } })
    allLaptops.value = res.data.data?.content || []
}

async function fetchBrands() {
    const res = await api.get('/laptops/brands')
    brands.value = res.data.data || []
}

async function fetchCategories() {
    const res = await api.get('/laptops/categories')
    categories.value = res.data.data || []
}

async function fetchOptionTypes() {
    const res = await api.get('/laptops/option-types')
    optionTypes.value = res.data.data || []
}

async function fetchVariants() {
    if (!variantFilterLaptop.value) return
    loadingVariants.value = true
    try {
        const res = await api.get('/laptops/' + variantFilterLaptop.value + '/variants')
        variants.value = res.data.data || []
    } catch (e) { console.error(e) }
    finally { loadingVariants.value = false }
}

// ===== LAPTOP =====
function onSearch() {
    clearTimeout(searchTimer)
    searchTimer = setTimeout(fetchLaptops, 300)
}

function openLaptopForm(laptop = null) {
    editingLaptop.value = laptop
    laptopError.value = ''
    thumbnailFile.value = null
    thumbnailPreview.value = laptop?.thumbnail || ''
    laptopUrlInput.value = laptop?.thumbnail?.startsWith('http') ? laptop.thumbnail : ''
    laptopForm.value = laptop ? {
        name: laptop.name,
        slug: laptop.slug,
        brandId: brands.value.find(b => b.name === laptop.brandName)?.id || null,
        categoryId: categories.value.find(c => c.name === laptop.categoryName)?.id || null,
        description: laptop.description || '',
        thumbnail: laptop.thumbnail || '',
    } : defaultLaptopForm()
    showLaptopForm.value = true
}

async function saveLaptop() {
    if (!laptopForm.value.name || !laptopForm.value.brandId || !laptopForm.value.categoryId) {
        laptopError.value = 'Vui lòng nhập đầy đủ tên, thương hiệu và danh mục'
        return
    }
    savingLaptop.value = true
    laptopError.value = ''
    // Nếu chọn file thì dùng base64 preview lưu tạm vào DB
    if (thumbnailFile.value && thumbnailPreview.value) {
        laptopForm.value.thumbnail = thumbnailPreview.value
    }
    try {
        if (editingLaptop.value) {
            await api.put('/laptops/' + editingLaptop.value.id, laptopForm.value)
        } else {
            await api.post('/laptops', laptopForm.value)
        }
        showLaptopForm.value = false
        await fetchLaptops()
        await fetchAllLaptops()
        showToast(editingLaptop.value ? 'Cập nhật laptop thành công' : 'Thêm laptop thành công')
    } catch (e) {
        const msg = e.response?.data?.message || ''
        laptopError.value = msg.includes('tồn tại') || msg.includes('duplicate')
            ? 'Laptop này đã tồn tại!' : msg || 'Có lỗi xảy ra'
    } finally { savingLaptop.value = false }
}

async function deleteLaptop(laptop) {
    if (!confirm('Xóa laptop "' + laptop.name + '"?')) return
    try {
        await api.delete('/laptops/' + laptop.id)
        await fetchLaptops()
        await fetchAllLaptops()
        showToast('Đã xóa laptop "' + laptop.name + '"', 'success')
    } catch (e) { showToast(e.response?.data?.message || 'Lỗi xóa laptop', 'error') }
}

function onThumbnailFileChange(e) {
    const file = e.target.files[0]
    if (!file) return
    thumbnailFile.value = file
    laptopUrlInput.value = ''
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

function goToPage(page) {
    if (page < 0 || page >= totalPages.value) return
    currentPage.value = page
    fetchLaptops()
}

// ===== VARIANT =====
function openVariantsTab(laptop) {
    variantFilterLaptop.value = laptop.id
    selectedLaptop.value = laptop
    tab.value = 'variants'
    fetchVariants()
}

async function onVariantLaptopChange() {
    selectedLaptop.value = allLaptops.value.find(l => l.id === variantFilterLaptop.value) || null
    editingVariant.value = null
    variantForm.value = defaultVariantForm()
    variantError.value = ''
    await fetchVariants()
}

function openVariantForm(v) {
    editingVariant.value = v
    const selectedOptions = {}
    if (v.options) {
        v.options.forEach(opt => {
            const ot = optionTypes.value.find(t => t.name === opt.type)
            if (ot) selectedOptions[ot.id] = opt.id
        })
    }
    variantForm.value = { sku: v.sku, price: v.price, salePrice: v.salePrice || null, stock: v.stock, selectedOptions }
    discountPercent.value = v.salePrice && v.price
        ? Math.round((1 - v.salePrice / v.price) * 100) : ''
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

async function saveVariant() {
    if (!variantForm.value.price) { variantError.value = 'Vui lòng nhập giá'; return }
    if (salePriceError.value) { variantError.value = salePriceError.value; return }
    const selectedIds = Object.values(variantForm.value.selectedOptions).filter(Boolean)
    if (selectedIds.length < optionTypes.value.length) {
        const missing = optionTypes.value
            .filter(ot => !variantForm.value.selectedOptions[ot.id])
            .map(ot => ot.displayName).join(', ')
        variantError.value = 'Vui lòng chọn đủ cấu hình: ' + missing
        return
    }
    savingVariant.value = true
    variantError.value = ''
    try {
        const payload = {
            sku: variantForm.value.sku, price: variantForm.value.price,
            salePrice: variantForm.value.salePrice || null, optionValueIds: selectedIds
        }
        if (editingVariant.value) {
            await api.put('/laptops/variants/' + editingVariant.value.id, payload)
        } else {
            await api.post('/laptops/' + variantFilterLaptop.value + '/variants', payload)
        }
        const msg = editingVariant.value ? 'Cập nhật cấu hình thành công' : 'Thêm cấu hình thành công'
        cancelVariantEdit()
        await fetchVariants()
        await fetchLaptops()
        showToast(msg)
    } catch (e) {
        variantError.value = e.response?.data?.message || 'Có lỗi xảy ra'
    } finally { savingVariant.value = false }
}

async function deleteVariant(v) {
    if (!confirm('Xóa cấu hình ' + v.sku + '?')) return
    try {
        await api.delete('/laptops/variants/' + v.id)
        await fetchVariants()
        await fetchLaptops()
        showToast('Đã xóa cấu hình ' + v.sku)
    } catch (e) { showToast(e.response?.data?.message || 'Lỗi xóa cấu hình', 'error') }
}

function shortenOptionValue(typeName, value) {
    if (!value) return ''
    const v = value.trim()
    if (typeName === 'CPU') {
        const intelMatch = v.match(/Intel Core (i\d)[- ](\S+)/i)
        if (intelMatch) return `${intelMatch[1].toUpperCase()}-${intelMatch[2].toUpperCase()}`
        const amdMatch = v.match(/AMD Ryzen (\d) (\S+)/i)
        if (amdMatch) return `R${amdMatch[1]}-${amdMatch[2].toUpperCase()}`
        return v.replace(/[^A-Z0-9]/gi, '').toUpperCase().slice(0, 10)
    }
    if (typeName === 'RAM') return v.replace(/\s/g, '').toUpperCase()
    if (typeName === 'Storage') {
        const match = v.match(/(\d+)(GB|TB)/i)
        return match ? `${match[1]}${match[2].toUpperCase()}` : v.replace(/[^A-Z0-9]/gi, '').toUpperCase().slice(0, 6)
    }
    if (typeName === 'Screen Size') return v.replace('.', '').replace(/[^0-9]/g, '')
    if (typeName === 'Color') return v.toUpperCase().slice(0, 5)
    return v.replace(/[^A-Z0-9]/gi, '').toUpperCase().slice(0, 6)
}

function autoGenSku() {
    if (!selectedLaptop.value) return
    const nameParts = selectedLaptop.value.name?.split(' ') || []
    const laptopPart = nameParts.slice(0, 3)
        .map(p => p.toUpperCase().normalize('NFD').replace(/[̀-ͯ]/g, '').replace(/[^A-Z0-9]/g, ''))
        .filter(Boolean).join('-').slice(0, 12) || 'LAPTOP'
    const optionPart = optionTypes.value
        .map(ot => {
            const id = variantForm.value.selectedOptions[ot.id]
            if (!id) return null
            const ov = ot.values.find(v => v.id === id)
            return shortenOptionValue(ot.name, ov?.value)
        }).filter(Boolean).join('-')
    variantForm.value.sku = optionPart ? `${laptopPart}-${optionPart}` : laptopPart
}

function onPriceInput() { discountPercent.value = ''; variantForm.value.salePrice = null; salePriceError.value = '' }

function onSalePriceInput() {
    salePriceError.value = ''
    discountPercent.value = ''
    if (!variantForm.value.salePrice) return
    if (!Number.isInteger(variantForm.value.salePrice) || variantForm.value.salePrice <= 0) {
        salePriceError.value = 'Giá KM phải là số nguyên dương'; return
    }
    if (variantForm.value.price && variantForm.value.salePrice >= variantForm.value.price) {
        salePriceError.value = 'Giá KM phải thấp hơn giá gốc'
    } else if (variantForm.value.price) {
        discountPercent.value = Math.round((1 - variantForm.value.salePrice / variantForm.value.price) * 100)
    }
}

function applyDiscount() {
    salePriceError.value = ''
    if (!discountPercent.value) { variantForm.value.salePrice = null; return }
    if (!Number.isInteger(discountPercent.value) || discountPercent.value <= 0 || discountPercent.value >= 100) {
        salePriceError.value = 'Phần trăm phải từ 1-99'; variantForm.value.salePrice = null; return
    }
    if (!variantForm.value.price) { salePriceError.value = 'Nhập giá gốc trước'; return }
    variantForm.value.salePrice = Math.round(variantForm.value.price * (1 - discountPercent.value / 100))
}

// ===== SERIALS =====
function switchToSerials() {
    tab.value = 'serials'
    fetchSerials()
    fetchSerialStatCount()
}

async function openSerialsTabFromLaptop(laptop) {
    sFilterLaptop.value = laptop.id
    sFilterVariant.value = ''
    sFilterVariants.value = []
    switchToSerials()
    onSerialLaptopChange()
}

async function openSerialsTab(variant) {
    sFilterLaptop.value = variantFilterLaptop.value
    tab.value = 'serials'
    // Load variants cho dropdown filter KHÔNG reset sFilterVariant
    if (sFilterLaptop.value) {
        try {
            const res = await api.get('/laptops/' + sFilterLaptop.value + '/variants')
            sFilterVariants.value = res.data.data || []
        } catch (e) { console.error(e) }
    }
    sFilterVariant.value = variant.id
    fetchSerials()
    fetchSerialStatCount()
}

async function fetchSerials() {
    loadingSerials.value = true
    try {
        const params = { page: sPage.value, size: 20 }
        if (sFilterVariant.value) params.variantId = sFilterVariant.value
        else if (sFilterLaptop.value) params.laptopId = sFilterLaptop.value
        if (sFilterStatus.value) params.status = sFilterStatus.value
        if (sKeyword.value) params.keyword = sKeyword.value
        const res = await api.get('/serials', { params })
        const data = res.data.data
        serials.value = data.content || []
        sTotalPages.value = data.totalPages || 0
        if (sFilterStatus.value) {
            const tp = { ...params }; delete tp.status; tp.page = 0; tp.size = 1
            const tr = await api.get('/serials', { params: tp })
            sTotal.value = tr.data.data?.totalElements || 0
        } else {
            sTotal.value = data.totalElements || 0
        }
    } catch (e) { console.error(e) }
    finally { loadingSerials.value = false }
}

async function fetchSerialStatCount() {
    try {
        const baseParams = sFilterVariant.value ? { variantId: sFilterVariant.value }
            : sFilterLaptop.value ? { laptopId: sFilterLaptop.value } : {}
        const results = await Promise.all(
            serialStatuses.map(s => api.get('/serials', {
                params: { ...baseParams, status: s.value, page: 0, size: 1 }
            }))
        )
        serialStatuses.forEach((s, i) => {
            sStatCount.value[s.value] = results[i].data.data?.totalElements || 0
        })
    } catch (e) { console.error(e) }
}

function onSerialSearch() {
    clearTimeout(sSearchTimer)
    sSearchTimer = setTimeout(fetchSerials, 300)
}

async function onSerialLaptopChange() {
    sFilterVariant.value = ''
    sFilterVariants.value = []
    fetchSerials()
    fetchSerialStatCount()
    if (!sFilterLaptop.value) return
    try {
        const res = await api.get('/laptops/' + sFilterLaptop.value + '/variants')
        sFilterVariants.value = res.data.data || []
    } catch (e) { console.error(e) }
}

function goSerialPage(page) {
    if (page < 0 || page >= sTotalPages.value) return
    sPage.value = page
    fetchSerials()
}

async function openImport() {
    const savedVariantId = sFilterVariant.value || ''
    importLaptopId.value = sFilterLaptop.value || ''
    importVariants.value = []
    importStock.value = null
    importError.value = ''
    importResult.value = 0
    importCount.value = 0
    importDupeCount.value = 0
    generateCount.value = 1
    importForm.value = { variantId: '', importPrice: null, serialsText: '', note: '' }

    // Load variants trước nếu đã chọn laptop
    if (importLaptopId.value) {
        try {
            const res = await api.get('/laptops/' + importLaptopId.value + '/variants')
            importVariants.value = res.data.data || []
        } catch (e) { console.error(e) }
    }

    // Set variantId sau khi đã có danh sách variants
    importForm.value.variantId = savedVariantId
    if (savedVariantId) await loadImportStock()
    showImport.value = true
}

async function onImportLaptopChange() {
    importForm.value.variantId = ''  // reset khi user chủ động đổi laptop
    importVariants.value = []
    importStock.value = null
    if (!importLaptopId.value) return
    try {
        const res = await api.get('/laptops/' + importLaptopId.value + '/variants')
        importVariants.value = res.data.data || []
    } catch (e) { console.error(e) }
}

async function loadImportStock() {
    importStock.value = null
    if (!importForm.value.variantId) return
    try {
        const [a, s] = await Promise.all([
            api.get('/serials', { params: { variantId: importForm.value.variantId, status: 'AVAILABLE', page: 0, size: 1 } }),
            api.get('/serials', { params: { variantId: importForm.value.variantId, status: 'SOLD', page: 0, size: 1 } }),
        ])
        importStock.value = {
            available: a.data.data?.totalElements || 0,
            sold: s.data.data?.totalElements || 0,
        }
    } catch (e) { console.error(e) }
}

function generateSerials() {
    const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZ0123456789'
    const existing = new Set(importForm.value.serialsText.split('\n').map(s => s.trim()).filter(Boolean))
    const generated = []
    let attempts = 0
    while (generated.length < generateCount.value && attempts < 1000) {
        attempts++
        let serial = ''
        for (let i = 0; i < 7; i++) serial += chars[Math.floor(Math.random() * chars.length)]
        if (!existing.has(serial)) { existing.add(serial); generated.push(serial) }
    }
    const current = importForm.value.serialsText.trim()
    importForm.value.serialsText = current ? current + '\n' + generated.join('\n') : generated.join('\n')
    updateImportCount()
}

function updateImportCount() {
    const lines = importForm.value.serialsText.split('\n').map(s => s.trim()).filter(Boolean)
    const unique = new Set(lines)
    importCount.value = unique.size
    importDupeCount.value = lines.length - unique.size
}

async function saveImport() {
    if (!importForm.value.variantId || !importForm.value.importPrice || !importForm.value.serialsText.trim()) {
        importError.value = 'Vui lòng chọn cấu hình, nhập giá và danh sách serial'
        return
    }
    const serials = importForm.value.serialsText.split('\n').map(s => s.trim()).filter(Boolean)
    if (serials.length === 0) { importError.value = 'Danh sách serial trống'; return }
    savingImport.value = true
    importError.value = ''
    importResult.value = 0
    try {
        const res = await api.post('/serials/import/batch', {
            variantId: importForm.value.variantId,
            serials,
            importPrice: importForm.value.importPrice,
            note: importForm.value.note,
        })
        const data = res.data.data
        importResult.value = data?.imported || 0
        if (data?.imported === 0) {
            importError.value = 'Không nhập được serial nào. Tất cả đã tồn tại trong hệ thống.'
        } else {
            if (data?.skipped?.length > 0)
                importError.value = `Bỏ qua ${data.skipped.length} serial đã tồn tại: ${data.skipped.join(', ')}`
            pendingPrintSerials.value = importForm.value.serialsText
                .split('\n').map(s => s.trim()).filter(Boolean)
                .filter(sn => !data?.skipped?.includes(sn))
                .map(sn => ({
                    serialNumber: sn,
                    laptopName: allLaptops.value.find(l => l.id === importLaptopId.value)?.name || '',
                    variantSku: importVariants.value.find(v => v.id === importForm.value.variantId)?.sku || ''
                }))
            importForm.value.serialsText = ''
            await fetchSerials()
            await fetchSerialStatCount()
            showImport.value = false
            showPrintConfirm.value = true
        }
    } catch (e) {
        importError.value = e.response?.data?.message || 'Lỗi nhập serial'
    } finally { savingImport.value = false }
}

function openStatusModal(s) {
    selectedSerial.value = s
    statusForm.value = { status: s.status, note: '' }
    showStatusModal.value = true
}

async function saveStatus() {
    savingStatus.value = true
    try {
        await api.patch('/serials/' + selectedSerial.value.id + '/status', statusForm.value)
        showStatusModal.value = false
        await fetchSerials()
        await fetchSerialStatCount()
        showToast('Cập nhật trạng thái thành công')
    } catch (e) { showToast(e.response?.data?.message || 'Lỗi cập nhật', 'error') }
    finally { savingStatus.value = false }
}

async function deleteSerial(s) {
    if (!confirm('Xóa serial ' + s.serialNumber + '?')) return
    try {
        await api.delete('/serials/' + s.id)
        await fetchSerials()
        await fetchSerialStatCount()
        showToast('Đã xóa serial ' + s.serialNumber)
    } catch (e) { showToast(e.response?.data?.message || 'Lỗi xóa serial', 'error') }
}

function serialLabel(s) { return serialStatuses.find(x => x.value === s)?.label || s }
function serialBadge(s) {
    return { AVAILABLE: 'bg-success', SOLD: 'bg-primary', DEFECTIVE: 'bg-danger', RETURNED: 'bg-warning text-dark' }[s] || 'bg-secondary'
}

function formatPrice(p) {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p || 0)
}
function formatDate(d) {
    if (!d) return '—'
    return new Date(d).toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' })
}

// ===== QR =====
async function genQrUrl(text, size = 220) {
    return QRCode.toDataURL(text, { width: size, margin: 1 })
}

async function openQrModal(serial) {
    qrModalSerial.value = serial
    qrModalUrl.value = await genQrUrl(serial.serialNumber, 300)
    showQrModal.value = true
}

function toggleSerialSelect(id) {
    const idx = selectedSerialIds.value.indexOf(id)
    if (idx === -1) selectedSerialIds.value.push(id)
    else selectedSerialIds.value.splice(idx, 1)
    selectAllSerials.value = serials.value.length > 0 &&
        serials.value.every(s => selectedSerialIds.value.includes(s.id))
}

function onToggleSelectAll() {
    if (selectAllSerials.value) {
        selectedSerialIds.value = serials.value.map(s => s.id)
    } else {
        selectedSerialIds.value = []
    }
}

async function printQrForSelected() {
    const toPrint = serials.value.filter(s => selectedSerialIds.value.includes(s.id))
    if (toPrint.length === 0) { showToast('Chưa chọn serial nào', 'error'); return }
    await printSerials(toPrint)
}

async function printSerials(list) {
    const items = await Promise.all(list.map(async s => ({
        serialNumber: s.serialNumber,
        qrUrl: await genQrUrl(s.serialNumber, 280)
    })))
    const html = `<!DOCTYPE html><html><head><meta charset="UTF-8">
<style>
*{box-sizing:border-box;margin:0;padding:0}
@page{size:80mm 100mm;margin:4mm}
body{font-family:Arial,sans-serif}
.page{display:flex;flex-direction:column;align-items:center;justify-content:center;
      page-break-after:always;padding:4mm}
.page:last-child{page-break-after:avoid}
img{width:72mm;height:72mm;display:block}
.sn{font-size:11pt;font-weight:bold;font-family:monospace;margin-top:3mm;
    text-align:center;letter-spacing:1px}
</style></head><body>
${items.map(s => `<div class="page">
<img src="${s.qrUrl}" alt="${s.serialNumber}">
<div class="sn">${s.serialNumber}</div>
</div>`).join('')}
</body></html>`

    const iframe = document.createElement('iframe')
    iframe.style.cssText = 'position:fixed;top:-9999px;left:-9999px;width:0;height:0;border:none'
    document.body.appendChild(iframe)
    iframe.contentDocument.open()
    iframe.contentDocument.write(html)
    iframe.contentDocument.close()
    setTimeout(() => {
        iframe.contentWindow.focus()
        iframe.contentWindow.print()
        setTimeout(() => document.body.removeChild(iframe), 1000)
    }, 400)
}
</script>