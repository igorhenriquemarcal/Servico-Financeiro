package br.com.igor.servicofinanceiro.dto;

import java.util.Locale;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

// pedidos que só levam um e-mail: POST /auth/reenviar-confirmacao  { "email": "igor@exemplo.com" }
public record EmailRequest(

        @NotBlank(message = "O e-mail é obrigatório.")
        @Email(message = "E-mail inválido.")
        String email
) {

    // mesmo padrão do cadastro e do login
    public EmailRequest {
        if (email != null) {
            email = email.trim().toLowerCase(Locale.ROOT);
        }
    }
}
