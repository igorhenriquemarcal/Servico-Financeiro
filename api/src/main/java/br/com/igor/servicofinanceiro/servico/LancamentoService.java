package br.com.igor.servicofinanceiro.servico;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.igor.servicofinanceiro.dto.LancamentoRequest;
import br.com.igor.servicofinanceiro.dto.LancamentoResponse;
import br.com.igor.servicofinanceiro.excecao.RecursoNaoEncontradoException;
import br.com.igor.servicofinanceiro.modelo.Categoria;
import br.com.igor.servicofinanceiro.modelo.Conta;
import br.com.igor.servicofinanceiro.modelo.Lancamento;
import br.com.igor.servicofinanceiro.repositorio.CategoriaRepository;
import br.com.igor.servicofinanceiro.repositorio.ContaRepository;
import br.com.igor.servicofinanceiro.repositorio.LancamentoRepository;
import br.com.igor.servicofinanceiro.repositorio.UsuarioRepository;

// a cozinha dos lançamentos
@Service
public class LancamentoService {

    private final LancamentoRepository lancamentoRepository;
    private final ContaRepository contaRepository;
    private final CategoriaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;

    public LancamentoService(LancamentoRepository lancamentoRepository, ContaRepository contaRepository,
                             CategoriaRepository categoriaRepository, UsuarioRepository usuarioRepository) {
        this.lancamentoRepository = lancamentoRepository;
        this.contaRepository = contaRepository;
        this.categoriaRepository = categoriaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // do mais recente para o mais antigo (filtros por mês, conta e categoria chegam na fase 3.2)
    @Transactional(readOnly = true)
    public List<LancamentoResponse> listar(Long usuarioId) {
        return lancamentoRepository.findByUsuarioIdOrderByDataDescIdDesc(usuarioId).stream()
                .map(LancamentoResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public LancamentoResponse buscar(Long id, Long usuarioId) {
        return LancamentoResponse.de(buscarDoUsuario(id, usuarioId));
    }

    @Transactional
    public LancamentoResponse criar(LancamentoRequest dados, Long usuarioId) {
        // IMPORTANTE: a conta e a categoria precisam ser DO PRÓPRIO usuário.
        // Sem essa conferência, alguém poderia mandar "contaId": 7 (de outra pessoa) e lançar na conta dela.
        Conta conta = contaDoUsuario(dados.contaId(), usuarioId);
        Categoria categoria = categoriaDoUsuario(dados.categoriaId(), usuarioId);

        Lancamento lancamento = new Lancamento(usuarioRepository.getReferenceById(usuarioId),
                conta, categoria, dados.descricao(), dados.valor(), dados.data());
        return LancamentoResponse.de(lancamentoRepository.save(lancamento));
    }

    @Transactional
    public LancamentoResponse alterar(Long id, LancamentoRequest dados, Long usuarioId) {
        Lancamento lancamento = buscarDoUsuario(id, usuarioId);
        Conta conta = contaDoUsuario(dados.contaId(), usuarioId);
        Categoria categoria = categoriaDoUsuario(dados.categoriaId(), usuarioId);

        lancamento.alterar(conta, categoria, dados.descricao(), dados.valor(), dados.data());
        return LancamentoResponse.de(lancamento);
    }

    @Transactional
    public void excluir(Long id, Long usuarioId) {
        lancamentoRepository.delete(buscarDoUsuario(id, usuarioId));
    }

    private Lancamento buscarDoUsuario(Long id, Long usuarioId) {
        return lancamentoRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Lançamento não encontrado."));
    }

    private Conta contaDoUsuario(Long contaId, Long usuarioId) {
        return contaRepository.findByIdAndUsuarioId(contaId, usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conta não encontrada."));
    }

    private Categoria categoriaDoUsuario(Long categoriaId, Long usuarioId) {
        return categoriaRepository.findByIdAndUsuarioId(categoriaId, usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada."));
    }
}
