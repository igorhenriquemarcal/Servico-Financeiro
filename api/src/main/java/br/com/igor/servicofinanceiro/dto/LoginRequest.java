package br.com.igor.servicofinanceiro.dto;

import java.util.Locale;

import jakarta.validation.constraints.NotBlank;

// POST /auth/login
// ex.: { "email": "igor@exemplo.com", "senha": "uma-senha-boa" }
public record LoginRequest(

        @NotBlank(message = "O e-mail é obrigatório.")
        String email,

        @NotBlank(message = "A senha é obrigatória.")
        String senha
) {

    // mesmo padrão do cadastro: " Igor@Exemplo.com " vira "igor@exemplo.com"
    public LoginRequest {
        if (email != null) {
            email = email.trim().toLowerCase(Locale.ROOT);
        }
    }
}
