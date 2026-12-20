package br.com.igor.servicofinanceiro.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

// o limite de gasto de UMA categoria de despesa em UM mês. Ex.: Alimentação, dezembro/2026, R$ 800,00
@Entity
@Table(name = "orcamentos",
        // um limite só por categoria em cada mês
        uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "categoria_id", "mes"}))
public class Orcamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @Convert(converter = ConversorMes.class)
    @Column(nullable = false, length = 7)
    private YearMonth mes;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal limite;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    protected Orcamento() {
    }

    public Orcamento(Usuario usuario, Categoria categoria, YearMonth mes, BigDecimal limite) {
        this.usuario = usuario;
        this.criadoEm = LocalDateTime.now();
        alterar(categoria, mes, limite);
    }

    public void alterar(Categoria categoria, YearMonth mes, BigDecimal limite) {
        this.categoria = categoria;
        this.mes = mes;
        this.limite = limite;
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public YearMonth getMes() {
        return mes;
    }

    public BigDecimal getLimite() {
        return limite;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }
}
