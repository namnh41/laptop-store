package com.example.demo.module.serial;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SerialNumberRepository extends JpaRepository<SerialNumber, Long> {

    boolean existsBySerialNumber(String serialNumber);

    Optional<SerialNumber> findBySerialNumber(String serialNumber);

    List<SerialNumber> findByVariantIdAndStatus(Long variantId, SerialNumber.Status status);

    long countByVariantIdAndStatus(Long variantId, SerialNumber.Status status);

    @Query("SELECT s FROM SerialNumber s JOIN s.variant v JOIN v.laptop l WHERE " +
            "(:variantId IS NULL OR v.id = :variantId) AND " +
            "(:laptopId IS NULL OR l.id = :laptopId) AND " +
            "(:status IS NULL OR s.status = :status) AND " +
            "(s.status <> 'AVAILABLE' OR s.holdId IS NULL) AND " +
            "(:keyword IS NULL OR LOWER(s.serialNumber) LIKE LOWER(CONCAT('%',:keyword,'%')) " +
            "OR LOWER(l.name) LIKE LOWER(CONCAT('%',:keyword,'%')))")
    Page<SerialNumber> search(
            @Param("variantId") Long variantId,
            @Param("laptopId")  Long laptopId,
            @Param("status")    SerialNumber.Status status,
            @Param("keyword")   String keyword,
            Pageable pageable);


    List<SerialNumber> findByHoldId(Long holdId);

    // Cart holds đã hết hạn
    @Query("SELECT s FROM SerialNumber s WHERE s.holdId = -1 AND s.cartHoldExpiresAt IS NOT NULL AND s.cartHoldExpiresAt <= :now")
    List<SerialNumber> findExpiredCartHolds(@Param("now") java.time.LocalDateTime now);

    // Lấy serial đang bị hold (holdId IS NOT NULL)
    @Query("SELECT s FROM SerialNumber s WHERE s.status = 'AVAILABLE' AND s.holdId IS NOT NULL " +
            "AND (:variantId IS NULL OR s.variant.id = :variantId)")
    List<SerialNumber> findHeldSerials(@Param("variantId") Long variantId);
    // Lấy 1 serial AVAILABLE để bán (POS / checkout)
    @Query("SELECT s FROM SerialNumber s WHERE s.variant.id = :variantId " +
            "AND s.status = 'AVAILABLE' AND s.holdId IS NULL ORDER BY s.importedAt ASC")
    List<SerialNumber> findAvailableByVariantId(@Param("variantId") Long variantId, Pageable pageable);
}