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
        LocalDateTime criadaEm
) {

    public static ContaResponse de(Conta conta) {
        return new ContaResponse(conta.getId(), conta.getNome(), conta.getTipo(),
                conta.getSaldoInicial(), conta.getCriadaEm());
    }
}
