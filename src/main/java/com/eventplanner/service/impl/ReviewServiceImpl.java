package com.eventplanner.service.impl;

import com.eventplanner.entity.ListingReview;
import com.eventplanner.repository.ListingReviewRepository;
import com.eventplanner.service.ReviewService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class ReviewServiceImpl implements ReviewService {

    private final ListingReviewRepository listingReviewRepository;

    public ReviewServiceImpl(ListingReviewRepository listingReviewRepository) {
        this.listingReviewRepository = listingReviewRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, List<ListingReview>> getReviewsGroupedByTarget(String targetType) {
        Map<Long, List<ListingReview>> grouped = new HashMap<>();
        for (ListingReview review : listingReviewRepository.findByTargetTypeOrderByCreatedAtDesc(targetType)) {
            grouped.computeIfAbsent(review.getTargetId(), k -> new ArrayList<>()).add(review);
        }
        return grouped;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, Double> getAverageRatings(String targetType) {
        Map<Long, List<ListingReview>> grouped = getReviewsGroupedByTarget(targetType);
        Map<Long, Double> averages = new HashMap<>();
        grouped.forEach((id, list) -> {
            double avg = list.stream().mapToInt(ListingReview::getRating).average().orElse(5.0);
            averages.put(id, Math.round(avg * 10.0) / 10.0);
        });
        return averages;
    }

    @Override
    public ListingReview addReview(String targetType, Long targetId, String reviewerName, String reviewerCity, int rating, String comment) {
        String cleanType = targetType == null ? "THEME" : targetType.trim().toUpperCase();
        if (!cleanType.equals("THEME") && !cleanType.equals("DECORATION")) {
            throw new IllegalArgumentException("Invalid review target type.");
        }
        int clampedRating = Math.max(1, Math.min(5, rating));
        String cleanName = (reviewerName == null || reviewerName.isBlank()) ? "Verified Host" : reviewerName.trim();
        String cleanCity = (reviewerCity == null || reviewerCity.isBlank()) ? "Pune" : reviewerCity.trim();
        String cleanComment = comment == null ? "" : comment.trim();
        if (cleanComment.length() < 4) {
            throw new IllegalArgumentException("Please write a short review comment.");
        }
        return listingReviewRepository.save(new ListingReview(cleanType, targetId, cleanName, cleanCity, clampedRating, cleanComment));
    }
}
