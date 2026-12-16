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

import br.com.igor.servicofinanceiro.dto.ContaRequest;
import br.com.igor.servicofinanceiro.dto.ContaResponse;
import br.com.igor.servicofinanceiro.seguranca.UsuarioAtual;
import br.com.igor.servicofinanceiro.servico.ContaService;

// o garçom das contas. Todas as rotas exigem token (regra "anyRequest" do SegurancaConfig)
@Tag(name = "Contas", description = "Onde o dinheiro fica: conta corrente, poupança, cartão de crédito, dinheiro.")
@SecurityRequirement(name = "bearer")
@RestController
@RequestMapping("/contas")
public class ContaController {

    private final ContaService contaService;

    public ContaController(ContaService contaService) {
        this.contaService = contaService;
    }

    // GET /contas  -> só as contas de quem está logado
    @GetMapping
    public List<ContaResponse> listar(@AuthenticationPrincipal Jwt jwt) {
        return contaService.listar(UsuarioAtual.id(jwt));
    }

    // GET /contas/3
    @GetMapping("/{id}")
    public ContaResponse buscar(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return contaService.buscar(id, UsuarioAtual.id(jwt));
    }

    // POST /contas  { "nome": "Nubank", "tipo": "CONTA_CORRENTE", "saldoInicial": 1500.00 }
    @PostMapping
    public ResponseEntity<ContaResponse> criar(@Valid @RequestBody ContaRequest dados,
                                               @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED).body(contaService.criar(dados, UsuarioAtual.id(jwt)));   // 201
    }

    // PUT /contas/3  (manda a conta inteira de novo, com as mudanças)
    @PutMapping("/{id}")
    public ContaResponse alterar(@PathVariable Long id, @Valid @RequestBody ContaRequest dados,
                                 @AuthenticationPrincipal Jwt jwt) {
        return contaService.alterar(id, dados, UsuarioAtual.id(jwt));
    }

    // DELETE /contas/3
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        contaService.excluir(id, UsuarioAtual.id(jwt));
        return ResponseEntity.noContent().build();   // 204: deu certo, não há nada para devolver
    }
}
