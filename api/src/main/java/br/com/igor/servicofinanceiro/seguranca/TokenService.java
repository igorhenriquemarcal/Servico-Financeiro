package br.com.igor.servicofinanceiro.seguranca;

import java.time.Duration;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import br.com.igor.servicofinanceiro.dto.TokenResponse;
import br.com.igor.servicofinanceiro.modelo.Usuario;

// fabrica a pulseira (token JWT) de quem acabou de fazer login
@Service
public class TokenService {

    private final JwtEncoder jwtEncoder;
    private final Duration validade;

    public TokenService(JwtEncoder jwtEncoder, @Value("${app.jwt.validade}") Duration validade) {
        this.jwtEncoder = jwtEncoder;
        this.validade = validade;
    }

    public TokenResponse gerar(Usuario usuario) {
        Instant agora = Instant.now();
        Instant expiraEm = agora.plus(validade);

        // as "claims" são o que vai escrito na pulseira. ATENÇÃO: qualquer um consegue LER (é só Base64),
        // então nada de senha ou dado sensível aqui. A assinatura só garante que ninguém ALTEROU.
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(JwtConfig.EMISSOR)
                .subject(usuario.getId().toString())   // "de quem é": o id do usuário
                .issuedAt(agora)
                .expiresAt(expiraEm)
                .claim("nome", usuario.getNome())
                .build();

        JwsHeader cabecalho = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(cabecalho, claims)).getTokenValue();

        return new TokenResponse(token, "Bearer", expiraEm);
    }
}
