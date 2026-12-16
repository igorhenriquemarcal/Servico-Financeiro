package br.com.igor.servicofinanceiro.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

// dados que aparecem no topo do Swagger + o botão "Authorize", onde se cola o token do login
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Serviço Financeiro API",
        version = "v1",
        description = "Controle de gastos pessoais. Faça login em /auth/login e cole o token no botão Authorize."))
@SecurityScheme(name = "bearer", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class DocumentacaoConfig {
}
