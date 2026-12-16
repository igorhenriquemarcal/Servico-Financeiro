package br.com.igor.servicofinanceiro.servico;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.igor.servicofinanceiro.dto.NovoUsuarioRequest;
import br.com.igor.servicofinanceiro.dto.UsuarioResponse;
import br.com.igor.servicofinanceiro.excecao.EmailJaCadastradoException;
import br.com.igor.servicofinanceiro.excecao.UsuarioNaoEncontradoException;
import br.com.igor.servicofinanceiro.modelo.Usuario;
import br.com.igor.servicofinanceiro.repositorio.UsuarioRepository;

// a cozinha dos usuários: as regras de negócio ficam aqui, não no controller
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final CategoriaService categoriaService;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                          CategoriaService categoriaService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.categoriaService = categoriaService;
    }

    @Transactional
    public UsuarioResponse cadastrar(NovoUsuarioRequest dados) {
        // o e-mail já chega padronizado (minúsculo, sem espaços): ver NovoUsuarioRequest
        if (usuarioRepository.existsByEmail(dados.email())) {
            throw new EmailJaCadastradoException();
        }

        String senhaHash = passwordEncoder.encode(dados.senha());
        Usuario usuario = new Usuario(dados.nome(), dados.email(), senhaHash);

        try {
            // saveAndFlush: grava JÁ, para o banco acusar e-mail repetido aqui dentro do try
            usuario = usuarioRepository.saveAndFlush(usuario);
        } catch (DataIntegrityViolationException e) {
            // duas pessoas cadastrando o mesmo e-mail ao mesmo tempo: o unique do banco segura a segunda
            throw new EmailJaCadastradoException();
        }

        // todo usuário novo já começa com as categorias mais comuns (Alimentação, Salário...)
        categoriaService.criarPadroes(usuario);

        return UsuarioResponse.de(usuario);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscar(Long id) {
        return usuarioRepository.findById(id)
                .map(UsuarioResponse::de)
                .orElseThrow(UsuarioNaoEncontradoException::new);
    }
}
