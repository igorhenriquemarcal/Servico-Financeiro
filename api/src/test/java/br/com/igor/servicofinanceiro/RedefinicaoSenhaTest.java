package br.com.igor.servicofinanceiro;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

// "esqueci minha senha" pela API: pedir o link -> e-mail -> trocar a senha -> entrar com a nova
@SpringBootTest
@AutoConfigureMockMvc
class RedefinicaoSenhaTest {

    static class CarteiroFalso extends JavaMailSenderImpl {
        final List<MimeMessage> enviadas = new ArrayList<>();

        @Override
        public void send(MimeMessage mensagem) {
            enviadas.add(mensagem);
        }
    }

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
    void trocaASenhaPeloLinkDoEmail() throws Exception {
        cadastrar("eva@teste.com");
        caixa().enviadas.clear();   // ignora o e-mail de confirmação do cadastro

        pedir("eva@teste.com").andExpect(status().isAccepted());
        assertEquals(1, caixa().enviadas.size());
        assertEquals("Crie uma nova senha", caixa().enviadas.getFirst().getSubject());
        String token = tokenDoUltimoEmail();

        redefinir(token, "senha-nova-456").andExpect(status().isOk());

        login("eva@teste.com", "senha-forte-123").andExpect(status().isUnauthorized());   // a antiga não vale mais
        // a nova vale, e o login entra direto: o link no e-mail também confirmou o cadastro
        login("eva@teste.com", "senha-nova-456").andExpect(status().isOk());

        // o mesmo link não troca a senha de novo
        redefinir(token, "outra-senha-789").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Este link é inválido ou expirou. Peça um novo."));
    }

    @Test
    void emailInexistenteRespondeIgualENaoMandaNada() throws Exception {
        pedir("fantasma@teste.com").andExpect(status().isAccepted())
                .andExpect(jsonPath("$.mensagem").exists());
        assertEquals(0, caixa().enviadas.size());
    }

    @Test
    void pedirDuasVezesSeguidasMandaSoUmEmail() throws Exception {
        cadastrar("fabi@teste.com");
        caixa().enviadas.clear();
        pedir("fabi@teste.com");
        pedir("fabi@teste.com");
        assertEquals(1, caixa().enviadas.size());
    }

    @Test
    void senhaCurtaTokenInventadoELinkVencidoNaoPassam() throws Exception {
        cadastrar("gabi@teste.com");
        caixa().enviadas.clear();
        pedir("gabi@teste.com");
        String token = tokenDoUltimoEmail();

        redefinir(token, "curta").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.novaSenha").exists());
        redefinir("token-inventado", "senha-nova-456").andExpect(status().isBadRequest());

        Usuario gabi = usuarioRepository.findByEmail("gabi@teste.com").orElseThrow();
        String vencido = tokenService.gerar(gabi, TipoToken.REDEFINICAO_SENHA, Duration.ofSeconds(-1));
        redefinir(vencido, "senha-nova-456").andExpect(status().isBadRequest());
    }

    @Test
    void linkDeConfirmacaoNaoServeParaTrocarSenha() throws Exception {
        cadastrar("hugo@teste.com");
        // o único e-mail é o de confirmação do cadastro: o token dele é de outro tipo
        String deConfirmacao = token(caixa().enviadas.getLast(), "confirmar-email");
        redefinir(deConfirmacao, "senha-nova-456").andExpect(status().isBadRequest());
    }

    // ---------- ajudantes ----------

    private void cadastrar(String email) throws Exception {
        mvc.perform(post("/usuarios").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nome\":\"Teste\",\"email\":\"" + email + "\",\"senha\":\"senha-forte-123\"}"))
                .andExpect(status().isCreated());
    }

    private ResultActions pedir(String email) throws Exception {
        return mvc.perform(post("/auth/esqueci-senha").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\"}"));
    }

    private ResultActions redefinir(String token, String novaSenha) throws Exception {
        return mvc.perform(post("/auth/redefinir-senha").contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"" + token + "\",\"novaSenha\":\"" + novaSenha + "\"}"));
    }

    private ResultActions login(String email, String senha) throws Exception {
        return mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"senha\":\"" + senha + "\"}"));
    }

    private String tokenDoUltimoEmail() throws Exception {
        return token(caixa().enviadas.getLast(), "nova-senha");
    }

    // tira o token de um link "/<pagina>?token=..." do e-mail
    private static String token(MimeMessage mensagem, String pagina) throws Exception {
        mensagem.saveChanges();
        Matcher m = Pattern.compile(pagina + "\\?token=([A-Za-z0-9_-]+)").matcher(texto(mensagem.getContent()));
        if (!m.find()) {
            throw new AssertionError("O e-mail não tem o link " + pagina);
        }
        return m.group(1);
    }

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
