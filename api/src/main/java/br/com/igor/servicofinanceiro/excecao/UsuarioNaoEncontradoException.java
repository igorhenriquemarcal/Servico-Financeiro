package br.com.igor.servicofinanceiro.excecao;

// o usuário do token não existe mais no banco (vira HTTP 404 no TratadorDeErros)
public class UsuarioNaoEncontradoException extends RuntimeException {

    public UsuarioNaoEncontradoException() {
        super("Usuário não encontrado.");
    }
}
