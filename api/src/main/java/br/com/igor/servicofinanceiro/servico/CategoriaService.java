package br.com.igor.servicofinanceiro.servico;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.igor.servicofinanceiro.dto.CategoriaRequest;
import br.com.igor.servicofinanceiro.dto.CategoriaResponse;
import br.com.igor.servicofinanceiro.excecao.ConflitoException;
import br.com.igor.servicofinanceiro.excecao.RecursoNaoEncontradoException;
import br.com.igor.servicofinanceiro.modelo.Categoria;
import br.com.igor.servicofinanceiro.modelo.TipoCategoria;
import br.com.igor.servicofinanceiro.modelo.Usuario;
import br.com.igor.servicofinanceiro.repositorio.CategoriaRepository;
import br.com.igor.servicofinanceiro.repositorio.LancamentoRepository;
import br.com.igor.servicofinanceiro.repositorio.OrcamentoRepository;
import br.com.igor.servicofinanceiro.repositorio.UsuarioRepository;

// a cozinha das categorias
@Service
public class CategoriaService {

    // as etiquetas que todo usuário novo já ganha (ele pode renomear ou apagar depois)
    private static final List<String> DESPESAS_PADRAO = List.of(
            "Alimentação", "Moradia", "Transporte", "Saúde", "Educação", "Lazer", "Compras", "Outros");
    private static final List<String> RECEITAS_PADRAO = List.of(
            "Salário", "Freelance", "Rendimentos", "Outros");

    private final CategoriaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;
    private final LancamentoRepository lancamentoRepository;
    private final OrcamentoRepository orcamentoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, UsuarioRepository usuarioRepository,
                            LancamentoRepository lancamentoRepository, OrcamentoRepository orcamentoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.usuarioRepository = usuarioRepository;
        this.lancamentoRepository = lancamentoRepository;
        this.orcamentoRepository = orcamentoRepository;
    }

    // chamado pelo UsuarioService logo depois do cadastro, DENTRO da mesma transação:
    // se der erro aqui, o usuário também não é criado (é tudo ou nada)
    @Transactional
    public void criarPadroes(Usuario usuario) {
        List<Categoria> padroes = new ArrayList<>();
        DESPESAS_PADRAO.forEach(nome -> padroes.add(new Categoria(usuario, nome, TipoCategoria.DESPESA)));
        RECEITAS_PADRAO.forEach(nome -> padroes.add(new Categoria(usuario, nome, TipoCategoria.RECEITA)));
        categoriaRepository.saveAll(padroes);
    }

    // tipo == null -> todas; senão, só as daquele tipo
    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar(Long usuarioId, TipoCategoria tipo) {
        List<Categoria> categorias = (tipo == null)
                ? categoriaRepository.findByUsuarioIdOrderByTipoAscNomeAsc(usuarioId)
                : categoriaRepository.findByUsuarioIdAndTipoOrderByNomeAsc(usuarioId, tipo);
        return categorias.stream().map(CategoriaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public CategoriaResponse buscar(Long id, Long usuarioId) {
        return CategoriaResponse.de(buscarDoUsuario(id, usuarioId));
    }

    @Transactional
    public CategoriaResponse criar(CategoriaRequest dados, Long usuarioId) {
        if (categoriaRepository.existsByUsuarioIdAndTipoAndNomeIgnoreCase(usuarioId, dados.tipo(), dados.nome())) {
            throw nomeRepetido(dados);
        }

        Categoria categoria = new Categoria(usuarioRepository.getReferenceById(usuarioId), dados.nome(), dados.tipo());
        return CategoriaResponse.de(categoriaRepository.save(categoria));
    }

    @Transactional
    public CategoriaResponse alterar(Long id, CategoriaRequest dados, Long usuarioId) {
        Categoria categoria = buscarDoUsuario(id, usuarioId);

        if (categoriaRepository.existsByUsuarioIdAndTipoAndNomeIgnoreCaseAndIdNot(usuarioId, dados.tipo(), dados.nome(), id)) {
            throw nomeRepetido(dados);
        }

        // trocar DESPESA -> RECEITA viraria o sinal de todos os lançamentos dela:
        // um gasto de R$ 50 passaria a contar como ganho, e os saldos mudariam "do nada"
        if (categoria.getTipo() != dados.tipo() && lancamentoRepository.existsByCategoriaId(id)) {
            throw new ConflitoException("Esta categoria tem lançamentos e não pode mudar de tipo. "
                    + "Crie uma categoria nova do tipo desejado.");
        }

        // orçamento só existe para despesa: virar receita deixaria limites "órfãos"
        if (dados.tipo() != TipoCategoria.DESPESA && orcamentoRepository.existsByCategoriaId(id)) {
            throw new ConflitoException("Esta categoria tem orçamentos e não pode virar receita. "
                    + "Exclua os orçamentos dela primeiro.");
        }

        categoria.alterar(dados.nome(), dados.tipo());
        return CategoriaResponse.de(categoria);
    }

    @Transactional
    public void excluir(Long id, Long usuarioId) {
        Categoria categoria = buscarDoUsuario(id, usuarioId);

        if (lancamentoRepository.existsByCategoriaId(id)) {
            throw new ConflitoException("Esta categoria tem lançamentos e não pode ser excluída. "
                    + "Exclua ou mova os lançamentos para outra categoria primeiro.");
        }
        // sem lançamentos, os limites dela não guardam nenhum histórico: vão junto
        orcamentoRepository.deleteByCategoriaId(id);
        categoriaRepository.delete(categoria);
    }

    private Categoria buscarDoUsuario(Long id, Long usuarioId) {
        return categoriaRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada."));
    }

    private ConflitoException nomeRepetido(CategoriaRequest dados) {
        String tipo = (dados.tipo() == TipoCategoria.DESPESA) ? "despesa" : "receita";
        return new ConflitoException("Você já tem uma categoria de " + tipo + " chamada \"" + dados.nome() + "\".");
    }
}
