package br.com.igor.servicofinanceiro.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

// ensina o Spring a criar UM "triturador de senhas" e entregar para quem pedir (injeção de dependência)
@Configuration
public class SenhaConfig {

    // BCrypt: transforma "minha-senha" em "$2a$10$Xy..." e não tem como voltar.
    // No login, ele tritura a senha digitada de novo e compara os dois resultados.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
