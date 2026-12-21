package br.com.igor.servicofinanceiro.servico;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.igor.servicofinanceiro.modelo.TipoToken;
import br.com.igor.servicofinanceiro.modelo.Usuario;
import br.com.igor.servicofinanceiro.repositorio.UsuarioRepository;

// "esqueci minha senha": manda o link por e-mail e, quando a pessoa volta com ele, troca a senha
@Service
public class RedefinicaoSenhaService {

    private static final Logger log = LoggerFactory.getLogger(RedefinicaoSenhaService.class);

    // pedir de novo antes disso não manda outro e-mail (proteção contra spam)
    private static final Duration INTERVALO_REENVIO = Duration.ofMinutes(1);

    private final TokenUsuarioService tokenService;
    private final EmailService emailService;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final Duration validade;

    public RedefinicaoSenhaService(TokenUsuarioService tokenService, EmailService emailService,
                                   UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                                   @Value("${app.email.redefinicao-validade}") Duration validade) {
        this.tokenService = tokenService;
        this.emailService = emailService;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.validade = validade;
    }

    // a API responde sempre a mesma coisa: ninguém descobre por aqui quais e-mails têm conta
    @Transactional
    public void pedir(String email) {
        usuarioRepository.findByEmail(email)
                .filter(u -> !tokenService.enviadoHaPouco(u, TipoToken.REDEFINICAO_SENHA, INTERVALO_REENVIO))
                .ifPresent(this::enviar);
    }

    private void enviar(Usuario usuario) {
        String token = tokenService.gerar(usuario, TipoToken.REDEFINICAO_SENHA, validade);
        try {
            emailService.enviarComBotao(usuario.getEmail(), "Crie uma nova senha",
                    "Esqueceu a senha?",
                    "Recebemos um pedido para criar uma nova senha no Serviço Financeiro. "
                            + "O link vale por " + validade.toMinutes() + " minutos e só pode ser usado uma vez. "
                            + "Se não foi você, ignore este e-mail: sua senha continua a mesma.",
                    "Criar nova senha",
                    emailService.link("/nova-senha?token=" + token));
        } catch (MailException e) {
            log.warn("Não foi possível enviar a redefinição de senha para {}: {}", usuario.getEmail(), e.getMessage());
        }
    }

    // a pessoa voltou com o link e escolheu a senha nova
    @Transactional
    public void redefinir(String token, String novaSenha) {
        Usuario usuario = tokenService.consumir(token, TipoToken.REDEFINICAO_SENHA);
        usuario.alterarSenha(passwordEncoder.encode(novaSenha));
        // abrir o link que chegou no e-mail prova que a caixa de entrada é dela
        usuario.confirmarEmail();
    }
}
