package br.com.igor.servicofinanceiro.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// uma anotação no caderno: "gastei R$ 50,00 em Alimentação, no Nubank, dia 10/12"
@Entity
@Table(name = "lancamentos",
        // índice: deixa rápida a busca mais comum ("os lançamentos do usuário X por data")
        indexes = @Index(name = "idx_lancamentos_usuario_data", columnList = "usuario_id, data"))
public class Lancamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // três @ManyToOne: o lançamento pertence a UM usuário, sai/entra em UMA conta e tem UMA categoria
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "conta_id", nullable = false)
    private Conta conta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @Column(nullable = false, length = 150)
    private String descricao;

    // sempre POSITIVO. Se é gasto ou ganho quem diz é o tipo da categoria (DESPESA ou RECEITA)
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal valor;

    // o dia em que o gasto aconteceu (pode ser diferente do dia em que foi anotado)
    @Column(nullable = false)
    private LocalDate data;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    protected Lancamento() {
    }

    public Lancamento(Usuario usuario, Conta conta, Categoria categoria,
                      String descricao, BigDecimal valor, LocalDate data) {
        this.usuario = usuario;
        this.criadoEm = LocalDateTime.now();
        alterar(conta, categoria, descricao, valor, data);
    }

    public void alterar(Conta conta, Categoria categoria, String descricao, BigDecimal valor, LocalDate data) {
        this.conta = conta;
        this.categoria = categoria;
        this.descricao = descricao;
        this.valor = valor;
        this.data = data;
    }

    // atalho: o tipo vem da categoria
    public TipoCategoria getTipo() {
        return categoria.getTipo();
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Conta getConta() {
        return conta;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public LocalDate getData() {
        return data;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }
}
