package com.servicehub.api.security;

import com.servicehub.api.domain.Role;
import com.servicehub.api.web.error.ApiProblemException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public record AuthPrincipal(Long id, String email, Role role) {

    public static AuthPrincipal current() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthPrincipal principal)) {
            throw ApiProblemException.unauthorized("Token ausente ou inválido.");
        }
        return principal;
    }
}
