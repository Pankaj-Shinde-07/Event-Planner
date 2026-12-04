package com.eventplanner.repository;

import com.eventplanner.entity.ListingReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ListingReviewRepository extends JpaRepository<ListingReview, Long> {
    List<ListingReview> findByTargetTypeOrderByCreatedAtDesc(String targetType);
    List<ListingReview> findByTargetTypeAndTargetIdOrderByCreatedAtDesc(String targetType, Long targetId);
}
