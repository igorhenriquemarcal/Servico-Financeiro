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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.igor.servicofinanceiro.dto.CategoriaRequest;
import br.com.igor.servicofinanceiro.dto.CategoriaResponse;
import br.com.igor.servicofinanceiro.modelo.TipoCategoria;
import br.com.igor.servicofinanceiro.seguranca.UsuarioAtual;
import br.com.igor.servicofinanceiro.servico.CategoriaService;

@Tag(name = "Categorias", description = "As etiquetas dos lançamentos: despesas (Alimentação, Lazer...) e receitas (Salário...).")
@SecurityRequirement(name = "bearer")
@RestController
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    // GET /categorias            -> todas
    // GET /categorias?tipo=DESPESA -> só as de despesa (o "?tipo=" é opcional: required = false)
    @GetMapping
    public List<CategoriaResponse> listar(@RequestParam(required = false) TipoCategoria tipo,
                                          @AuthenticationPrincipal Jwt jwt) {
        return categoriaService.listar(UsuarioAtual.id(jwt), tipo);
    }

    @GetMapping("/{id}")
    public CategoriaResponse buscar(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return categoriaService.buscar(id, UsuarioAtual.id(jwt));
    }

    // POST /categorias  { "nome": "Pets", "tipo": "DESPESA" }
    @PostMapping
    public ResponseEntity<CategoriaResponse> criar(@Valid @RequestBody CategoriaRequest dados,
                                                   @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaService.criar(dados, UsuarioAtual.id(jwt)));   // 201
    }

    @PutMapping("/{id}")
    public CategoriaResponse alterar(@PathVariable Long id, @Valid @RequestBody CategoriaRequest dados,
                                     @AuthenticationPrincipal Jwt jwt) {
        return categoriaService.alterar(id, dados, UsuarioAtual.id(jwt));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        categoriaService.excluir(id, UsuarioAtual.id(jwt));
        return ResponseEntity.noContent().build();   // 204
    }
}
