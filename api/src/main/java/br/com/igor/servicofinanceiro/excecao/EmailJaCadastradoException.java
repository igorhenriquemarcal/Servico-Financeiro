package br.com.igor.servicofinanceiro.excecao;

// alguém tentou se cadastrar com um e-mail que já existe (é um tipo de conflito: 409)
public class EmailJaCadastradoException extends ConflitoException {

    public EmailJaCadastradoException() {
        super("Já existe uma conta com este e-mail.");
    }
}
