package br.com.igor.servicofinanceiro.dto;

import br.com.igor.servicofinanceiro.modelo.Categoria;
import br.com.igor.servicofinanceiro.modelo.TipoCategoria;

public record CategoriaResponse(
        Long id,
        String nome,
        TipoCategoria tipo
) {

    public static CategoriaResponse de(Categoria categoria) {
        return new CategoriaResponse(categoria.getId(), categoria.getNome(), categoria.getTipo());
    }
}
