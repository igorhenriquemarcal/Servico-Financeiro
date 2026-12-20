package br.com.igor.servicofinanceiro.repositorio;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import br.com.igor.servicofinanceiro.modelo.Orcamento;

// a despensa dos orçamentos. Mesma regra de sempre: TODA busca leva o usuarioId junto.
public interface OrcamentoRepository extends JpaRepository<Orcamento, Long> {

    // os orçamentos de um mês, em ordem alfabética da categoria (já trazendo a categoria no mesmo SELECT)
    @EntityGraph(attributePaths = "categoria")
    List<Orcamento> findByUsuarioIdAndMesOrderByCategoriaNomeAsc(Long usuarioId, YearMonth mes);

    @EntityGraph(attributePaths = "categoria")
    Optional<Orcamento> findByIdAndUsuarioId(Long id, Long usuarioId);

    boolean existsByCategoriaIdAndMes(Long categoriaId, YearMonth mes);

    boolean existsByCategoriaIdAndMesAndIdNot(Long categoriaId, YearMonth mes, Long id);

    // usados pela categoria: excluir/trocar o tipo de uma categoria que tem orçamento
    boolean existsByCategoriaId(Long categoriaId);

    void deleteByCategoriaId(Long categoriaId);
}
