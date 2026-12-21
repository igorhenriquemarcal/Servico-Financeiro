package br.com.igor.servicofinanceiro.modelo;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// um "ingresso de uso único" mandado por e-mail (ex.: o link de confirmar o cadastro).
// Igual à senha, o token em si NUNCA fica no banco: guardamos só o hash (SHA-256) dele.
// Se alguém copiar o banco, não consegue usar os links.
@Entity
@Table(name = "tokens_usuario")
public class TokenUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoToken tipo;

    // SHA-256 em hexadecimal: sempre 64 caracteres
    @Column(nullable = false, unique = true, length = 64)
    private String hash;

    @Column(name = "expira_em", nullable = false)
    private LocalDateTime expiraEm;

    // preenchido quando o link é usado: depois disso ele não vale mais
    @Column(name = "usado_em")
    private LocalDateTime usadoEm;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    protected TokenUsuario() {
    }

    public TokenUsuario(Usuario usuario, TipoToken tipo, String hash, LocalDateTime expiraEm) {
        this.usuario = usuario;
        this.tipo = tipo;
        this.hash = hash;
        this.expiraEm = expiraEm;
        this.criadoEm = LocalDateTime.now();
    }

    // ainda dá para usar? (não foi usado e não venceu)
    public boolean valido(LocalDateTime agora) {
        return usadoEm == null && agora.isBefore(expiraEm);
    }

    public void usar(LocalDateTime agora) {
        this.usadoEm = agora;
    }

    public Usuario getUsuario() {
        return usuario;
    }
}
