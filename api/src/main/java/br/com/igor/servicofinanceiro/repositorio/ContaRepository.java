package br.com.igor.servicofinanceiro.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.igor.servicofinanceiro.modelo.Conta;

// a despensa das contas. TODA busca leva o usuarioId junto:
// é isso que impede um usuário de enxergar as contas de outro.
public interface ContaRepository extends JpaRepository<Conta, Long> {

    // SELECT * FROM contas WHERE usuario_id = ? ORDER BY nome
    List<Conta> findByUsuarioIdOrderByNomeAsc(Long usuarioId);

    // SELECT * FROM contas WHERE id = ? AND usuario_id = ?
    // (se a conta existe mas é de OUTRO usuário, volta vazio, como se não existisse)
    Optional<Conta> findByIdAndUsuarioId(Long id, Long usuarioId);

    // nome repetido? ("Nubank" e "nubank" contam como iguais)
    boolean existsByUsuarioIdAndNomeIgnoreCase(Long usuarioId, String nome);

    // nome repetido, ignorando a própria conta (usado ao editar)
    boolean existsByUsuarioIdAndNomeIgnoreCaseAndIdNot(Long usuarioId, String nome, Long id);
}
