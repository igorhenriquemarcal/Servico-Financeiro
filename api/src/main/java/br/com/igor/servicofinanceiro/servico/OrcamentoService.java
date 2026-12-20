package br.com.igor.servicofinanceiro.servico;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.igor.servicofinanceiro.dto.OrcamentoRequest;
import br.com.igor.servicofinanceiro.dto.OrcamentoResponse;
import br.com.igor.servicofinanceiro.dto.ResumoOrcamentos;
import br.com.igor.servicofinanceiro.excecao.ConflitoException;
import br.com.igor.servicofinanceiro.excecao.RecursoNaoEncontradoException;
import br.com.igor.servicofinanceiro.modelo.Categoria;
import br.com.igor.servicofinanceiro.modelo.Orcamento;
import br.com.igor.servicofinanceiro.modelo.TipoCategoria;
import br.com.igor.servicofinanceiro.repositorio.CategoriaRepository;
import br.com.igor.servicofinanceiro.repositorio.GastoCategoria;
import br.com.igor.servicofinanceiro.repositorio.LancamentoRepository;
import br.com.igor.servicofinanceiro.repositorio.OrcamentoRepository;
import br.com.igor.servicofinanceiro.repositorio.UsuarioRepository;

// a cozinha dos orçamentos
@Service
public class OrcamentoService {

    private final OrcamentoRepository orcamentoRepository;
    private final CategoriaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;
    private final LancamentoRepository lancamentoRepository;

    public OrcamentoService(OrcamentoRepository orcamentoRepository, CategoriaRepository categoriaRepository,
                            UsuarioRepository usuarioRepository, LancamentoRepository lancamentoRepository) {
        this.orcamentoRepository = orcamentoRepository;
        this.categoriaRepository = categoriaRepository;
        this.usuarioRepository = usuarioRepository;
        this.lancamentoRepository = lancamentoRepository;
    }

    @Transactional(readOnly = true)
    public ResumoOrcamentos listar(Long usuarioId, YearMonth mes) {
        // 2 consultas no total, não importa quantos orçamentos: os limites + os gastos do mês (group by)
        Map<Long, BigDecimal> gastos = lancamentoRepository
                .gastoPorCategoria(usuarioId, mes.atDay(1), mes.atEndOfMonth())
                .stream().collect(Collectors.toMap(GastoCategoria::categoriaId, GastoCategoria::gasto));

        List<OrcamentoResponse> orcamentos = orcamentoRepository
                .findByUsuarioIdAndMesOrderByCategoriaNomeAsc(usuarioId, mes).stream()
                // categoria sem nenhum lançamento no mês não aparece no group by: gasto zero
                .map(o -> OrcamentoResponse.de(o, gastos.getOrDefault(o.getCategoria().getId(), BigDecimal.ZERO)))
                .toList();
        return ResumoOrcamentos.de(mes, orcamentos);
    }

    @Transactional(readOnly = true)
    public OrcamentoResponse buscar(Long id, Long usuarioId) {
        return comGasto(buscarDoUsuario(id, usuarioId));
    }

    @Transactional
    public OrcamentoResponse criar(OrcamentoRequest dados, Long usuarioId) {
        Categoria categoria = categoriaDeDespesa(dados.categoriaId(), usuarioId);

        if (orcamentoRepository.existsByCategoriaIdAndMes(categoria.getId(), dados.mes())) {
            throw jaExiste(categoria, dados.mes());
        }

        Orcamento orcamento = new Orcamento(usuarioRepository.getReferenceById(usuarioId),
                categoria, dados.mes(), dados.limite());
        return comGasto(orcamentoRepository.save(orcamento));
    }

    @Transactional
    public OrcamentoResponse alterar(Long id, OrcamentoRequest dados, Long usuarioId) {
        Orcamento orcamento = buscarDoUsuario(id, usuarioId);
        Categoria categoria = categoriaDeDespesa(dados.categoriaId(), usuarioId);

        if (orcamentoRepository.existsByCategoriaIdAndMesAndIdNot(categoria.getId(), dados.mes(), id)) {
            throw jaExiste(categoria, dados.mes());
        }

        orcamento.alterar(categoria, dados.mes(), dados.limite());
        return comGasto(orcamento);
    }

    @Transactional
    public void excluir(Long id, Long usuarioId) {
        orcamentoRepository.delete(buscarDoUsuario(id, usuarioId));
    }

    // um orçamento só: soma o gasto daquela categoria naquele mês
    private OrcamentoResponse comGasto(Orcamento orcamento) {
        YearMonth mes = orcamento.getMes();
        BigDecimal gasto = lancamentoRepository.gastoDaCategoria(
                orcamento.getCategoria().getId(), mes.atDay(1), mes.atEndOfMonth());
        return OrcamentoResponse.de(orcamento, (gasto == null) ? BigDecimal.ZERO : gasto);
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
