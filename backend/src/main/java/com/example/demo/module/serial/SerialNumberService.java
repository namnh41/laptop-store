package com.example.demo.module.serial;

import com.example.demo.module.product.LaptopVariant;
import com.example.demo.module.product.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SerialNumberService {

    private final SerialNumberRepository serialRepo;
    private final ProductService productService;

    public Page<SerialNumber> search(Long variantId, Long laptopId, SerialNumber.Status status,
                                     String keyword, Pageable pageable) {
        return serialRepo.search(variantId, laptopId, status, keyword, pageable);
    }

    public SerialNumber findById(Long id) {
        return serialRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Serial không tồn tại: " + id));
    }

    public SerialNumber findBySerial(String serial) {
        return serialRepo.findBySerialNumber(serial.toUpperCase())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy serial: " + serial));
    }

    public java.util.Optional<SerialNumber> findBySerialOptional(String serial) {
        return serialRepo.findBySerialNumber(serial.toUpperCase());
    }

    @Transactional
    public void markSoldBySerialNumber(String serialNumber) {
        serialRepo.findBySerialNumber(serialNumber.toUpperCase()).ifPresent(sn -> {
            sn.setHoldId(null);
            sn.setStatus(SerialNumber.Status.SOLD);
            sn.setSoldAt(java.time.LocalDateTime.now());
            serialRepo.save(sn);
            syncStock(sn.getVariant().getId());
        });
    }

    @Transactional
    public void releaseHoldBySerialNumber(String serialNumber) {
        serialRepo.findBySerialNumber(serialNumber.toUpperCase()).ifPresent(sn -> {
            sn.setHoldId(null);
            serialRepo.save(sn);
        });
    }

    // Nhập 1 serial
    @Transactional
    public SerialNumber importOne(Long variantId, String serialNumber, BigDecimal importPrice, String note) {
        if (serialRepo.existsBySerialNumber(serialNumber.toUpperCase()))
            throw new RuntimeException("Serial '" + serialNumber + "' đã tồn tại");

        LaptopVariant variant = productService.findVariantById(variantId);

        SerialNumber sn = new SerialNumber();
        sn.setVariant(variant);
        sn.setSerialNumber(serialNumber.toUpperCase());
        sn.setImportPrice(importPrice);
        sn.setNote(note);
        SerialNumber saved = serialRepo.save(sn);

        // Cập nhật stock
        syncStock(variantId);
        return saved;
    }

    // Nhập nhiều serial cùng lúc
    @Transactional
    public BatchImportResult importBatch(Long variantId, List<String> serials, BigDecimal importPrice, String note) {
        LaptopVariant variant = productService.findVariantById(variantId);
        int count = 0;
        List<String> skipped = new java.util.ArrayList<>();
        for (String s : serials) {
            String upper = s.trim().toUpperCase();
            if (upper.isEmpty()) continue;
            if (serialRepo.existsBySerialNumber(upper)) {
                skipped.add(upper);
                continue;
            }
            SerialNumber sn = new SerialNumber();
            sn.setVariant(variant);
            sn.setSerialNumber(upper);
            sn.setImportPrice(importPrice);
            sn.setNote(note);
            serialRepo.save(sn);
            count++;
        }
        syncStock(variantId);
        return new BatchImportResult(count, skipped);
    }

    public static class BatchImportResult {
        public final int imported;
        public final List<String> skipped;
        public BatchImportResult(int imported, List<String> skipped) {
            this.imported = imported;
            this.skipped  = skipped;
        }
    }

    // Đổi trạng thái (DEFECTIVE, RETURNED...)
    @Transactional
    public SerialNumber updateStatus(Long id, SerialNumber.Status newStatus, String note) {
        SerialNumber sn = findById(id);
        sn.setStatus(newStatus);
        if (note != null) sn.setNote(note);
        SerialNumber saved = serialRepo.save(sn);
        syncStock(sn.getVariant().getId());
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        SerialNumber sn = findById(id);
        if (sn.getStatus() == SerialNumber.Status.SOLD)
            throw new RuntimeException("Không thể xóa serial đã bán");
        Long variantId = sn.getVariant().getId();
        serialRepo.delete(sn);
        syncStock(variantId);
    }

    // Lock serial từ giỏ hàng POS (holdId = -1, save vào DB)
    @Transactional
    public void holdCartSerial(Long serialId) {
        SerialNumber sn = findById(serialId);
        if (sn.getStatus() != SerialNumber.Status.AVAILABLE || sn.getHoldId() != null) {
            throw new RuntimeException("Serial " + sn.getSerialNumber() + " không còn khả dụng");
        }
        sn.setHoldId(-1L); // -1 = cart hold tạm
        sn.setCartHoldExpiresAt(java.time.LocalDateTime.now().plusMinutes(15));
        serialRepo.save(sn);
    }

    // Release lock tạm từ giỏ hàng POS
    @Transactional
    public void releaseCartHold(Long serialId) {
        serialRepo.findById(serialId).ifPresent(sn -> {
            if (Long.valueOf(-1L).equals(sn.getHoldId())) {
                sn.setHoldId(null);
                sn.setCartHoldExpiresAt(null);
                serialRepo.save(sn);
            }
        });
    }

    // Scheduler: tự release cart hold hết hạn
    @Transactional
    public void releaseExpiredCartHolds() {
        serialRepo.findExpiredCartHolds(java.time.LocalDateTime.now()).forEach(sn -> {
            sn.setHoldId(null);
            sn.setCartHoldExpiresAt(null);
            serialRepo.save(sn);
        });
    }

    // Lock serial cho draft order
    @Transactional
    public void holdSerial(Long serialId, Long orderId) {
        SerialNumber sn = findById(serialId);
        if (sn.getStatus() != SerialNumber.Status.AVAILABLE) {
            throw new RuntimeException("Serial " + sn.getSerialNumber() + " không còn khả dụng");
        }
        sn.setHoldId(orderId);
        serialRepo.save(sn);
    }

    // Release serial khỏi draft (hủy hold)
    @Transactional
    public void releaseHold(Long serialId) {
        serialRepo.findById(serialId).ifPresent(sn -> {
            sn.setHoldId(null);
            serialRepo.save(sn);
        });
    }

    // Release tất cả serial của 1 order
    @Transactional
    public void releaseAllHolds(Long orderId) {
        serialRepo.findByHoldId(orderId).forEach(sn -> {
            sn.setHoldId(null);
            serialRepo.save(sn);
        });
        // Sync stock cho các variant liên quan
        serialRepo.findByHoldId(orderId).forEach(sn ->
                syncStock(sn.getVariant().getId())
        );
    }

    // Lấy 1 serial AVAILABLE để gán vào đơn hàng (FIFO)
    public SerialNumber pickForSale(Long variantId) {
        List<SerialNumber> list = serialRepo.findAvailableByVariantId(
                variantId, PageRequest.of(0, 1));
        if (list.isEmpty())
            throw new RuntimeException("Không còn serial khả dụng cho variant này");
        return list.get(0);
    }

    // Đánh dấu đã bán
    @Transactional
    public void markSold(Long serialId) {
        SerialNumber sn = findById(serialId);
        sn.setStatus(SerialNumber.Status.SOLD);
        sn.setSoldAt(LocalDateTime.now());
        serialRepo.save(sn);
        syncStock(sn.getVariant().getId());
    }

    // Sync stock variant = số serial AVAILABLE
    public void syncStock(Long variantId) {
        long available = serialRepo.countByVariantIdAndStatus(variantId, SerialNumber.Status.AVAILABLE);
        productService.updateVariantStock(variantId, (int) available);
    }
}