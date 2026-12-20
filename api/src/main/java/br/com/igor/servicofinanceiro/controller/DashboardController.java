package br.com.igor.servicofinanceiro.controller;

import java.time.YearMonth;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.igor.servicofinanceiro.dto.DashboardResponse;
import br.com.igor.servicofinanceiro.seguranca.UsuarioAtual;
import br.com.igor.servicofinanceiro.servico.DashboardService;

@Tag(name = "Dashboard", description = "Resumo do mês: receitas, despesas, gastos por categoria e evolução.")
@SecurityRequirement(name = "bearer")
@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    // GET /dashboard?mes=2026-12&meses=12   (sem ?mes = mês atual; sem ?meses = 6)
    @GetMapping
    public DashboardResponse montar(
            @Parameter(description = "Mês no formato AAAA-MM. Se não vier, usa o mês atual.", example = "2026-12")
            @RequestParam(required = false) YearMonth mes,
            @Parameter(description = "Quantos meses o gráfico de evolução mostra, contando o mês escolhido (1 a 12).", example = "6")
            @RequestParam(defaultValue = "" + DashboardService.MESES_PADRAO) int meses,
            @AuthenticationPrincipal Jwt jwt) {
        return dashboardService.montar(UsuarioAtual.id(jwt), (mes == null) ? YearMonth.now() : mes, meses);
    }
}
