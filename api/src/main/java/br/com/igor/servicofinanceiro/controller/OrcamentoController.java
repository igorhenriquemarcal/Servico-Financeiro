package br.com.igor.servicofinanceiro.controller;

import java.time.YearMonth;

import io.swagger.v3.oas.annotations.Parameter;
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

import br.com.igor.servicofinanceiro.dto.OrcamentoRequest;
import br.com.igor.servicofinanceiro.dto.OrcamentoResponse;
import br.com.igor.servicofinanceiro.dto.ResumoOrcamentos;
import br.com.igor.servicofinanceiro.seguranca.UsuarioAtual;
import br.com.igor.servicofinanceiro.servico.OrcamentoService;

@Tag(name = "Orçamentos", description = "Limite de gasto por categoria de despesa em cada mês.")
@SecurityRequirement(name = "bearer")
@RestController
@RequestMapping("/orcamentos")
public class OrcamentoController {

    private final OrcamentoService orcamentoService;

    public OrcamentoController(OrcamentoService orcamentoService) {
        this.orcamentoService = orcamentoService;
    }

    // GET /orcamentos?mes=2026-12   (sem ?mes = mês atual)
    // devolve o total do mês + cada orçamento com quanto já foi gasto
    @GetMapping
    public ResumoOrcamentos listar(
            @Parameter(description = "Mês no formato AAAA-MM. Se não vier, usa o mês atual.", example = "2026-12")
            @RequestParam(required = false) YearMonth mes,
            @AuthenticationPrincipal Jwt jwt) {
        return orcamentoService.listar(UsuarioAtual.id(jwt), (mes == null) ? YearMonth.now() : mes);
    }

    @GetMapping("/{id}")
    public OrcamentoResponse buscar(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return orcamentoService.buscar(id, UsuarioAtual.id(jwt));
    }

    // POST /orcamentos  { "categoriaId": 1, "mes": "2026-12", "limite": 800.00 }
    @PostMapping
    public ResponseEntity<OrcamentoResponse> criar(@Valid @RequestBody OrcamentoRequest dados,
                                                   @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orcamentoService.criar(dados, UsuarioAtual.id(jwt)));   // 201
    }

    @PutMapping("/{id}")
    public OrcamentoResponse alterar(@PathVariable Long id, @Valid @RequestBody OrcamentoRequest dados,
                                     @AuthenticationPrincipal Jwt jwt) {
        return orcamentoService.alterar(id, dados, UsuarioAtual.id(jwt));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        orcamentoService.excluir(id, UsuarioAtual.id(jwt));
        return ResponseEntity.noContent().build();   // 204
    }
}
