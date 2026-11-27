package com.epam.finaltask.repository;

import com.epam.finaltask.model.Voucher;
import com.epam.finaltask.model.enums.VoucherStatus;
import jakarta.persistence.LockModeType;
import org.jspecify.annotations.NullMarked;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VoucherRepository extends JpaRepository<Voucher, UUID>, JpaSpecificationExecutor<Voucher> {


    @EntityGraph(attributePaths = "tour")
    List<Voucher> findAllByUserEmailOrderByCreatedAtDesc(String email);

    @Override
    @NullMarked
    @EntityGraph(attributePaths = {"user", "tour"})
    Page<Voucher> findAll(Specification<Voucher> spec, Pageable pageable);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Voucher v where v.id = :id")
    Optional<Voucher> findByIdForUpdate(@Param("id") UUID id);

    long countByStatus(VoucherStatus status);


    @Query("select count(v) > 0 from Voucher v " +
            "where v.user.email = :email " +
            "and v.tour.id = :tourId " +
            "and v.status = :status " +
            "and v.evictionDate < :evictionDate")
    boolean hasVoucherForLeavingReview(
            @Param("email") String email,
            @Param("tourId") UUID tourId,
            @Param("status") VoucherStatus status,
            @Param("evictionDate") LocalDate evictionDate);
}
