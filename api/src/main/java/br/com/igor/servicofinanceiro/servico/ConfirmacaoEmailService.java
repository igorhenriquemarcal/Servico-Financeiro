package br.com.igor.servicofinanceiro.servico;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.igor.servicofinanceiro.modelo.TipoToken;
import br.com.igor.servicofinanceiro.modelo.Usuario;
import br.com.igor.servicofinanceiro.repositorio.UsuarioRepository;

// confirmação de cadastro: manda o link, confere quando a pessoa clica, e reenvia quando pedem
@Service
public class ConfirmacaoEmailService {

    private static final Logger log = LoggerFactory.getLogger(ConfirmacaoEmailService.class);

    // pedir "reenviar" de novo antes disso não manda outro e-mail
    private static final Duration INTERVALO_REENVIO = Duration.ofMinutes(1);

    private final TokenUsuarioService tokenService;
    private final EmailService emailService;
    private final UsuarioRepository usuarioRepository;
    private final Duration validade;

    public ConfirmacaoEmailService(TokenUsuarioService tokenService, EmailService emailService,
                                   UsuarioRepository usuarioRepository,
                                   @Value("${app.email.confirmacao-validade}") Duration validade) {
        this.tokenService = tokenService;
        this.emailService = emailService;
        this.usuarioRepository = usuarioRepository;
        this.validade = validade;
    }

    // gera o link e manda o e-mail. Se o servidor de e-mail falhar, NÃO desfaz o cadastro:
    // a pessoa pode pedir "reenviar" depois. Só registramos o erro no log.
    @Transactional
    public void enviar(Usuario usuario) {
        String token = tokenService.gerar(usuario, TipoToken.CONFIRMACAO_EMAIL, validade);
        try {
            emailService.enviarComBotao(usuario.getEmail(), "Confirme seu e-mail",
                    "Olá, " + primeiroNome(usuario) + "!",
                    "Falta só um passo: confirme seu e-mail para começar a usar o Serviço Financeiro. "
                            + "O link vale por " + validade.toHours() + " horas.",
                    "Confirmar e-mail",
                    emailService.link("/confirmar-email?token=" + token));
        } catch (MailException e) {
            log.warn("Não foi possível enviar a confirmação para {}: {}", usuario.getEmail(), e.getMessage());
        }
    }

    // a pessoa clicou no link
    @Transactional
    public void confirmar(String token) {
        Usuario usuario = tokenService.consumir(token, TipoToken.CONFIRMACAO_EMAIL);
        usuario.confirmarEmail();   // o JPA percebe a mudança e grava sozinho no fim da transação
    }

    // "não recebi o e-mail": manda de novo, mas SEM contar se o e-mail existe
    // (a resposta da API é sempre a mesma, para ninguém descobrir quem tem conta)
    @Transactional
    public void reenviar(String email) {
        usuarioRepository.findByEmail(email)
                .filter(u -> !u.isEmailConfirmado())
                .filter(u -> !tokenService.enviadoHaPouco(u, TipoToken.CONFIRMACAO_EMAIL, INTERVALO_REENVIO))
                .ifPresent(this::enviar);
    }

    private static String primeiroNome(Usuario usuario) {
        return usuario.getNome().trim().split("\\s+")[0];
    }
}
