package br.com.igor.servicofinanceiro.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

// POST /lancamentos e PUT /lancamentos/{id}
// ex.: { "descricao": "Mercado", "valor": 50.00, "data": "2026-12-10", "contaId": 1, "categoriaId": 1 }
public record LancamentoRequest(

        @NotBlank(message = "A descrição é obrigatória.")
        @Size(max = 150, message = "A descrição pode ter no máximo 150 caracteres.")
        String descricao,

        // sempre positivo: "gasto" ou "ganho" quem decide é a categoria
        @NotNull(message = "O valor é obrigatório.")
        @Positive(message = "O valor deve ser maior que zero.")
        @Digits(integer = 13, fraction = 2, message = "O valor aceita no máximo 2 casas decimais.")
        BigDecimal valor,

        // opcional: se não vier, usa a data de hoje (vai ser útil no WhatsApp: "gastei 50 no mercado")
        LocalDate data,

        @NotNull(message = "A conta é obrigatória.")
        Long contaId,

        @NotNull(message = "A categoria é obrigatória.")
        Long categoriaId
) {

    public LancamentoRequest {
        if (descricao != null) {
            descricao = descricao.trim();
        }
        if (data == null) {
            data = LocalDate.now();
        }
    }
}
