package br.com.igor.servicofinanceiro.servico;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.igor.servicofinanceiro.excecao.LinkInvalidoException;
import br.com.igor.servicofinanceiro.modelo.TipoToken;
import br.com.igor.servicofinanceiro.modelo.TokenUsuario;
import br.com.igor.servicofinanceiro.modelo.Usuario;
import br.com.igor.servicofinanceiro.repositorio.TokenUsuarioRepository;

// a "bilheteria dos links": cria os ingressos de uso único dos e-mails e confere quando voltam
@Service
public class TokenUsuarioService {

    // SecureRandom: sorteio feito para segurança (o Random comum dá para adivinhar)
    private static final SecureRandom SORTEIO = new SecureRandom();

    private final TokenUsuarioRepository tokenRepository;

    public TokenUsuarioService(TokenUsuarioRepository tokenRepository) {
        this.tokenRepository = tokenRepository;
    }

    // cria um token novo e devolve o valor que vai no link. O banco só fica com o hash.
    @Transactional
    public String gerar(Usuario usuario, TipoToken tipo, Duration validade) {
        // só o link mais novo vale: apaga os antigos do mesmo tipo
        tokenRepository.apagarDoUsuario(usuario.getId(), tipo);

        // 32 bytes sorteados = 256 bits: impossível de adivinhar tentando
        byte[] bytes = new byte[32];
        SORTEIO.nextBytes(bytes);
        // Base64 "url": só letras, números, "-" e "_", então cabe num link sem precisar de escape
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        tokenRepository.save(new TokenUsuario(usuario, tipo, hash(token), LocalDateTime.now().plus(validade)));
        return token;
    }

    // confere o token que voltou no link e o "rasga" (marca como usado). Devolve de quem ele era.
    @Transactional
    public Usuario consumir(String token, TipoToken tipo) {
        LocalDateTime agora = LocalDateTime.now();
        TokenUsuario encontrado = tokenRepository.findByHashAndTipo(hash(token), tipo)
                .filter(t -> t.valido(agora))
                .orElseThrow(LinkInvalidoException::new);
        encontrado.usar(agora);
        return encontrado.getUsuario();
    }

    // mandou um link desse tipo há menos de "intervalo"?
    @Transactional(readOnly = true)
    public boolean enviadoHaPouco(Usuario usuario, TipoToken tipo, Duration intervalo) {
        return tokenRepository.existsByUsuarioIdAndTipoAndCriadoEmAfter(
                usuario.getId(), tipo, LocalDateTime.now().minus(intervalo));
    }

    // SHA-256: "impressão digital" do token. Rápido de calcular, impossível de desfazer.
    // (Aqui não precisa do BCrypt lento: o token já é sorteado e enorme, não dá para chutar.)
    static String hash(String token) {
        try {
            byte[] digital = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digital);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 não disponível", e);   // nunca acontece: todo Java tem
        }
    }
}
