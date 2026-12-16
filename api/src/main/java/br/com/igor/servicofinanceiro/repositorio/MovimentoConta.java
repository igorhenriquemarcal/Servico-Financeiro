package br.com.igor.servicofinanceiro.repositorio;

import java.math.BigDecimal;

// resultado da soma feita pelo banco: "a conta X teve um movimento de +R$ 2.950,00"
// (receitas somam, despesas subtraem). Não é uma tabela, só o formato da resposta da consulta.
public record MovimentoConta(Long contaId, BigDecimal movimento) {
}
