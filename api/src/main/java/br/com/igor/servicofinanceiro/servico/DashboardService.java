package br.com.igor.servicofinanceiro.servico;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.igor.servicofinanceiro.dto.ContaResponse;
import br.com.igor.servicofinanceiro.dto.DashboardResponse;
import br.com.igor.servicofinanceiro.dto.DashboardResponse.GastoPorCategoria;
import br.com.igor.servicofinanceiro.dto.DashboardResponse.ResumoMes;
import br.com.igor.servicofinanceiro.excecao.ParametroInvalidoException;
import br.com.igor.servicofinanceiro.modelo.TipoCategoria;
import br.com.igor.servicofinanceiro.repositorio.LancamentoRepository;
import br.com.igor.servicofinanceiro.repositorio.TotalCategoria;
import br.com.igor.servicofinanceiro.repositorio.TotalMes;

// a cozinha do dashboard: só LÊ e junta números que os outros já guardam
@Service
public class DashboardService {

    // quantos meses o gráfico de evolução mostra (contando o mês escolhido): padrão e máximo
    public static final int MESES_PADRAO = 6;
    static final int MESES_MAXIMO = 12;

    private final LancamentoRepository lancamentoRepository;
    private final ContaService contaService;

    public DashboardService(LancamentoRepository lancamentoRepository, ContaService contaService) {
        this.lancamentoRepository = lancamentoRepository;
        this.contaService = contaService;
    }

    @Transactional(readOnly = true)
    public DashboardResponse montar(Long usuarioId, YearMonth mes, int meses) {
        if (meses < 1 || meses > MESES_MAXIMO) {
            throw new ParametroInvalidoException(
                    "Período inválido em \"meses\": use um número de 1 a " + MESES_MAXIMO + ".");
        }

        // 1) totais do mês por categoria (uma consulta)
        List<TotalCategoria> categorias = lancamentoRepository
                .totalPorCategoria(usuarioId, mes.atDay(1), mes.atEndOfMonth());

        BigDecimal receitas = somar(categorias, TipoCategoria.RECEITA);
        BigDecimal despesas = somar(categorias, TipoCategoria.DESPESA);

        // só as despesas vão para o gráfico de rosca; já vêm do banco do maior para o menor
        List<GastoPorCategoria> gastos = categorias.stream()
                .filter(c -> c.tipo() == TipoCategoria.DESPESA)
                .map(c -> new GastoPorCategoria(c.categoriaId(), c.nome(), c.total(), percentual(c.total(), despesas)))
                .toList();

        // 2) saldo de todas as contas (reaproveita a conta que a tela de contas já faz)
        BigDecimal saldoContas = contaService.listar(usuarioId).stream()
                .map(ContaResponse::saldoAtual)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new DashboardResponse(mes, receitas, despesas, receitas.subtract(despesas), saldoContas,
                gastos, evolucao(usuarioId, mes, meses));
    }

    // 3) os últimos meses (uma consulta), completando com zero os meses sem lançamento
    private List<ResumoMes> evolucao(Long usuarioId, YearMonth ate, int quantidade) {
        YearMonth desde = ate.minusMonths(quantidade - 1);

        // "2026-12|DESPESA" -> 880.55 : um Map para achar rápido o total de cada mês e tipo
        Map<String, BigDecimal> totais = new HashMap<>();
        for (TotalMes t : lancamentoRepository.totalPorMes(usuarioId, desde.atDay(1), ate.atEndOfMonth())) {
            totais.put(YearMonth.of(t.ano(), t.mes()) + "|" + t.tipo(), t.total());
        }

        List<ResumoMes> meses = new ArrayList<>();
        for (YearMonth m = desde; !m.isAfter(ate); m = m.plusMonths(1)) {
            meses.add(new ResumoMes(m,
                    totais.getOrDefault(m + "|" + TipoCategoria.RECEITA, BigDecimal.ZERO),
                    totais.getOrDefault(m + "|" + TipoCategoria.DESPESA, BigDecimal.ZERO)));
        }
        return meses;
    }

    private BigDecimal somar(List<TotalCategoria> categorias, TipoCategoria tipo) {
        return categorias.stream()
                .filter(c -> c.tipo() == tipo)
                .map(TotalCategoria::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // parte / total * 100, com 1 casa (ex.: 77.3 = 77,3% das despesas do mês)
    private BigDecimal percentual(BigDecimal parte, BigDecimal total) {
        if (total.signum() == 0) {
            return BigDecimal.ZERO;
        }
        return parte.multiply(BigDecimal.valueOf(100)).divide(total, 1, RoundingMode.HALF_UP);
    }
}
