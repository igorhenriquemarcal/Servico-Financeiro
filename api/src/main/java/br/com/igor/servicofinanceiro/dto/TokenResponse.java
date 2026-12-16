package br.com.igor.servicofinanceiro.dto;

import java.time.Instant;

// resposta do login. O site guarda o "token" e manda em todas as próximas requisições:
// Authorization: Bearer <token>
public record TokenResponse(
        String token,
        String tipo,
        Instant expiraEm
) {
}
