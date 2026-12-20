package br.com.igor.servicofinanceiro.repositorio;

import java.math.BigDecimal;

// uma linha do "group by categoria": quanto foi gasto em cada categoria num período
public record GastoCategoria(Long categoriaId, BigDecimal gasto) {
}
