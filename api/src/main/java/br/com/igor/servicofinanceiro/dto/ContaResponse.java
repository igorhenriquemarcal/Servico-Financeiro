package br.com.igor.servicofinanceiro.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import br.com.igor.servicofinanceiro.modelo.Conta;
import br.com.igor.servicofinanceiro.modelo.TipoConta;

// como a conta aparece no JSON (sem o usuário dono: quem pediu já sabe que é dele)
public record ContaResponse(
        Long id,
        String nome,
        TipoConta tipo,
        BigDecimal saldoInicial,
        BigDecimal saldoAtual,      // saldo inicial + receitas - despesas
        LocalDateTime criadaEm
) {

    // movimento = soma dos lançamentos da conta (receitas positivas, despesas negativas)
    public static ContaResponse de(Conta conta, BigDecimal movimento) {
        return new ContaResponse(conta.getId(), conta.getNome(), conta.getTipo(),
                conta.getSaldoInicial(), conta.getSaldoInicial().add(movimento), conta.getCriadaEm());
    }
}
