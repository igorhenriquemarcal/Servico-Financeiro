package br.com.igor.servicofinanceiro.servico;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.igor.servicofinanceiro.dto.ContaRequest;
import br.com.igor.servicofinanceiro.dto.ContaResponse;
import br.com.igor.servicofinanceiro.excecao.ConflitoException;
import br.com.igor.servicofinanceiro.excecao.RecursoNaoEncontradoException;
import br.com.igor.servicofinanceiro.modelo.Conta;
import br.com.igor.servicofinanceiro.modelo.TipoCategoria;
import br.com.igor.servicofinanceiro.repositorio.ContaRepository;
import br.com.igor.servicofinanceiro.repositorio.LancamentoRepository;
import br.com.igor.servicofinanceiro.repositorio.MovimentoConta;
import br.com.igor.servicofinanceiro.repositorio.UsuarioRepository;

// a cozinha das contas. Todo método recebe o usuarioId de quem está logado:
// nunca confiamos num id de usuário vindo do JSON, só no que está no token.
@Service
public class ContaService {

    private final ContaRepository contaRepository;
    private final UsuarioRepository usuarioRepository;
    private final LancamentoRepository lancamentoRepository;

    public ContaService(ContaRepository contaRepository, UsuarioRepository usuarioRepository,
                        LancamentoRepository lancamentoRepository) {
        this.contaRepository = contaRepository;
        this.usuarioRepository = usuarioRepository;
        this.lancamentoRepository = lancamentoRepository;
    }

    // 2 consultas no total, não importa quantas contas existam:
    // uma busca as contas e outra soma os lançamentos de todas de uma vez (group by)
    @Transactional(readOnly = true)
    public List<ContaResponse> listar(Long usuarioId) {
        Map<Long, BigDecimal> movimentos = lancamentoRepository
                .movimentoPorConta(usuarioId, TipoCategoria.RECEITA).stream()
                .collect(Collectors.toMap(MovimentoConta::contaId, MovimentoConta::movimento));

        // conta sem nenhum lançamento não aparece no group by: o movimento dela é zero
        return contaRepository.findByUsuarioIdOrderByNomeAsc(usuarioId).stream()
                .map(conta -> ContaResponse.de(conta, movimentos.getOrDefault(conta.getId(), BigDecimal.ZERO)))
                .toList();
    }

    @Transactional(readOnly = true)
    public ContaResponse buscar(Long id, Long usuarioId) {
        return comSaldo(buscarDoUsuario(id, usuarioId));
    }

    @Transactional
    public ContaResponse criar(ContaRequest dados, Long usuarioId) {
        if (contaRepository.existsByUsuarioIdAndNomeIgnoreCase(usuarioId, dados.nome())) {
            throw new ConflitoException("Você já tem uma conta chamada \"" + dados.nome() + "\".");
        }

        // getReferenceById: um "atalho" para o usuário, sem fazer SELECT (só precisamos do id para a chave estrangeira)
        Conta conta = new Conta(usuarioRepository.getReferenceById(usuarioId),
                dados.nome(), dados.tipo(), dados.saldoInicial());
        // conta nova ainda não tem lançamentos: saldo atual = saldo inicial
        return ContaResponse.de(contaRepository.save(conta), BigDecimal.ZERO);
    }

    @Transactional
    public ContaResponse alterar(Long id, ContaRequest dados, Long usuarioId) {
        Conta conta = buscarDoUsuario(id, usuarioId);

        if (contaRepository.existsByUsuarioIdAndNomeIgnoreCaseAndIdNot(usuarioId, dados.nome(), id)) {
            throw new ConflitoException("Você já tem uma conta chamada \"" + dados.nome() + "\".");
        }

        // não precisa chamar save(): dentro do @Transactional, o JPA percebe a mudança e faz o UPDATE sozinho
        conta.alterar(dados.nome(), dados.tipo(), dados.saldoInicial());
        return comSaldo(conta);
    }

    // soma os lançamentos de UMA conta (null = nenhum lançamento ainda = zero)
    private ContaResponse comSaldo(Conta conta) {
        BigDecimal movimento = lancamentoRepository.movimentoDaConta(conta.getId(), TipoCategoria.RECEITA);
        return ContaResponse.de(conta, movimento == null ? BigDecimal.ZERO : movimento);
    }

    @Transactional
    public void excluir(Long id, Long usuarioId) {
        Conta conta = buscarDoUsuario(id, usuarioId);

        // apagar a conta "sumiria" com o histórico dos lançamentos dela (e o banco nem deixaria: chave estrangeira)
        if (lancamentoRepository.existsByContaId(id)) {
            throw new ConflitoException("Esta conta tem lançamentos e não pode ser excluída. "
                    + "Exclua ou mova os lançamentos para outra conta primeiro.");
        }
        contaRepository.delete(conta);
    }

    // conta de OUTRO usuário responde 404 (e não 403): assim ninguém descobre quais ids existem
    private Conta buscarDoUsuario(Long id, Long usuarioId) {
        return contaRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conta não encontrada."));
    }
}
