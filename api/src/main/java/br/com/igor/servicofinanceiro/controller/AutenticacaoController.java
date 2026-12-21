package br.com.igor.servicofinanceiro.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.igor.servicofinanceiro.dto.ConfirmarEmailRequest;
import br.com.igor.servicofinanceiro.dto.EmailRequest;
import br.com.igor.servicofinanceiro.dto.LoginRequest;
import br.com.igor.servicofinanceiro.dto.MensagemResponse;
import br.com.igor.servicofinanceiro.dto.RedefinirSenhaRequest;
import br.com.igor.servicofinanceiro.dto.TokenResponse;
import br.com.igor.servicofinanceiro.servico.AutenticacaoService;
import br.com.igor.servicofinanceiro.servico.ConfirmacaoEmailService;
import br.com.igor.servicofinanceiro.servico.RedefinicaoSenhaService;

@Tag(name = "Autenticação", description = "Login (troca e-mail e senha por um token JWT), confirmação do e-mail e recuperação de senha.")
@RestController
@RequestMapping("/auth")
public class AutenticacaoController {

    private final AutenticacaoService autenticacaoService;
    private final ConfirmacaoEmailService confirmacaoEmailService;
    private final RedefinicaoSenhaService redefinicaoSenhaService;

    public AutenticacaoController(AutenticacaoService autenticacaoService,
                                  ConfirmacaoEmailService confirmacaoEmailService,
                                  RedefinicaoSenhaService redefinicaoSenhaService) {
        this.autenticacaoService = autenticacaoService;
        this.confirmacaoEmailService = confirmacaoEmailService;
        this.redefinicaoSenhaService = redefinicaoSenhaService;
    }

    // POST /auth/login  { "email": "...", "senha": "..." }  -> 200 { "token": "eyJ...", "tipo": "Bearer", ... }
    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest dados) {
        return autenticacaoService.login(dados);
    }

    // POST /auth/confirmar-email  { "token": "..." }  -> o site chama quando a pessoa abre o link do e-mail
    @PostMapping("/confirmar-email")
    public MensagemResponse confirmarEmail(@Valid @RequestBody ConfirmarEmailRequest dados) {
        confirmacaoEmailService.confirmar(dados.token());
        return new MensagemResponse("E-mail confirmado! Agora você já pode entrar.");
    }

    // POST /auth/reenviar-confirmacao  { "email": "..." }  -> 202 sempre, exista o e-mail ou não
    @PostMapping("/reenviar-confirmacao")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public MensagemResponse reenviarConfirmacao(@Valid @RequestBody EmailRequest dados) {
        confirmacaoEmailService.reenviar(dados.email());
        return new MensagemResponse(
                "Se este e-mail estiver cadastrado e ainda não confirmado, enviamos um novo link. Confira sua caixa de entrada.");
    }

    // POST /auth/esqueci-senha  { "email": "..." }  -> 202 sempre, exista o e-mail ou não
    @PostMapping("/esqueci-senha")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public MensagemResponse esqueciSenha(@Valid @RequestBody EmailRequest dados) {
        redefinicaoSenhaService.pedir(dados.email());
        return new MensagemResponse(
                "Se este e-mail estiver cadastrado, enviamos um link para criar uma nova senha. Confira sua caixa de entrada.");
    }

    // POST /auth/redefinir-senha  { "token": "...", "novaSenha": "..." }  -> o site chama na tela "Nova senha"
    @PostMapping("/redefinir-senha")
    public MensagemResponse redefinirSenha(@Valid @RequestBody RedefinirSenhaRequest dados) {
        redefinicaoSenhaService.redefinir(dados.token(), dados.novaSenha());
        return new MensagemResponse("Senha alterada! Agora você já pode entrar com a senha nova.");
    }
}
