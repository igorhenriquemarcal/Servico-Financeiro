package br.com.igor.servicofinanceiro.controller;

import java.util.List;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.igor.servicofinanceiro.dto.LancamentoRequest;
import br.com.igor.servicofinanceiro.dto.LancamentoResponse;
import br.com.igor.servicofinanceiro.seguranca.UsuarioAtual;
import br.com.igor.servicofinanceiro.servico.LancamentoService;

@Tag(name = "Lançamentos", description = "Entradas e saídas de dinheiro: valor, data, descrição, conta e categoria.")
@SecurityRequirement(name = "bearer")
@RestController
@RequestMapping("/lancamentos")
public class LancamentoController {

    private final LancamentoService lancamentoService;

    public LancamentoController(LancamentoService lancamentoService) {
        this.lancamentoService = lancamentoService;
    }

    @GetMapping
    public List<LancamentoResponse> listar(@AuthenticationPrincipal Jwt jwt) {
        return lancamentoService.listar(UsuarioAtual.id(jwt));
    }

    @GetMapping("/{id}")
    public LancamentoResponse buscar(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return lancamentoService.buscar(id, UsuarioAtual.id(jwt));
    }

    // POST /lancamentos  { "descricao": "Mercado", "valor": 50.00, "data": "2026-12-10", "contaId": 1, "categoriaId": 1 }
    @PostMapping
    public ResponseEntity<LancamentoResponse> criar(@Valid @RequestBody LancamentoRequest dados,
                                                    @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED).body(lancamentoService.criar(dados, UsuarioAtual.id(jwt)));   // 201
    }

    @PutMapping("/{id}")
    public LancamentoResponse alterar(@PathVariable Long id, @Valid @RequestBody LancamentoRequest dados,
                                      @AuthenticationPrincipal Jwt jwt) {
        return lancamentoService.alterar(id, dados, UsuarioAtual.id(jwt));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        lancamentoService.excluir(id, UsuarioAtual.id(jwt));
        return ResponseEntity.noContent().build();   // 204
    }
}
