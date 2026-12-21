package br.com.igor.servicofinanceiro.seguranca;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

// as regras do "segurança na porta"
@Configuration
public class SegurancaConfig {

    // BCrypt: transforma "minha-senha" em "$2a$10$Xy..." e não tem como voltar.
    // Cada senha ganha um "sal" aleatório, então duas pessoas com a mesma senha têm hashes diferentes.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain regras(HttpSecurity http) throws Exception {
        http
            // 1. QUEM pode entrar ONDE. O Spring lê de cima para baixo e usa a PRIMEIRA regra que bater,
            //    por isso o "anyRequest" fica por último
            .authorizeHttpRequests(regras -> regras
                    // criar conta, fazer login, confirmar o e-mail e recuperar a senha precisam funcionar SEM token, senão ninguém entra
                    .requestMatchers(HttpMethod.POST, "/usuarios", "/auth/login",
                            "/auth/confirmar-email", "/auth/reenviar-confirmacao",
                            "/auth/esqueci-senha", "/auth/redefinir-senha").permitAll()
                    // ferramentas de desenvolvimento: Swagger e console do H2
                    .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/h2-console/**").permitAll()
                    // página de erro padrão do Spring (senão um erro 400 viraria 401)
                    .requestMatchers("/error").permitAll()
                    // todo o resto: só com token válido
                    .anyRequest().authenticated())

            // 2. confere o token que chega no cabeçalho "Authorization: Bearer <token>"
            .oauth2ResourceServer(jwt -> jwt.jwt(Customizer.withDefaults()))

            // 3. STATELESS: a API não guarda sessão. Cada requisição traz a pulseira (token) e é conferida de novo.
            .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // 4. CSRF protege login por COOKIE. Aqui o token vai no cabeçalho, que outro site não consegue enviar
            //    sozinho, então a proteção não é necessária
            .csrf(csrf -> csrf.disable())

            // 5. o console do H2 usa <iframe>; liberamos iframes só do nosso próprio site
            .headers(cabecalhos -> cabecalhos.frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }
}
