package com.servicehub.api.web.dto;

import com.servicehub.api.domain.ServiceCategory;
import com.servicehub.api.domain.ServiceOffering;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ServiceResponse(
        Long id,
        String title,
        String description,
        BigDecimal price,
        ServiceCategory category,
        boolean active,
        Long providerId,
        String providerName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ServiceResponse from(ServiceOffering service) {
        return new ServiceResponse(
                service.getId(), service.getTitle(), service.getDescription(), service.getPrice(),
                service.getCategory(), service.isActive(), service.getProvider().getId(),
                service.getProvider().getFullName(), service.getCreatedAt(), service.getUpdatedAt());
    }
}
