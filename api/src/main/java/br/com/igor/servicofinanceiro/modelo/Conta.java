package br.com.igor.servicofinanceiro.modelo;

import java.math.BigDecimal;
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

// uma "gaveta" de dinheiro do usuário: Nubank, Carteira, Cartão Itaú...
@Entity
@Table(name = "contas",
        // o mesmo usuário não pode ter duas contas com o mesmo nome (mas usuários diferentes podem)
        uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "nome"}))
public class Conta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @ManyToOne: MUITAS contas pertencem a UM usuário.
    // No banco vira a coluna "usuario_id" (chave estrangeira) apontando para a tabela usuarios.
    // LAZY: só busca o usuário no banco se alguém chamar getUsuario() (economiza consulta)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, length = 100)
    private String nome;

    // STRING: grava "CARTAO_CREDITO" no banco (e não 2). Se um dia mudarmos a ordem do enum, nada quebra
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoConta tipo;

    // dinheiro é SEMPRE BigDecimal (double erra centavos: 0.1 + 0.2 = 0.30000000000000004)
    // precision 15, scale 2 = até 13 dígitos antes da vírgula e 2 depois
    @Column(name = "saldo_inicial", nullable = false, precision = 15, scale = 2)
    private BigDecimal saldoInicial;

    @Column(name = "criada_em", nullable = false)
    private LocalDateTime criadaEm;

    protected Conta() {
    }

    public Conta(Usuario usuario, String nome, TipoConta tipo, BigDecimal saldoInicial) {
        this.usuario = usuario;
        this.criadaEm = LocalDateTime.now();
        alterar(nome, tipo, saldoInicial);
    }

    public void alterar(String nome, TipoConta tipo, BigDecimal saldoInicial) {
        this.nome = nome;
        this.tipo = tipo;
        this.saldoInicial = saldoInicial;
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

    public TipoConta getTipo() {
        return tipo;
    }

    public BigDecimal getSaldoInicial() {
        return saldoInicial;
    }

    public LocalDateTime getCriadaEm() {
        return criadaEm;
    }
}
