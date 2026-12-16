package br.com.igor.servicofinanceiro.excecao;

// e-mail ou senha errados no login (vira HTTP 401 no TratadorDeErros).
// A mensagem é a MESMA nos dois casos de propósito: assim ninguém descobre quais e-mails têm conta.
public class CredenciaisInvalidasException extends RuntimeException {

    public CredenciaisInvalidasException() {
        super("E-mail ou senha incorretos.");
    }
}
