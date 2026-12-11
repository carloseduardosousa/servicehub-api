package com.servicehub.api.service;

import com.servicehub.api.domain.Role;
import com.servicehub.api.domain.UserAccount;
import com.servicehub.api.domain.UserAccountRepository;
import com.servicehub.api.security.JwtService;
import com.servicehub.api.web.dto.LoginRequest;
import com.servicehub.api.web.dto.RegisterRequest;
import com.servicehub.api.web.dto.TokenResponse;
import com.servicehub.api.web.dto.UserResponse;
import com.servicehub.api.web.error.ApiProblemException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AccountService {

    private final UserAccountRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AccountService(UserAccountRepository users, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (request.role() == Role.ADMIN) {
            throw ApiProblemException.forbidden("O papel ADMIN não pode ser escolhido no cadastro público.");
        }
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmail(email)) {
            throw ApiProblemException.conflict(
                    "duplicate-email",
                    "E-mail já cadastrado",
                    "Já existe uma conta com este e-mail.");
        }
        UserAccount user = new UserAccount();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        user.setActive(true);
        return UserResponse.from(users.save(user));
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        UserAccount user = users.findByEmail(email)
                .filter(UserAccount::isActive)
                .filter(found -> passwordEncoder.matches(request.password(), found.getPasswordHash()))
                .orElseThrow(() -> ApiProblemException.unauthorized("E-mail ou senha inválidos."));
        return new TokenResponse(jwtService.issue(user.getId()), "Bearer", jwtService.expirationSeconds());
    }
}
