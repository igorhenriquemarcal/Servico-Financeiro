package br.com.igor.servicofinanceiro.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import br.com.igor.servicofinanceiro.modelo.TipoCategoria;

// POST /categorias e PUT /categorias/{id}
// ex.: { "nome": "Pets", "tipo": "DESPESA" }
public record CategoriaRequest(

        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 60, message = "O nome pode ter no máximo 60 caracteres.")
        String nome,

        @NotNull(message = "O tipo é obrigatório (DESPESA ou RECEITA).")
        TipoCategoria tipo
) {

    public CategoriaRequest {
        if (nome != null) {
            nome = nome.trim();
        }
    }
}
