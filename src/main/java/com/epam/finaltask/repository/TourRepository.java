package com.epam.finaltask.repository;

import com.epam.finaltask.model.Tour;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface TourRepository extends JpaRepository<Tour, UUID>, JpaSpecificationExecutor<Tour> {

    //todo: try to remove it (it should be available by default)
    Page<Tour> findAll(Specification<Tour> specification, Pageable pageable);
}
