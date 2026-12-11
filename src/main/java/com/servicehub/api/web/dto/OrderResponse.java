package com.servicehub.api.web.dto;

import com.servicehub.api.domain.RequestStatus;
import com.servicehub.api.domain.ServiceOrder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderResponse(
        Long id,
        Long serviceId,
        String serviceTitle,
        Long clientId,
        String clientName,
        Long providerId,
        RequestStatus status,
        BigDecimal totalPrice,
        LocalDateTime scheduledAt,
        String notes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static OrderResponse from(ServiceOrder order) {
        return new OrderResponse(
                order.getId(),
                order.getService().getId(),
                order.getService().getTitle(),
                order.getClient().getId(),
                order.getClient().getFullName(),
                order.getService().getProvider().getId(),
                order.getStatus(),
                order.getTotalPrice(),
                order.getScheduledAt(),
                order.getNotes(),
                order.getCreatedAt(),
                order.getUpdatedAt());
    }
}
