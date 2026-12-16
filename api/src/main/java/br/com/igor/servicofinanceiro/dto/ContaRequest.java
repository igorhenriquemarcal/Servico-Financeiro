package br.com.igor.servicofinanceiro.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import br.com.igor.servicofinanceiro.modelo.TipoConta;

// POST /contas e PUT /contas/{id}
// ex.: { "nome": "Nubank", "tipo": "CONTA_CORRENTE", "saldoInicial": 1500.00 }
public record ContaRequest(

        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 100, message = "O nome pode ter no máximo 100 caracteres.")
        String nome,

        @NotNull(message = "O tipo é obrigatório (CONTA_CORRENTE, POUPANCA, CARTAO_CREDITO ou DINHEIRO).")
        TipoConta tipo,

        // opcional: se não vier, começa com zero. Pode ser negativo (ex.: conta no cheque especial)
        @Digits(integer = 13, fraction = 2, message = "O saldo inicial aceita no máximo 2 casas decimais.")
        BigDecimal saldoInicial
) {

    public ContaRequest {
        if (nome != null) {
            nome = nome.trim();
        }
        if (saldoInicial == null) {
            saldoInicial = BigDecimal.ZERO;
        }
    }
}
