package br.com.igor.servicofinanceiro.excecao;

// "não achei": conta, categoria, usuário... (vira HTTP 404 no TratadorDeErros)
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
