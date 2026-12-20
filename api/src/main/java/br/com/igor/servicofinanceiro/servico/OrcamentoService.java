package br.com.igor.servicofinanceiro.servico;

import java.time.YearMonth;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.igor.servicofinanceiro.dto.OrcamentoRequest;
import br.com.igor.servicofinanceiro.dto.OrcamentoResponse;
import br.com.igor.servicofinanceiro.excecao.ConflitoException;
import br.com.igor.servicofinanceiro.excecao.RecursoNaoEncontradoException;
import br.com.igor.servicofinanceiro.modelo.Categoria;
import br.com.igor.servicofinanceiro.modelo.Orcamento;
import br.com.igor.servicofinanceiro.modelo.TipoCategoria;
import br.com.igor.servicofinanceiro.repositorio.CategoriaRepository;
import br.com.igor.servicofinanceiro.repositorio.OrcamentoRepository;
import br.com.igor.servicofinanceiro.repositorio.UsuarioRepository;

// a cozinha dos orçamentos
@Service
public class OrcamentoService {

    private final OrcamentoRepository orcamentoRepository;
    private final CategoriaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;

    public OrcamentoService(OrcamentoRepository orcamentoRepository, CategoriaRepository categoriaRepository,
                            UsuarioRepository usuarioRepository) {
        this.orcamentoRepository = orcamentoRepository;
        this.categoriaRepository = categoriaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<OrcamentoResponse> listar(Long usuarioId, YearMonth mes) {
        return orcamentoRepository.findByUsuarioIdAndMesOrderByCategoriaNomeAsc(usuarioId, mes)
                .stream().map(OrcamentoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public OrcamentoResponse buscar(Long id, Long usuarioId) {
        return OrcamentoResponse.de(buscarDoUsuario(id, usuarioId));
    }

    @Transactional
    public OrcamentoResponse criar(OrcamentoRequest dados, Long usuarioId) {
        Categoria categoria = categoriaDeDespesa(dados.categoriaId(), usuarioId);

        if (orcamentoRepository.existsByCategoriaIdAndMes(categoria.getId(), dados.mes())) {
            throw jaExiste(categoria, dados.mes());
        }

        Orcamento orcamento = new Orcamento(usuarioRepository.getReferenceById(usuarioId),
                categoria, dados.mes(), dados.limite());
        return OrcamentoResponse.de(orcamentoRepository.save(orcamento));
    }

    @Transactional
    public OrcamentoResponse alterar(Long id, OrcamentoRequest dados, Long usuarioId) {
        Orcamento orcamento = buscarDoUsuario(id, usuarioId);
        Categoria categoria = categoriaDeDespesa(dados.categoriaId(), usuarioId);

        if (orcamentoRepository.existsByCategoriaIdAndMesAndIdNot(categoria.getId(), dados.mes(), id)) {
            throw jaExiste(categoria, dados.mes());
        }

        orcamento.alterar(categoria, dados.mes(), dados.limite());
        return OrcamentoResponse.de(orcamento);
    }

    @Transactional
    public void excluir(Long id, Long usuarioId) {
        orcamentoRepository.delete(buscarDoUsuario(id, usuarioId));
    }

    private Orcamento buscarDoUsuario(Long id, Long usuarioId) {
        return orcamentoRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Orçamento não encontrado."));
    }

    // a categoria tem que ser DO usuário (senão 404, igual aos lançamentos) e de DESPESA:
    // limite de gasto para "Salário" não faz sentido
    private Categoria categoriaDeDespesa(Long categoriaId, Long usuarioId) {
        Categoria categoria = categoriaRepository.findByIdAndUsuarioId(categoriaId, usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada."));
        if (categoria.getTipo() != TipoCategoria.DESPESA) {
            throw new ConflitoException("Orçamento só vale para categorias de despesa. "
                    + "\"" + categoria.getNome() + "\" é de receita.");
        }
        return categoria;
    }

    private ConflitoException jaExiste(Categoria categoria, YearMonth mes) {
        return new ConflitoException("Já existe um orçamento para \"" + categoria.getNome() + "\" em "
                + String.format("%02d/%d", mes.getMonthValue(), mes.getYear()) + ". Altere o que já existe.");
    }
}
