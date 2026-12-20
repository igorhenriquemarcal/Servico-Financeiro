package br.com.igor.servicofinanceiro.servico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;

class EmailServiceTest {

    // "carteiro falso": em vez de entregar, guarda as mensagens numa lista para o teste conferir
    static class CarteiroFalso extends JavaMailSenderImpl {
        final List<MimeMessage> enviadas = new ArrayList<>();

        @Override
        public void send(MimeMessage mensagem) {
            enviadas.add(mensagem);
        }
    }

    private final CarteiroFalso carteiro = new CarteiroFalso();
    private final EmailService emailService =
            new EmailService(carteiro, "Serviço Financeiro <nao-responda@teste.local>", "http://site.local/");

    @Test
    void montaLinkSemBarraDupla() {
        assertEquals("http://site.local/confirmar-email?token=abc", emailService.link("/confirmar-email?token=abc"));
    }

    @Test
    void enviaEmailComAssuntoDestinatarioEBotao() throws Exception {
        emailService.enviarComBotao("igor@teste.com", "Confirme seu e-mail", "Olá, Igor!",
                "Falta só confirmar.", "Confirmar e-mail", "http://site.local/confirmar-email?token=abc");

        assertEquals(1, carteiro.enviadas.size());
        MimeMessage mensagem = carteiro.enviadas.getFirst();
        assertEquals("Confirme seu e-mail", mensagem.getSubject());
        assertEquals("igor@teste.com", mensagem.getAllRecipients()[0].toString());

        String html = conteudoHtml(mensagem);
        assertTrue(html.contains("Olá, Igor!"));
        assertTrue(html.contains("href=\"http://site.local/confirmar-email?token=abc\""));
    }

    @Test
    void textoDaPessoaNaoViraHtml() throws Exception {
        // se alguém se cadastrar com o nome "<script>", isso tem que aparecer como texto no e-mail
        emailService.enviarComBotao("igor@teste.com", "Assunto", "Olá, <script>alert(1)</script>!",
                "texto", "Botão", "http://site.local/x");

        String html = conteudoHtml(carteiro.enviadas.getFirst());
        assertFalse(html.contains("<script>"));
        assertTrue(html.contains("&lt;script&gt;"));
    }

    // a mensagem tem 2 versões (texto e HTML) dentro de "caixas" (multipart): procura a parte HTML
    private static String conteudoHtml(MimeMessage mensagem) throws Exception {
        mensagem.saveChanges();
        return procurarHtml(mensagem.getContent());
    }

    private static String procurarHtml(Object conteudo) throws Exception {
        if (conteudo instanceof MimeMultipart partes) {
            for (int i = 0; i < partes.getCount(); i++) {
                var parte = partes.getBodyPart(i);
                if (parte.isMimeType("text/html")) {
                    return (String) parte.getContent();
                }
                String achado = procurarHtml(parte.getContent());
                if (achado != null) {
                    return achado;
                }
            }
        }
        return null;
    }
}
