package br.com.igor.servicofinanceiro.dto;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

// GET /dashboard?mes=2026-12: tudo o que a página inicial precisa, numa chamada só
public record DashboardResponse(
        YearMonth mes,
        BigDecimal receitas,                  // tudo o que entrou no mês
        BigDecimal despesas,                  // tudo o que saiu no mês
        BigDecimal resultado,                 // receitas - despesas (negativo = gastou mais do que ganhou)
        BigDecimal saldoContas,               // soma do saldo atual de todas as contas (hoje, não só do mês)
        List<GastoPorCategoria> gastosPorCategoria,   // para o gráfico de rosca (maior gasto primeiro)
        List<ResumoMes> evolucao              // para o gráfico de barras (do mais antigo ao mês escolhido)
) {

    // records podem ficar DENTRO de outro record: só fazem sentido como parte do dashboard
    public record GastoPorCategoria(Long categoriaId, String nome, BigDecimal valor, BigDecimal percentual) {
    }

    public record ResumoMes(YearMonth mes, BigDecimal receitas, BigDecimal despesas) {
    }
}
