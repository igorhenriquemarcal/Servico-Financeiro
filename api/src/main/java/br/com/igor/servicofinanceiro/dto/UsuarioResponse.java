package br.com.igor.servicofinanceiro.dto;

import java.time.LocalDateTime;

import br.com.igor.servicofinanceiro.modelo.Usuario;

// como o usuário aparece no JSON: SEM o hash da senha (é por isso que nunca devolvemos a entidade direto)
public record UsuarioResponse(
        Long id,
        String nome,
        String email,
        LocalDateTime criadoEm,
        boolean emailConfirmado
) {

    public static UsuarioResponse de(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNome(), usuario.getEmail(), usuario.getCriadoEm(),
                usuario.isEmailConfirmado());
    }
}
