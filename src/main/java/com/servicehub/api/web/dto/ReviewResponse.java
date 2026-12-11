package com.servicehub.api.web.dto;

import com.servicehub.api.domain.Review;

import java.time.LocalDateTime;

public record ReviewResponse(
        Long id,
        Long requestId,
        Long serviceId,
        Long reviewerId,
        String reviewerName,
        int rating,
        String comment,
        LocalDateTime createdAt
) {
    public static ReviewResponse from(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getRequest().getId(),
                review.getRequest().getService().getId(),
                review.getReviewer().getId(),
                review.getReviewer().getFullName(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt());
    }
}
