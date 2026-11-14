package com.epam.finaltask.repository;

import com.epam.finaltask.model.Review;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ReviewRepository extends JpaRepository<Review, UUID> {

    @EntityGraph(attributePaths = "user")
    List<Review> findAllByTourIdOrderByCreatedAtDesc(UUID tourId);




    @Query("select count(v) > 0 from Voucher v where v.user.id = :userId and v.tour.id = :tourId")
    boolean existsByUserIdAndTourId(
            @Param("userId") UUID userId,
            @Param("tourId") UUID tourId
    );

}
