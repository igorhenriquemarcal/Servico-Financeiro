package br.com.igor.servicofinanceiro.seguranca;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

// a "máquina de pulseiras": quem FABRICA (encoder) e quem CONFERE (decoder) os tokens.
// Os dois usam a mesma chave secreta: só quem tem a chave consegue fazer uma pulseira que passe na conferência.
@Configuration
public class JwtConfig {

    // quem emitiu o token. O decoder recusa tokens com outro emissor.
    public static final String EMISSOR = "servico-financeiro";

    private static final Logger log = LoggerFactory.getLogger(JwtConfig.class);

    @Bean
    public SecretKey chaveJwt(@Value("${app.jwt.segredo}") String segredo) {
        if (segredo == null || segredo.isBlank()) {
            // sem JWT_SEGREDO: sorteia 32 bytes aleatórios (vale só enquanto a API estiver ligada)
            byte[] aleatorio = new byte[32];
            new SecureRandom().nextBytes(aleatorio);
            log.warn("JWT_SEGREDO não definido: usando um segredo aleatório. "
                    + "Os tokens deixam de valer quando a API reiniciar.");
            return new SecretKeySpec(aleatorio, "HmacSHA256");
        }

        byte[] bytes = segredo.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            // HS256 exige pelo menos 256 bits (32 bytes): segredo curto é fácil de adivinhar
            throw new IllegalStateException("JWT_SEGREDO precisa ter pelo menos 32 caracteres.");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey chaveJwt) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(chaveJwt));
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey chaveJwt) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(chaveJwt)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        // confere a validade (exp) E se fomos nós que emitimos (iss)
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(EMISSOR));
        return decoder;
    }
}
