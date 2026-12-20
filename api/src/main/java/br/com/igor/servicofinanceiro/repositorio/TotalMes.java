package br.com.igor.servicofinanceiro.repositorio;

import java.math.BigDecimal;

import br.com.igor.servicofinanceiro.modelo.TipoCategoria;

// uma linha do "group by ano, mês, tipo": em 12/2026 as DESPESAS somaram R$ 880,55
public record TotalMes(Integer ano, Integer mes, TipoCategoria tipo, BigDecimal total) {
}
