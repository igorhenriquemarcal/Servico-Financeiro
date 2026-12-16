package br.com.igor.servicofinanceiro.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.igor.servicofinanceiro.dto.NovoUsuarioRequest;
import br.com.igor.servicofinanceiro.dto.UsuarioResponse;
import br.com.igor.servicofinanceiro.seguranca.UsuarioAtual;
import br.com.igor.servicofinanceiro.servico.UsuarioService;

// o garçom dos usuários: recebe o pedido, passa para a cozinha (service) e devolve a resposta
@Tag(name = "Usuários", description = "Cadastro de novas contas (sem token) e dados de quem está logado (com token).")
@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // POST /usuarios  -> cria uma conta  { "nome": "Igor", "email": "igor@exemplo.com", "senha": "..." }
    // (liberado sem token: ver SegurancaConfig)
    @PostMapping
    public ResponseEntity<UsuarioResponse> cadastrar(@Valid @RequestBody NovoUsuarioRequest dados) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.cadastrar(dados));   // 201
    }

    // GET /usuarios/eu  -> quem é o dono do token (o site usa para mostrar o nome no topo)
    // @AuthenticationPrincipal Jwt = o Spring entrega aqui a pulseira já conferida
    @Operation(summary = "Dados de quem está logado")
    @SecurityRequirement(name = "bearer")
    @GetMapping("/eu")
    public UsuarioResponse eu(@AuthenticationPrincipal Jwt jwt) {
        return usuarioService.buscar(UsuarioAtual.id(jwt));
    }
}
