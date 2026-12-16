package br.com.igor.servicofinanceiro.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import br.com.igor.servicofinanceiro.modelo.Lancamento;

public interface LancamentoRepository extends JpaRepository<Lancamento, Long> {

    // @EntityGraph: traz a conta e a categoria JUNTO, num único SELECT com JOIN.
    // Sem isso, para 100 lançamentos o JPA faria 1 consulta + 100 para as contas + 100 para as categorias
    // (o famoso problema "N+1": a lista fica lenta conforme cresce).
    @EntityGraph(attributePaths = {"conta", "categoria"})
    List<Lancamento> findByUsuarioIdOrderByDataDescIdDesc(Long usuarioId);

    @EntityGraph(attributePaths = {"conta", "categoria"})
    Optional<Lancamento> findByIdAndUsuarioId(Long id, Long usuarioId);

    // usados para impedir excluir conta/categoria que já tem lançamentos
    boolean existsByContaId(Long contaId);

    boolean existsByCategoriaId(Long categoriaId);
}
