package br.com.igor.servicofinanceiro.repositorio;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.igor.servicofinanceiro.modelo.Usuario;

// a despensa dos usuários. O Spring escreve o SQL sozinho a partir do nome do método.
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // SELECT count(*) > 0 FROM usuarios WHERE email = ?
    boolean existsByEmail(String email);

    // vai ser usado no login (próximo passo)
    Optional<Usuario> findByEmail(String email);
}
