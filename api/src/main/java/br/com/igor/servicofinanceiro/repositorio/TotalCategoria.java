package br.com.igor.servicofinanceiro.repositorio;

import java.math.BigDecimal;

import br.com.igor.servicofinanceiro.modelo.TipoCategoria;

// uma linha do "group by categoria" do dashboard: Alimentação (DESPESA) somou R$ 680,55 no mês
public record TotalCategoria(Long categoriaId, String nome, TipoCategoria tipo, BigDecimal total) {
}
