<!-- src/components/QrScannerModal.vue -->
<!--
  Emits:
    scanned(text: string) — khi quét thành công
    close()               — khi người dùng đóng modal
-->
<template>
    <div class="qr-overlay" @click.self="handleClose">
        <div class="qr-modal">
            <div class="qr-header">
                <span class="qr-title">📷 Quét mã QR / Barcode</span>
                <button class="qr-close" @click="handleClose">✕</button>
            </div>

            <!-- Camera chưa khởi động -->
            <div v-if="status === 'idle'" class="qr-body qr-center">
                <div class="qr-icon">📷</div>
                <div class="qr-hint">Đang mở camera...</div>
            </div>

            <!-- Lỗi -->
            <div v-else-if="status === 'error'" class="qr-body qr-center">
                <div class="qr-icon">⚠️</div>
                <div class="qr-error-text">{{ errorMsg }}</div>
                <button class="qr-btn qr-btn-primary mt-3" @click="startScanner">Thử lại</button>
            </div>

            <!-- Camera đang chạy -->
            <div v-else class="qr-body">
                <div id="qr-reader" ref="readerEl"></div>
                <div class="qr-aim">
                    <div class="qr-aim-inner"></div>
                </div>
                <div class="qr-hint-text">Đưa mã vào khung để quét tự động</div>

                <!-- Chọn camera nếu có nhiều -->
                <div v-if="cameras.length > 1" class="qr-cam-select">
                    <select v-model="activeCamId" class="qr-select" @change="switchCamera">
                        <option v-for="c in cameras" :key="c.id" :value="c.id">{{ c.label || 'Camera ' + c.id }}</option>
                    </select>
                </div>
            </div>

            <div class="qr-footer">
                <button class="qr-btn qr-btn-secondary" @click="handleClose">Hủy</button>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { Html5Qrcode, Html5QrcodeSupportedFormats } from 'html5-qrcode'

const emit = defineEmits(['scanned', 'close'])

const status = ref('idle')   // idle | scanning | error
const errorMsg = ref('')
const cameras = ref([])
const activeCamId = ref(null)

let scanner = null

const FORMATS = [
    Html5QrcodeSupportedFormats.QR_CODE,
    Html5QrcodeSupportedFormats.CODE_128,
    Html5QrcodeSupportedFormats.CODE_39,
    Html5QrcodeSupportedFormats.EAN_13,
    Html5QrcodeSupportedFormats.DATA_MATRIX,
]

function parseError(e) {
    // html5-qrcode đôi khi throw string, đôi khi throw Error/DOMException
    const raw = typeof e === 'string' ? e : (e?.message || e?.name || JSON.stringify(e) || '')
    const lower = raw.toLowerCase()
    if (lower.includes('notreadable') || lower.includes('could not start video') || lower.includes('hardware')) {
        return 'Camera đang bị chiếm bởi tab hoặc ứng dụng khác (Zoom, Teams, tab trình duyệt khác…). Đóng chúng lại rồi nhấn Thử lại.'
    }
    if (lower.includes('permission') || lower.includes('notallowed') || lower.includes('denied')) {
        return 'Trình duyệt bị chặn quyền camera. Vào Settings → Site Permissions → Camera và cho phép trang này.'
    }
    if (lower.includes('notfound') || lower.includes('devicenotfound') || lower.includes('no camera')) {
        return 'Không tìm thấy camera trên thiết bị này.'
    }
    if (lower.includes('https') || lower.includes('secure') || lower.includes('insecure')) {
        return 'Camera chỉ hoạt động trên HTTPS hoặc localhost.'
    }
    if (lower.includes('overconstrained') || lower.includes('constraint')) {
        return 'Camera không hỗ trợ cấu hình yêu cầu. Thử thiết bị khác.'
    }
    if (lower.includes('inuse') || lower.includes('busy') || lower.includes('conflict')) {
        return 'Camera đang được dùng bởi ứng dụng khác. Đóng tab/app đó và thử lại.'
    }
    return raw || 'Không thể mở camera. Vui lòng kiểm tra quyền camera và thử lại.'
}

function isNotReadable(e) {
    const raw = typeof e === 'string' ? e : (e?.message || e?.name || '')
    const lower = raw.toLowerCase()
    return lower.includes('notreadable') || lower.includes('could not start video')
}

async function destroyScanner() {
    if (!scanner) return
    try { await scanner.stop() } catch { }
    try { scanner.clear() } catch { }
    scanner = null
    // Force stop all lingering video tracks that html5-qrcode may not release
    try {
        document.querySelectorAll('video').forEach(video => {
            if (video.srcObject) {
                video.srcObject.getTracks().forEach(t => t.stop())
                video.srcObject = null
            }
        })
    } catch { }
    await new Promise(r => setTimeout(r, 400))
}

async function startScanner() {
    status.value = 'idle'
    errorMsg.value = ''
    await destroyScanner()

    try {
        await doLaunch()
    } catch (e) {
        // NotReadableError = camera bị chiếm, thử lại sau 800ms
        if (isNotReadable(e)) {
            console.warn('[QrScanner] NotReadable — retrying in 800ms...', e)
            await new Promise(r => setTimeout(r, 800))
            try {
                await doLaunch()
                return
            } catch (e2) {
                console.error('[QrScanner] retry failed:', e2)
                status.value = 'error'
                errorMsg.value = parseError(e2)
                return
            }
        }
        console.error('[QrScanner] startScanner error:', e)
        status.value = 'error'
        errorMsg.value = parseError(e)
    }
}

