package com.servicehub.api.web.dto;

import com.servicehub.api.domain.RequestStatus;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull(message = "informe o status") RequestStatus status) {}
