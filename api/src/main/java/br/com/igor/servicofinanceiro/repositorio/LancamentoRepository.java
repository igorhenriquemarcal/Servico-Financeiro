package br.com.igor.servicofinanceiro.repositorio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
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

    // SALDO: quem soma é o BANCO (SUM), não o Java. Assim, mesmo com 10 mil lançamentos,
    // o banco devolve só um número por conta em vez de mandar os 10 mil para a API somar.
    // "case when": receita entra positiva, despesa entra negativa.
    // "group by": uma linha por conta -> o saldo de TODAS as contas numa consulta só.
    @Query("""
            select new br.com.igor.servicofinanceiro.repositorio.MovimentoConta(
                l.conta.id,
                sum(case when l.categoria.tipo = :receita then l.valor else -l.valor end))
            from Lancamento l
            where l.usuario.id = :usuarioId
            group by l.conta.id
            """)
    List<MovimentoConta> movimentoPorConta(@Param("usuarioId") Long usuarioId,
                                           @Param("receita") TipoCategoria receita);

    // o mesmo cálculo, para uma conta só (null quando a conta ainda não tem lançamentos)
    @Query("""
            select sum(case when l.categoria.tipo = :receita then l.valor else -l.valor end)
            from Lancamento l
            where l.conta.id = :contaId
            """)
    BigDecimal movimentoDaConta(@Param("contaId") Long contaId, @Param("receita") TipoCategoria receita);

    // ORÇAMENTO: quanto foi gasto em cada categoria entre duas datas (normalmente um mês).
    // Mesma ideia do saldo: o banco soma e devolve uma linha por categoria.
    @Query("""
            select new br.com.igor.servicofinanceiro.repositorio.GastoCategoria(l.categoria.id, sum(l.valor))
            from Lancamento l
            where l.usuario.id = :usuarioId
              and l.data between :inicio and :fim
            group by l.categoria.id
            """)
    List<GastoCategoria> gastoPorCategoria(@Param("usuarioId") Long usuarioId,
                                           @Param("inicio") LocalDate inicio,
                                           @Param("fim") LocalDate fim);

    // o mesmo, para uma categoria só (null quando não houve gasto)
    @Query("""
            select sum(l.valor) from Lancamento l
            where l.categoria.id = :categoriaId
              and l.data between :inicio and :fim
            """)
    BigDecimal gastoDaCategoria(@Param("categoriaId") Long categoriaId,
                                @Param("inicio") LocalDate inicio,
                                @Param("fim") LocalDate fim);

    // DASHBOARD: total de cada categoria num período (receitas e despesas juntas; o tipo vem na linha)
    @Query("""
            select new br.com.igor.servicofinanceiro.repositorio.TotalCategoria(
                l.categoria.id, l.categoria.nome, l.categoria.tipo, sum(l.valor))
            from Lancamento l
            where l.usuario.id = :usuarioId
              and l.data between :inicio and :fim
            group by l.categoria.id, l.categoria.nome, l.categoria.tipo
            order by sum(l.valor) desc
            """)
    List<TotalCategoria> totalPorCategoria(@Param("usuarioId") Long usuarioId,
                                           @Param("inicio") LocalDate inicio,
                                           @Param("fim") LocalDate fim);

    // DASHBOARD: receitas e despesas de cada mês num período (ex.: os últimos 6 meses).
    // year() e month() tiram o ano e o mês da data, e o group by junta tudo do mesmo mês.
    // Mês sem nenhum lançamento NÃO aparece aqui: o service completa com zero.
    @Query("""
            select new br.com.igor.servicofinanceiro.repositorio.TotalMes(
                year(l.data), month(l.data), l.categoria.tipo, sum(l.valor))
            from Lancamento l
            where l.usuario.id = :usuarioId
              and l.data between :inicio and :fim
            group by year(l.data), month(l.data), l.categoria.tipo
            """)
    List<TotalMes> totalPorMes(@Param("usuarioId") Long usuarioId,
                               @Param("inicio") LocalDate inicio,
                               @Param("fim") LocalDate fim);

    // usados para impedir excluir conta/categoria que já tem lançamentos
    boolean existsByContaId(Long contaId);

    boolean existsByCategoriaId(Long categoriaId);
}
