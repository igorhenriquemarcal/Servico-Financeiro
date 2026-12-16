package br.com.igor.servicofinanceiro.dto;

import java.time.LocalDate;
import java.time.YearMonth;

import br.com.igor.servicofinanceiro.modelo.TipoCategoria;

// os filtros que chegam pela URL: GET /lancamentos?mes=2026-12&contaId=1&categoriaId=3&tipo=DESPESA
// O Spring monta este record sozinho a partir dos "?nome=valor". Todos são opcionais (podem vir null).
public record FiltroLancamentos(
        YearMonth mes,          // "2026-12" = dezembro de 2026
        Long contaId,
        Long categoriaId,
        TipoCategoria tipo
) {

    // primeiro dia do mês (ou null = sem limite)
    public LocalDate inicio() {
        return (mes == null) ? null : mes.atDay(1);
    }

    // último dia do mês: atEndOfMonth() já sabe que fevereiro tem 28 ou 29 dias
    public LocalDate fim() {
        return (mes == null) ? null : mes.atEndOfMonth();
    }
}
