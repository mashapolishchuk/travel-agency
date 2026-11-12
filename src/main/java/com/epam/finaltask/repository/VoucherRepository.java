package com.epam.finaltask.repository;

import com.epam.finaltask.model.Voucher;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface VoucherRepository extends JpaRepository<Voucher, UUID> {


    @EntityGraph(attributePaths = "tour")
    List<Voucher> findAllByUserEmailOrderByCreatedAtDesc(String email);


}
