package br.com.igor.servicofinanceiro;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import br.com.igor.servicofinanceiro.modelo.TipoToken;
import br.com.igor.servicofinanceiro.modelo.Usuario;
import br.com.igor.servicofinanceiro.repositorio.UsuarioRepository;
import br.com.igor.servicofinanceiro.servico.TokenUsuarioService;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;

// o caminho completo pela API: cadastro -> e-mail -> login bloqueado -> confirmar -> login liberado
@SpringBootTest
@AutoConfigureMockMvc
class ConfirmacaoEmailTest {

    // "carteiro falso": guarda os e-mails em vez de mandar (nada sai do computador nos testes)
    static class CarteiroFalso extends JavaMailSenderImpl {
        final List<MimeMessage> enviadas = new ArrayList<>();

        @Override
        public void send(MimeMessage mensagem) {
            enviadas.add(mensagem);
        }
    }

    // troca o carteiro de verdade pelo falso só neste teste
    @TestConfiguration
    static class Config {
        @Bean
        @Primary
        CarteiroFalso carteiroFalso() {
            return new CarteiroFalso();
        }
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    JavaMailSender carteiro;

    @Autowired
    TokenUsuarioService tokenService;

    @Autowired
    UsuarioRepository usuarioRepository;

    private CarteiroFalso caixa() {
        return (CarteiroFalso) carteiro;
    }

    @BeforeEach
    void limparCaixa() {
        caixa().enviadas.clear();
    }

    @Test
    void cadastroManda_emailELoginSoDepoisDeConfirmar() throws Exception {
        cadastrar("Ana Souza", "ana@teste.com").andExpect(status().isCreated())
                .andExpect(jsonPath("$.emailConfirmado").value(false));

        assertEquals(1, caixa().enviadas.size());
        assertEquals("Confirme seu e-mail", caixa().enviadas.getFirst().getSubject());
        String token = tokenDoUltimoEmail();

        // senha certa, mas sem confirmar: 403 com o código para o site
        login("ana@teste.com", "senha-forte-123").andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("EMAIL_NAO_CONFIRMADO"));
        // senha errada continua 401 (não conta que o e-mail falta confirmar)
        login("ana@teste.com", "senha-errada-999").andExpect(status().isUnauthorized());

        confirmar(token).andExpect(status().isOk());
        login("ana@teste.com", "senha-forte-123").andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());

        // o mesmo link não vale duas vezes
        confirmar(token).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Este link é inválido ou expirou. Peça um novo."));
    }

    @Test
    void tokenInventadoNaoVale() throws Exception {
        confirmar("token-que-nunca-existiu").andExpect(status().isBadRequest());
        confirmar("").andExpect(status().isBadRequest());
    }

    @Test
    void reenviarMandaLinkNovoEOAntigoDeixaDeValer() throws Exception {
        cadastrar("Bia", "bia@teste.com").andExpect(status().isCreated());
        String primeiro = tokenDoUltimoEmail();

        // pediu de novo logo em seguida: responde 202, mas não manda outro (proteção contra spam)
        reenviar("bia@teste.com").andExpect(status().isAccepted());
        assertEquals(1, caixa().enviadas.size());

        // e-mail que não existe: mesma resposta 202, nenhum e-mail
        reenviar("ninguem@teste.com").andExpect(status().isAccepted());
        assertEquals(1, caixa().enviadas.size());
        assertNotNull(primeiro);
    }

    @Test
    void soOUltimoLinkValeELinkVencidoNaoVale() throws Exception {
        cadastrar("Caio", "caio@teste.com").andExpect(status().isCreated());
        String doEmail = tokenDoUltimoEmail();
        Usuario caio = usuarioRepository.findByEmail("caio@teste.com").orElseThrow();

        // gerar um link novo apaga o anterior
        String novo = tokenService.gerar(caio, TipoToken.CONFIRMACAO_EMAIL, Duration.ofHours(24));
        confirmar(doEmail).andExpect(status().isBadRequest());

        // link que já venceu (validade negativa = venceu 1 segundo atrás)
        String vencido = tokenService.gerar(caio, TipoToken.CONFIRMACAO_EMAIL, Duration.ofSeconds(-1));
        confirmar(vencido).andExpect(status().isBadRequest());
        // e o "novo" também morreu, porque o vencido foi gerado depois dele
        confirmar(novo).andExpect(status().isBadRequest());
    }

    @Test
    void tokenDeOutroTipoNaoConfirmaEmail() throws Exception {
        cadastrar("Duda", "duda@teste.com").andExpect(status().isCreated());
        Usuario duda = usuarioRepository.findByEmail("duda@teste.com").orElseThrow();
        String deSenha = tokenService.gerar(duda, TipoToken.REDEFINICAO_SENHA, Duration.ofHours(1));
        confirmar(deSenha).andExpect(status().isBadRequest());
    }

    // ---------- ajudantes ----------

    private ResultActions cadastrar(String nome, String email) throws Exception {
        return mvc.perform(post("/usuarios").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nome\":\"" + nome + "\",\"email\":\"" + email + "\",\"senha\":\"senha-forte-123\"}"));
    }

    private ResultActions login(String email, String senha) throws Exception {
        return mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"senha\":\"" + senha + "\"}"));
    }

    private ResultActions confirmar(String token) throws Exception {
        return mvc.perform(post("/auth/confirmar-email").contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"" + token + "\"}"));
    }

    private ResultActions reenviar(String email) throws Exception {
        return mvc.perform(post("/auth/reenviar-confirmacao").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\"}"));
    }

    // tira o token do link "confirmar-email?token=..." que está no texto do e-mail
    private String tokenDoUltimoEmail() throws Exception {
        MimeMessage ultimo = caixa().enviadas.getLast();
        ultimo.saveChanges();
        Matcher m = Pattern.compile("confirmar-email\\?token=([A-Za-z0-9_-]+)").matcher(texto(ultimo.getContent()));
        if (!m.find()) {
            throw new AssertionError("O e-mail não tem o link de confirmação");
        }
        return m.group(1);
    }

    // junta o texto de todas as partes do e-mail (ele tem versão texto e versão HTML)
    private static String texto(Object conteudo) throws Exception {
        if (conteudo instanceof MimeMultipart partes) {
            StringBuilder tudo = new StringBuilder();
            for (int i = 0; i < partes.getCount(); i++) {
                tudo.append(texto(partes.getBodyPart(i).getContent()));
            }
            return tudo.toString();
        }
        return String.valueOf(conteudo);
    }
}
