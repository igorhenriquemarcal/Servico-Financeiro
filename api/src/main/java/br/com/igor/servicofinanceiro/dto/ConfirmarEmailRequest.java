package br.com.igor.servicofinanceiro.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// POST /auth/confirmar-email  { "token": "o-valor-que-veio-no-link" }
public record ConfirmarEmailRequest(

        @NotBlank(message = "O token é obrigatório.")
        @Size(max = 100, message = "Token inválido.")
        String token
) {
}
