package br.com.igor.servicofinanceiro.excecao;

// e-mail e senha certos, mas o cadastro ainda não foi confirmado (vira HTTP 403 no TratadorDeErros)
public class EmailNaoConfirmadoException extends RuntimeException {

    // código fixo que o site lê para mostrar o botão "reenviar e-mail" (a mensagem pode mudar; o código não)
    public static final String CODIGO = "EMAIL_NAO_CONFIRMADO";

    public EmailNaoConfirmadoException() {
        super("Confirme seu e-mail antes de entrar. Procure o link que enviamos na sua caixa de entrada.");
    }
}
