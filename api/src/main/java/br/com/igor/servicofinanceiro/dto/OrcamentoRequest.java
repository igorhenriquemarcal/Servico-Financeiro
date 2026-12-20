package br.com.igor.servicofinanceiro.dto;

import java.math.BigDecimal;
import java.time.YearMonth;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// POST /orcamentos e PUT /orcamentos/{id}
// ex.: { "categoriaId": 1, "mes": "2026-12", "limite": 800.00 }
public record OrcamentoRequest(

        @NotNull(message = "A categoria é obrigatória.")
        Long categoriaId,

        @NotNull(message = "O mês é obrigatório (ex.: 2026-12).")
        YearMonth mes,

        @NotNull(message = "O limite é obrigatório.")
        @Positive(message = "O limite deve ser maior que zero.")
        @Digits(integer = 13, fraction = 2, message = "O limite aceita no máximo 2 casas decimais.")
        BigDecimal limite
) {
}
