package br.com.igor.servicofinanceiro.servico;

import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.igor.servicofinanceiro.dto.LoginRequest;
import br.com.igor.servicofinanceiro.dto.TokenResponse;
import br.com.igor.servicofinanceiro.excecao.CredenciaisInvalidasException;
import br.com.igor.servicofinanceiro.excecao.EmailNaoConfirmadoException;
import br.com.igor.servicofinanceiro.modelo.Usuario;
import br.com.igor.servicofinanceiro.repositorio.UsuarioRepository;
import br.com.igor.servicofinanceiro.seguranca.TokenService;

// a bilheteria: confere o ingresso (e-mail + senha) e entrega a pulseira (token)
@Service
public class AutenticacaoService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    // hash de uma senha qualquer, usado quando o e-mail não existe (explicação no login abaixo)
    private final String hashFalso;

    public AutenticacaoService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                               TokenService tokenService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.hashFalso = passwordEncoder.encode("senha-que-nao-existe");
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest dados) {
        Optional<Usuario> encontrado = usuarioRepository.findByEmail(dados.email());

        if (encontrado.isEmpty()) {
            // o BCrypt é LENTO de propósito (~0,1s). Se a gente respondesse na hora quando o e-mail não existe,
            // daria para descobrir quais e-mails têm conta só medindo o tempo da resposta.
            // Então conferimos contra um hash falso para a demora ser a mesma.
            passwordEncoder.matches(dados.senha(), hashFalso);
            throw new CredenciaisInvalidasException();
        }

        Usuario usuario = encontrado.get();
        if (!passwordEncoder.matches(dados.senha(), usuario.getSenhaHash())) {
            throw new CredenciaisInvalidasException();
        }

        // só depois da senha certa: assim o aviso não revela nada para quem não sabe a senha
        if (!usuario.isEmailConfirmado()) {
            throw new EmailNaoConfirmadoException();
        }

        return tokenService.gerar(usuario);
    }
}
