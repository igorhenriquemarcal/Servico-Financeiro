package br.com.igor.servicofinanceiro.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.igor.servicofinanceiro.dto.LoginRequest;
import br.com.igor.servicofinanceiro.dto.TokenResponse;
import br.com.igor.servicofinanceiro.servico.AutenticacaoService;

@Tag(name = "Autenticação", description = "Login: troca e-mail e senha por um token JWT.")
@RestController
@RequestMapping("/auth")
public class AutenticacaoController {

    private final AutenticacaoService autenticacaoService;

    public AutenticacaoController(AutenticacaoService autenticacaoService) {
        this.autenticacaoService = autenticacaoService;
    }

    // POST /auth/login  { "email": "...", "senha": "..." }  -> 200 { "token": "eyJ...", "tipo": "Bearer", ... }
    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest dados) {
        return autenticacaoService.login(dados);
    }
}
