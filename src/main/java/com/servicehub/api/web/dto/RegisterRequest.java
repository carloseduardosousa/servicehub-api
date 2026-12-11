package com.servicehub.api.web.dto;

import com.servicehub.api.domain.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "informe o nome")
        @Size(min = 2, max = 100, message = "o nome deve ter de 2 a 100 caracteres")
        String fullName,
        @NotBlank(message = "informe o e-mail")
        @Email(message = "e-mail inválido")
        @Size(max = 255, message = "o e-mail deve ter no máximo 255 caracteres")
        String email,
        @NotBlank(message = "informe a senha")
        @Size(min = 8, max = 72, message = "a senha deve ter de 8 a 72 caracteres")
        @Pattern(regexp = "^(?=.*[A-Z])(?=.*\\d).+$", message = "a senha precisa de uma letra maiúscula e um número")
        String password,
        @NotNull(message = "informe o papel")
        Role role
) {}
