package br.com.igor.servicofinanceiro.seguranca;

import org.springframework.security.oauth2.jwt.Jwt;

// lê o id do usuário escrito na pulseira (o "sub" do token)
public final class UsuarioAtual {

    private UsuarioAtual() {
    }

    public static Long id(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
