package com.example.demo.module.serial;

import com.example.demo.common.ApiResponse;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/serials")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
public class SerialNumberController {

    private final SerialNumberService serialService;
    private final SerialNumberRepository serialRepo;

    // GET /serials?variantId=&status=&keyword=&page=&size=
    @GetMapping
    public ResponseEntity<ApiResponse<Page<SerialResponse>>> search(
            @RequestParam(required = false) Long   variantId,
            @RequestParam(required = false) Long   laptopId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {

        SerialNumber.Status st = status != null ? SerialNumber.Status.valueOf(status) : null;
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "importedAt"));
        Page<SerialResponse> result = serialService.search(variantId, laptopId, st, keyword, pageable)
                .map(this::toResponse);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // POST /serials/import — nhập 1 serial
    @PostMapping("/import")
    public ResponseEntity<ApiResponse<SerialResponse>> importOne(@RequestBody ImportRequest req) {
        SerialNumber sn = serialService.importOne(req.variantId, req.serialNumber, req.importPrice, req.note);
        return ResponseEntity.ok(ApiResponse.success("Nhập serial thành công", toResponse(sn)));
    }

    // POST /serials/import/batch — nhập nhiều serial cùng lúc
    @PostMapping("/import/batch")
    public ResponseEntity<ApiResponse<Map<String, Object>>> importBatch(@RequestBody BatchImportRequest req) {
        SerialNumberService.BatchImportResult result =
                serialService.importBatch(req.variantId, req.serials, req.importPrice, req.note);

        String message = "Nhập thành công " + result.imported + " serial";
        if (!result.skipped.isEmpty()) {
            message += ". Bỏ qua " + result.skipped.size() + " serial đã tồn tại: "
                    + String.join(", ", result.skipped);
        }

        return ResponseEntity.ok(ApiResponse.success(message,
                Map.of("imported", result.imported, "skipped", result.skipped)));
    }

    // POST /serials/{id}/hold — lock serial tạm (POS giỏ hàng, 15 phút)
    @PostMapping("/{id}/hold")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<Void>> holdSerial(@PathVariable Long id) {
        serialService.holdCartSerial(id);
        return ResponseEntity.ok(ApiResponse.success("Serial đã được giữ chỗ"));
    }

    // DELETE /serials/{id}/hold — release lock tạm
    @DeleteMapping("/{id}/hold")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<Void>> releaseHold(@PathVariable Long id) {
        // Chỉ release nếu holdId = -1 (tạm lock từ giỏ hàng)
        serialService.releaseCartHold(id);
        return ResponseEntity.ok(ApiResponse.success("Đã release"));
    }

    // PATCH /serials/{id}/status
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<SerialResponse>> updateStatus(
            @PathVariable Long id, @RequestBody Map<String, String> body) {
        SerialNumber.Status st = SerialNumber.Status.valueOf(body.get("status"));
        String note = body.get("note");
        SerialNumber sn = serialService.updateStatus(id, st, note);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật thành công", toResponse(sn)));
    }

    // DELETE /serials/{id}
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        serialService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Đã xóa serial"));
    }

    // GET /serials/held?variantId= — lấy serial đang bị hold (để hiện thông báo)
    @GetMapping("/held")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<List<SerialResponse>>> getHeld(
            @RequestParam(required = false) Long variantId) {
        List<SerialNumber> held = serialRepo.findHeldSerials(variantId);
        List<SerialResponse> result = held.stream().map(this::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // POST /serials/check-duplicates — kiểm tra serial đã tồn tại chưa
    @PostMapping("/check-duplicates")
    public ResponseEntity<ApiResponse<List<String>>> checkDuplicates(
            @RequestBody Map<String, List<String>> body) {
        List<String> serials = body.get("serials");
        if (serials == null || serials.isEmpty())
            return ResponseEntity.ok(ApiResponse.success(List.of()));

        List<String> duplicates = serials.stream()
                .map(String::toUpperCase)
                .filter(serialRepo::existsBySerialNumber)
                .collect(java.util.stream.Collectors.toList());

        return ResponseEntity.ok(ApiResponse.success(duplicates));
    }

    // GET /serials/lookup/{serial} — tra cứu serial (bảo hành sau này)
    @GetMapping("/lookup/{serial}")
    public ResponseEntity<ApiResponse<SerialResponse>> lookup(@PathVariable String serial) {
        return ResponseEntity.ok(ApiResponse.success(toResponse(serialService.findBySerial(serial))));
    }

    private SerialResponse toResponse(SerialNumber sn) {
        SerialResponse r = new SerialResponse();
        r.id           = sn.getId();
        r.serialNumber = sn.getSerialNumber();
        r.importPrice  = sn.getImportPrice();
        r.status       = sn.getStatus().name();
        r.note         = sn.getNote();
        r.importedAt   = sn.getImportedAt() != null ? sn.getImportedAt().toString() : null;
        r.soldAt       = sn.getSoldAt()     != null ? sn.getSoldAt().toString()     : null;
        if (sn.getVariant() != null) {
            r.variantId   = sn.getVariant().getId();
            r.variantSku  = sn.getVariant().getSku();
            r.laptopName  = sn.getVariant().getLaptop() != null
                    ? sn.getVariant().getLaptop().getName() : null;
        }
        if (sn.getOrderItem() != null) {
            r.orderId = sn.getOrderItem().getOrder() != null
                    ? sn.getOrderItem().getOrder().getId() : null;
        }
        return r;
    }

    @Getter @Setter
    static class ImportRequest {
        public Long       variantId;
        public String     serialNumber;
        public BigDecimal importPrice;
        public String     note;
    }

    @Getter @Setter
    static class BatchImportRequest {
        public Long         variantId;
        public List<String> serials;
        public BigDecimal   importPrice;
        public String       note;
    }

    @Getter @Setter
    static class SerialResponse {
        public Long       id;
        public String     serialNumber;
        public BigDecimal importPrice;
        public String     status;
        public String     note;
        public String     importedAt;
        public String     soldAt;
        public Long       variantId;
        public String     variantSku;
        public String     laptopName;
        public Long       orderId;
    }
}