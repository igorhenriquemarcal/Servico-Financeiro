package br.com.igor.servicofinanceiro.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// POST /auth/redefinir-senha  { "token": "o-valor-do-link", "novaSenha": "uma-senha-boa" }
public record RedefinirSenhaRequest(

        @NotBlank(message = "O token é obrigatório.")
        @Size(max = 100, message = "Token inválido.")
        String token,

        // mesma regra do cadastro (ver NovoUsuarioRequest)
        @NotNull(message = "A nova senha é obrigatória.")
        @Size(min = 8, max = 72, message = "A senha deve ter de 8 a 72 caracteres.")
        String novaSenha
) {
}