async function doLaunch() {
    status.value = 'scanning'
    await nextTick()
    await new Promise(r => setTimeout(r, 100))

    scanner = new Html5Qrcode('qr-reader', { formatsToSupport: FORMATS, verbose: false })
    try {
        await scanner.start(
            { facingMode: 'environment' },
            { fps: 12, qrbox: { width: 240, height: 240 }, aspectRatio: 1.0 },
            text => emit('scanned', text.trim()),
            () => { }
        )
    } catch {
        // fallback cho laptop (chỉ có camera trước)
        await scanner.start(
            { facingMode: 'user' },
            { fps: 12, qrbox: { width: 240, height: 240 }, aspectRatio: 1.0 },
            text => emit('scanned', text.trim()),
            () => { }
        )
    }

    // Enumerate sau khi camera đã chạy để tránh double-getUserMedia
    try {
        const all = await navigator.mediaDevices.enumerateDevices()
        cameras.value = all.filter(d => d.kind === 'videoinput')
        if (cameras.value.length > 0)
            activeCamId.value = cameras.value[cameras.value.length - 1].id
    } catch { }
}

async function launchWithId(cameraId) {
    status.value = 'scanning'
    await nextTick()
    await new Promise(r => setTimeout(r, 100))

    scanner = new Html5Qrcode('qr-reader', { formatsToSupport: FORMATS, verbose: false })
    await scanner.start(
        cameraId,
        { fps: 12, qrbox: { width: 240, height: 240 }, aspectRatio: 1.0 },
        text => emit('scanned', text.trim()),
        () => { }
    )
}

async function switchCamera() {
    await destroyScanner()
    try {
        await launchWithId(activeCamId.value)
    } catch (e) {
        console.error('[QrScanner] switchCamera error:', e)
        status.value = 'error'
        errorMsg.value = parseError(e)
    }
}

async function handleClose() {
    await destroyScanner()
    emit('close')
}

onMounted(() => { startScanner() })
onUnmounted(() => { destroyScanner() })
</script>

<style scoped>
.qr-overlay {
    position: fixed;
    inset: 0;
    background: rgba(0, 0, 0, .65);
    display: flex;
    align-items: center;
    justify-content: center;
    z-index: 2000;
}

.qr-modal {
    background: #1e293b;
    border-radius: 16px;
    width: 360px;
    max-width: 95vw;
    overflow: hidden;
    display: flex;
    flex-direction: column;
    box-shadow: 0 20px 60px rgba(0, 0, 0, .5);
}

.qr-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 14px 16px;
    border-bottom: 1px solid #334155;
}

.qr-title {
    font-size: 14px;
    font-weight: 700;
    color: #e2e8f0;
}

.qr-close {
    background: none;
    border: none;
    color: #64748b;
    font-size: 16px;
    cursor: pointer;
    padding: 2px 6px;
    border-radius: 4px;
    transition: .15s;
}

.qr-close:hover {
    background: #334155;
    color: #e2e8f0;
}

.qr-body {
    position: relative;
    background: #000;
    min-height: 300px;
}

.qr-body.qr-center {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 12px;
    background: #0f172a;
    padding: 40px 20px;
}

.qr-icon {
    font-size: 48px;
}

.qr-hint {
    font-size: 13px;
    color: #94a3b8;
}

.qr-error-text {
    font-size: 13px;
    color: #f87171;
    text-align: center;
}

/* Camera feed frame */
#qr-reader {
    width: 100% !important;
    border: none !important;
}

/* Override html5-qrcode default styles */
#qr-reader video {
    width: 100% !important;
    height: auto !important;
    display: block;
}

#qr-reader img { display: none !important; }
#qr-reader > div > div:not(:has(video)) { display: none !important; }

.qr-aim {
    position: absolute;
    inset: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    pointer-events: none;
}

.qr-aim-inner {
    width: 220px;
    height: 220px;
    border: 2px solid rgba(59, 130, 246, .8);
    border-radius: 12px;
    box-shadow: 0 0 0 9999px rgba(0, 0, 0, .35);
    position: relative;
}

.qr-aim-inner::before,
.qr-aim-inner::after {
    content: '';
    position: absolute;
    width: 30px;
    height: 30px;
    border-color: #3b82f6;
    border-style: solid;
}

.qr-aim-inner::before {
    top: -2px;
    left: -2px;
    border-width: 3px 0 0 3px;
    border-radius: 4px 0 0 0;
}

.qr-aim-inner::after {
    bottom: -2px;
    right: -2px;
    border-width: 0 3px 3px 0;
    border-radius: 0 0 4px 0;
}

.qr-hint-text {
    position: absolute;
    bottom: 12px;
    left: 0;
    right: 0;
    text-align: center;
    font-size: 12px;
    color: rgba(255, 255, 255, .7);
    pointer-events: none;
}

.qr-cam-select {
    position: absolute;
    top: 10px;
    right: 10px;
}

.qr-select {
    background: rgba(0, 0, 0, .6);
    color: white;
    border: 1px solid #475569;
    border-radius: 6px;
    padding: 4px 8px;
    font-size: 11px;
    outline: none;
}

.qr-footer {
    padding: 12px 16px;
    border-top: 1px solid #334155;
    display: flex;
    justify-content: flex-end;
}

.qr-btn {
    padding: 7px 18px;
    border-radius: 6px;
    border: none;
    cursor: pointer;
    font-size: 13px;
    font-weight: 500;
}

.qr-btn-primary {
    background: #3b82f6;
    color: white;
}

.qr-btn-secondary {
    background: #334155;
    color: #94a3b8;
}

.qr-btn-secondary:hover {
    background: #475569;
    color: #e2e8f0;
}

.mt-3 { margin-top: 12px; }
</style>
