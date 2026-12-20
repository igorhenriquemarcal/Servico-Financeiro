package br.com.igor.servicofinanceiro.dto;

import java.math.BigDecimal;
import java.time.YearMonth;

import br.com.igor.servicofinanceiro.modelo.Orcamento;

public record OrcamentoResponse(
        Long id,
        Long categoriaId,
        String categoriaNome,
        YearMonth mes,          // sai no JSON como "2026-12"
        BigDecimal limite
) {

    public static OrcamentoResponse de(Orcamento orcamento) {
        return new OrcamentoResponse(orcamento.getId(), orcamento.getCategoria().getId(),
                orcamento.getCategoria().getNome(), orcamento.getMes(), orcamento.getLimite());
    }
}
