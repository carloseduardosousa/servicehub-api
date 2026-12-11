package com.servicehub.api.web;

import com.servicehub.api.security.AuthPrincipal;
import com.servicehub.api.service.MarketplaceService;
import com.servicehub.api.web.dto.CreateServiceRequest;
import com.servicehub.api.web.dto.ReviewResponse;
import com.servicehub.api.web.dto.ServiceResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/services")
public class ServiceOfferingController {

    private final MarketplaceService marketplace;

    public ServiceOfferingController(MarketplaceService marketplace) {
        this.marketplace = marketplace;
    }

    @PostMapping
    public ResponseEntity<ServiceResponse> create(@Valid @RequestBody CreateServiceRequest request) {
        ServiceResponse created = marketplace.createService(AuthPrincipal.current(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{serviceId}/reviews")
    public Page<ReviewResponse> reviews(@PathVariable Long serviceId, Pageable pageable) {
        return marketplace.reviewsOf(serviceId, pageable);
    }
}
