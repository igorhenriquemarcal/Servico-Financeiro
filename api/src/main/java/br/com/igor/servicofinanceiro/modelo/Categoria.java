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
import jakarta.persistence.UniqueConstraint;

// a "etiqueta" do lançamento: Alimentação, Transporte, Salário...
@Entity
@Table(name = "categorias",
        // o nome não repete DENTRO do mesmo tipo: dá para ter "Outros" de despesa E "Outros" de receita
        uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "tipo", "nome"}))
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // MUITAS categorias pertencem a UM usuário (igual às contas)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, length = 60)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoCategoria tipo;

    @Column(name = "criada_em", nullable = false)
    private LocalDateTime criadaEm;

    protected Categoria() {
    }

    public Categoria(Usuario usuario, String nome, TipoCategoria tipo) {
        this.usuario = usuario;
        this.criadaEm = LocalDateTime.now();
        alterar(nome, tipo);
    }

    public void alterar(String nome, TipoCategoria tipo) {
        this.nome = nome;
        this.tipo = tipo;
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public String getNome() {
        return nome;
    }

    public TipoCategoria getTipo() {
        return tipo;
    }

    public LocalDateTime getCriadaEm() {
        return criadaEm;
    }
}
