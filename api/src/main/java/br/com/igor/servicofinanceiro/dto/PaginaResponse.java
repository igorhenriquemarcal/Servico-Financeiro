package br.com.igor.servicofinanceiro.dto;

import java.util.List;
import java.util.function.Function;

import org.springframework.data.domain.Page;

// uma "página" de resultados, num formato simples para a tela montar os botões ‹ 1 2 3 ›
// <T> = "genérico": serve para página de lançamentos, de contas, do que for
public record PaginaResponse<T>(
        List<T> conteudo,
        int pagina,            // começa em 0
        int tamanho,           // quantos itens por página
        long totalElementos,   // quantos existem no total (com os filtros)
        int totalPaginas
) {

    // converte a Page do Spring (de entidades) em PaginaResponse (de DTOs)
    public static <E, T> PaginaResponse<T> de(Page<E> pagina, Function<E, T> conversor) {
        return new PaginaResponse<>(
                pagina.getContent().stream().map(conversor).toList(),
                pagina.getNumber(),
                pagina.getSize(),
                pagina.getTotalElements(),
                pagina.getTotalPages());
    }
}
