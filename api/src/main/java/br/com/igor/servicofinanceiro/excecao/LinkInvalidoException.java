package br.com.igor.servicofinanceiro.excecao;

// link de e-mail que não vale: não existe, já foi usado ou venceu (vira HTTP 400 no TratadorDeErros).
// A mensagem é a mesma nos 3 casos: não precisamos contar qual foi.
public class LinkInvalidoException extends RuntimeException {

    public LinkInvalidoException() {
        super("Este link é inválido ou expirou. Peça um novo.");
    }
}
