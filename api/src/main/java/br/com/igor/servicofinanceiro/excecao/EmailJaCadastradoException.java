package br.com.igor.servicofinanceiro.excecao;

// lançada quando alguém tenta se cadastrar com um e-mail que já existe (vira HTTP 409 no TratadorDeErros)
public class EmailJaCadastradoException extends RuntimeException {

    public EmailJaCadastradoException() {
        super("Já existe uma conta com este e-mail.");
    }
}
