package br.com.igor.servicofinanceiro.dto;

import java.util.Locale;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// POST /usuarios
// ex.: { "nome": "Igor", "email": "igor@exemplo.com", "senha": "uma-senha-boa" }
public record NovoUsuarioRequest(

        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 100, message = "O nome pode ter no máximo 100 caracteres.")
        String nome,

        @NotBlank(message = "O e-mail é obrigatório.")
        @Email(message = "E-mail inválido.")
        @Size(max = 150, message = "O e-mail pode ter no máximo 150 caracteres.")
        String email,

        @NotNull(message = "A senha é obrigatória.")
        @Size(min = 8, max = 72, message = "A senha deve ter de 8 a 72 caracteres.")   // 72: limite do BCrypt
        String senha
) {

    // construtor compacto do record: roda assim que o JSON vira objeto, ANTES do @Valid conferir.
    // " Igor@Exemplo.com " e "igor@exemplo.com" são o mesmo e-mail, então padroniza aqui.
    public NovoUsuarioRequest {
        if (nome != null) {
            nome = nome.trim();
        }
        if (email != null) {
            email = email.trim().toLowerCase(Locale.ROOT);
        }
    }
}
