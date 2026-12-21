package br.com.igor.servicofinanceiro.repositorio;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.igor.servicofinanceiro.modelo.TipoToken;
import br.com.igor.servicofinanceiro.modelo.TokenUsuario;

public interface TokenUsuarioRepository extends JpaRepository<TokenUsuario, Long> {

    // acha o token pelo hash; já traz o usuário junto (vamos mexer nele logo em seguida)
    @EntityGraph(attributePaths = "usuario")
    Optional<TokenUsuario> findByHashAndTipo(String hash, TipoToken tipo);

    // mandou um link há pouco tempo? (para não deixar alguém disparar 100 e-mails seguidos)
    boolean existsByUsuarioIdAndTipoAndCriadoEmAfter(Long usuarioId, TipoToken tipo, LocalDateTime depoisDe);

    // ao gerar um link novo, os antigos do mesmo tipo deixam de valer (só o último e-mail funciona)
    @Modifying
    @Query("delete from TokenUsuario t where t.usuario.id = :usuarioId and t.tipo = :tipo")
    void apagarDoUsuario(@Param("usuarioId") Long usuarioId, @Param("tipo") TipoToken tipo);
}
