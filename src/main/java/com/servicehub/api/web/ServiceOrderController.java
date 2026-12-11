package com.servicehub.api.web;

import com.servicehub.api.security.AuthPrincipal;
import com.servicehub.api.service.MarketplaceService;
import com.servicehub.api.web.dto.CreateOrderRequest;
import com.servicehub.api.web.dto.OrderResponse;
import com.servicehub.api.web.dto.ReviewRequest;
import com.servicehub.api.web.dto.ReviewResponse;
import com.servicehub.api.web.dto.StatusRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/service-requests")
public class ServiceOrderController {

    private final MarketplaceService marketplace;

    public ServiceOrderController(MarketplaceService marketplace) {
        this.marketplace = marketplace;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(marketplace.hire(AuthPrincipal.current(), request));
    }

    @PatchMapping("/{id}/status")
    public OrderResponse changeStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
        return marketplace.changeStatus(AuthPrincipal.current(), id, request.status());
    }

    @PostMapping("/{id}/reviews")
    public ResponseEntity<ReviewResponse> review(@PathVariable Long id, @Valid @RequestBody ReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(marketplace.review(AuthPrincipal.current(), id, request));
    }
}
