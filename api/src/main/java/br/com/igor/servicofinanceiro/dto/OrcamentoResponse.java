package br.com.igor.servicofinanceiro.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;

import br.com.igor.servicofinanceiro.modelo.Orcamento;

// ex.: Alimentação, 2026-12, limite 800, gasto 680, restante 120, percentual 85.0
public record OrcamentoResponse(
        Long id,
        Long categoriaId,
        String categoriaNome,
        YearMonth mes,          // sai no JSON como "2026-12"
        BigDecimal limite,
        BigDecimal gasto,       // soma das despesas da categoria no mês
        BigDecimal restante,    // limite - gasto (negativo = estourou)
        BigDecimal percentual   // quanto do limite já foi usado: 85.0 = 85%
) {

    public static OrcamentoResponse de(Orcamento orcamento, BigDecimal gasto) {
        return new OrcamentoResponse(orcamento.getId(), orcamento.getCategoria().getId(),
                orcamento.getCategoria().getNome(), orcamento.getMes(), orcamento.getLimite(),
                gasto, orcamento.getLimite().subtract(gasto), percentual(gasto, orcamento.getLimite()));
    }

    // gasto / limite * 100, com 1 casa decimal. Com BigDecimal a divisão PRECISA dizer
    // quantas casas e como arredondar: 1/3 não tem fim e daria erro (ArithmeticException).
    static BigDecimal percentual(BigDecimal gasto, BigDecimal limite) {
        if (limite.signum() == 0) {
            return BigDecimal.ZERO;
        }
        return gasto.multiply(BigDecimal.valueOf(100)).divide(limite, 1, RoundingMode.HALF_UP);
    }
}
