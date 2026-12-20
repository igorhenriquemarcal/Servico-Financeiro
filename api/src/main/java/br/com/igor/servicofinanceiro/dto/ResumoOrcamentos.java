package br.com.igor.servicofinanceiro.dto;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

// GET /orcamentos?mes=2026-12: o total do mês em cima e cada orçamento embaixo.
// Os totais contam só as categorias que TÊM orçamento.
public record ResumoOrcamentos(
        YearMonth mes,
        BigDecimal totalLimite,
        BigDecimal totalGasto,
        BigDecimal totalRestante,
        BigDecimal percentual,
        List<OrcamentoResponse> orcamentos
) {

    public static ResumoOrcamentos de(YearMonth mes, List<OrcamentoResponse> orcamentos) {
        // reduce: começa do ZERO e vai somando um por um
        BigDecimal limite = orcamentos.stream().map(OrcamentoResponse::limite).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal gasto = orcamentos.stream().map(OrcamentoResponse::gasto).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new ResumoOrcamentos(mes, limite, gasto, limite.subtract(gasto),
                OrcamentoResponse.percentual(gasto, limite), orcamentos);
    }
}
