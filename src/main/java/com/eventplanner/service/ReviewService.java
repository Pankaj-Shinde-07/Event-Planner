package com.eventplanner.service;

import com.eventplanner.entity.ListingReview;

import java.util.List;
import java.util.Map;

public interface ReviewService {
    Map<Long, List<ListingReview>> getReviewsGroupedByTarget(String targetType);
    Map<Long, Double> getAverageRatings(String targetType);
    ListingReview addReview(String targetType, Long targetId, String reviewerName, String reviewerCity, int rating, String comment);
}
