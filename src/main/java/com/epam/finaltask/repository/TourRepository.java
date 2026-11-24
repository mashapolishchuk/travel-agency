package com.epam.finaltask.repository;

import com.epam.finaltask.model.Tour;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface TourRepository extends JpaRepository<Tour, UUID>, JpaSpecificationExecutor<Tour> {


    Optional<Tour> getTourById(UUID id);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Tour> findWithLockById(UUID id);



//    @Query(value = "select t from Tour t left join fetch t.vouchers")
//    Page<Tour> findAllToursWithAllData(Pageable pageable);


    //TODO: Fix n + 1
    Page<Tour> findAll(Specification<Tour> specification, Pageable pageable);





}
