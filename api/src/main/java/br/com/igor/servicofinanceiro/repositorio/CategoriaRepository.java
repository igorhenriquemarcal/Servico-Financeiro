package br.com.igor.servicofinanceiro.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.igor.servicofinanceiro.modelo.Categoria;
import br.com.igor.servicofinanceiro.modelo.TipoCategoria;

// a despensa das categorias. Mesma regra das contas: TODA busca leva o usuarioId junto.
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    // todas: primeiro as despesas, depois as receitas, cada grupo em ordem alfabética
    List<Categoria> findByUsuarioIdOrderByTipoAscNomeAsc(Long usuarioId);

    // só de um tipo (GET /categorias?tipo=DESPESA)
    List<Categoria> findByUsuarioIdAndTipoOrderByNomeAsc(Long usuarioId, TipoCategoria tipo);

    Optional<Categoria> findByIdAndUsuarioId(Long id, Long usuarioId);

    boolean existsByUsuarioIdAndTipoAndNomeIgnoreCase(Long usuarioId, TipoCategoria tipo, String nome);

    boolean existsByUsuarioIdAndTipoAndNomeIgnoreCaseAndIdNot(Long usuarioId, TipoCategoria tipo, String nome, Long id);
}
