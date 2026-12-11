package com.servicehub.api.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    Page<Review> findByRequest_Service_Id(Long serviceId, Pageable pageable);
    boolean existsByRequest_Id(Long requestId);
}
