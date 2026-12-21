package br.com.igor.servicofinanceiro.modelo;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// a pessoa dona dos gastos. Cada conta, categoria e lançamento vai pertencer a um Usuario.
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    // o e-mail é o "login": não pode repetir (unique = true cria essa regra no próprio banco)
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    // NUNCA a senha em texto puro: aqui fica só o hash do BCrypt (ex.: "$2a$10$...")
    @Column(name = "senha_hash", nullable = false, length = 100)
    private String senhaHash;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    // a pessoa já clicou no link do e-mail? Sem isso, o login fica bloqueado.
    // "default true": quando a coluna é criada, quem JÁ estava cadastrado fica confirmado
    // (os usuários novos começam com false, ver o construtor)
    @Column(name = "email_confirmado", nullable = false, columnDefinition = "boolean default true")
    private boolean emailConfirmado;

    // o JPA exige um construtor vazio; protected = só ele usa
    protected Usuario() {
    }

    public Usuario(String nome, String email, String senhaHash) {
        this.nome = nome;
        this.email = email;
        this.senhaHash = senhaHash;
        this.criadoEm = LocalDateTime.now();
        this.emailConfirmado = false;
    }

    public void confirmarEmail() {
        this.emailConfirmado = true;
    }

    // recebe a senha JÁ transformada em hash pelo BCrypt (a entidade nunca vê a senha pura)
    public void alterarSenha(String novoSenhaHash) {
        this.senhaHash = novoSenhaHash;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public boolean isEmailConfirmado() {
        return emailConfirmado;
    }
}
