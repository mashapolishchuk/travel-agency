package com.epam.finaltask.repository;

import com.epam.finaltask.model.Tour;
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

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface TourRepository extends JpaRepository<Tour, UUID>, JpaSpecificationExecutor<Tour> {


    Optional<Tour> getTourById(UUID id);


    @EntityGraph(attributePaths = {"reviews", "reviews.user"})
    Optional<Tour> findWithReviewsById(UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Tour> findWithLockById(UUID id);

    @NullMarked
    Page<Tour> findAll(Specification<Tour> specification, Pageable pageable);


    @Query("select distinct v.tour.id from Voucher v where v.tour.id in :tourIds")
    Set<UUID> tourIdsWithVouchers(@Param("tourIds") Collection<UUID> tourIds);





}
