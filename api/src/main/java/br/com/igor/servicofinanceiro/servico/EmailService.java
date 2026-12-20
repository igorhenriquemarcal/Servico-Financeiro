package br.com.igor.servicofinanceiro.servico;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

// o "carteiro": monta o e-mail (com o visual do site) e entrega ao servidor SMTP.
// Quem decide QUANDO mandar (cadastro, esqueci a senha) são os outros services.
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender carteiro;
    private final String remetente;
    private final String urlSite;

    public EmailService(JavaMailSender carteiro,
                        @Value("${app.email.remetente}") String remetente,
                        @Value("${app.site.url}") String urlSite) {
        this.carteiro = carteiro;
        this.remetente = remetente;
        // tira a "/" do final, para "http://site/" + "/confirmar" não virar "//confirmar"
        this.urlSite = urlSite.replaceAll("/+$", "");
    }

    // endereço completo de uma página do site. Ex.: link("/confirmar-email?token=abc")
    public String link(String caminho) {
        return urlSite + caminho;
    }

    // e-mail com um título, um texto e um botão. Ex.: "Confirme seu e-mail" + [Confirmar e-mail]
    public void enviarComBotao(String para, String assunto, String titulo, String texto,
                               String textoBotao, String linkBotao) {
        // HtmlUtils.htmlEscape: se o nome da pessoa tiver "<b>", vira texto, e não HTML de verdade
        String html = MODELO
                .replace("{titulo}", HtmlUtils.htmlEscape(titulo, "UTF-8"))
                .replace("{texto}", HtmlUtils.htmlEscape(texto, "UTF-8"))
                .replace("{botao}", HtmlUtils.htmlEscape(textoBotao, "UTF-8"))
                .replace("{link}", HtmlUtils.htmlEscape(linkBotao, "UTF-8"));

        // versão só texto, para quem lê e-mail sem HTML
        String textoPuro = titulo + "\n\n" + texto + "\n\n" + textoBotao + ": " + linkBotao;

        try {
            MimeMessage mensagem = carteiro.createMimeMessage();
            // true = a mensagem tem 2 versões (texto e HTML); UTF-8 para os acentos chegarem certos
            MimeMessageHelper ajudante = new MimeMessageHelper(mensagem, true, "UTF-8");
            ajudante.setFrom(remetente);
            ajudante.setTo(para);
            ajudante.setSubject(assunto);
            ajudante.setText(textoPuro, html);
            carteiro.send(mensagem);
            log.info("E-mail \"{}\" enviado para {}", assunto, para);
        } catch (MessagingException e) {
            // erro ao MONTAR o e-mail (endereço mal escrito, por exemplo)
            throw new IllegalStateException("Não foi possível montar o e-mail: " + e.getMessage(), e);
        }
        // erro ao ENTREGAR (servidor fora do ar) sai como MailException: quem chamou decide o que fazer
    }

    // o visual do e-mail. Tabelas e estilos "inline" porque os programas de e-mail
    // (Gmail, Outlook...) ignoram boa parte do CSS moderno.
    private static final String MODELO = """
            <!DOCTYPE html>
            <html lang="pt-BR">
            <body style="margin:0;padding:0;background:#eef0f3;font-family:Arial,Helvetica,sans-serif;">
              <table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="padding:32px 12px;">
                <tr><td align="center">
                  <table role="presentation" width="100%" cellpadding="0" cellspacing="0"
                         style="max-width:480px;background:#ffffff;border-radius:24px;padding:32px;">
                    <tr><td>
                      <div style="display:inline-block;background:#c6f04a;border-radius:14px;padding:8px 12px;
                                  font-weight:bold;color:#0f172a;font-size:14px;">Serviço Financeiro</div>
                      <h1 style="margin:24px 0 8px;font-size:22px;color:#0f172a;">{titulo}</h1>
                      <p style="margin:0 0 24px;font-size:15px;line-height:1.5;color:#475569;">{texto}</p>
                      <a href="{link}" style="display:inline-block;background:#c6f04a;color:#0f172a;
                         text-decoration:none;font-weight:bold;font-size:14px;padding:12px 24px;border-radius:999px;">{botao}</a>
                      <p style="margin:24px 0 0;font-size:12px;line-height:1.5;color:#94a3b8;">
                        Se o botão não funcionar, copie este endereço no navegador:<br>
                        <span style="color:#475569;word-break:break-all;">{link}</span>
                      </p>
                    </td></tr>
                  </table>
                  <p style="margin:16px 0 0;font-size:12px;color:#94a3b8;">
                    Você recebeu este e-mail porque ele foi usado no Serviço Financeiro.
                  </p>
                </td></tr>
              </table>
            </body>
            </html>
            """;
}
