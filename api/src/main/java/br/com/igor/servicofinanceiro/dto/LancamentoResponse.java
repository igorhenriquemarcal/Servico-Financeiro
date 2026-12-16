package br.com.igor.servicofinanceiro.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import br.com.igor.servicofinanceiro.modelo.Lancamento;
import br.com.igor.servicofinanceiro.modelo.TipoCategoria;

// já vem com os NOMES da conta e da categoria, para a tela não precisar buscar de novo
public record LancamentoResponse(
        Long id,
        String descricao,
        BigDecimal valor,
        LocalDate data,
        TipoCategoria tipo,
        Long contaId,
        String contaNome,
        Long categoriaId,
        String categoriaNome
) {

    public static LancamentoResponse de(Lancamento lancamento) {
        return new LancamentoResponse(
                lancamento.getId(),
                lancamento.getDescricao(),
                lancamento.getValor(),
                lancamento.getData(),
                lancamento.getTipo(),
                lancamento.getConta().getId(),
                lancamento.getConta().getNome(),
                lancamento.getCategoria().getId(),
                lancamento.getCategoria().getNome());
    }
}
