package br.com.igor.servicofinanceiro.repositorio;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.igor.servicofinanceiro.modelo.Lancamento;
import br.com.igor.servicofinanceiro.modelo.TipoCategoria;

public interface LancamentoRepository extends JpaRepository<Lancamento, Long> {

    // A lista com filtros. Cada filtro é OPCIONAL: "(:contaId is null or ...)" quer dizer
    // "se não mandaram conta, essa linha vale para todas; se mandaram, só para aquela".
    // Page + Pageable: o banco devolve só UMA página (ex.: 20 lançamentos) e conta quantos existem no total.
    //
    // @EntityGraph: traz a conta e a categoria JUNTO, num único SELECT com JOIN.
    // Sem isso, para 20 lançamentos o JPA faria 1 consulta + 20 para as contas + 20 para as categorias
    // (o famoso problema "N+1": a lista fica lenta conforme cresce).
    @EntityGraph(attributePaths = {"conta", "categoria"})
    @Query("""
            select l from Lancamento l
            where l.usuario.id = :usuarioId
              and (:inicio is null or l.data >= :inicio)
              and (:fim is null or l.data <= :fim)
              and (:contaId is null or l.conta.id = :contaId)
              and (:categoriaId is null or l.categoria.id = :categoriaId)
              and (:tipo is null or l.categoria.tipo = :tipo)
            order by l.data desc, l.id desc
            """)
    Page<Lancamento> filtrar(@Param("usuarioId") Long usuarioId,
                             @Param("inicio") LocalDate inicio,
                             @Param("fim") LocalDate fim,
                             @Param("contaId") Long contaId,
                             @Param("categoriaId") Long categoriaId,
                             @Param("tipo") TipoCategoria tipo,
                             Pageable pagina);

    @EntityGraph(attributePaths = {"conta", "categoria"})
    Optional<Lancamento> findByIdAndUsuarioId(Long id, Long usuarioId);

    // usados para impedir excluir conta/categoria que já tem lançamentos
    boolean existsByContaId(Long contaId);

    boolean existsByCategoriaId(Long categoriaId);
}
