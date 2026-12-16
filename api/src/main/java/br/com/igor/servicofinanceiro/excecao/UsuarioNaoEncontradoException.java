package br.com.igor.servicofinanceiro.excecao;

// o usuário do token não existe mais no banco (é um tipo de "não achei": 404)
public class UsuarioNaoEncontradoException extends RecursoNaoEncontradoException {

    public UsuarioNaoEncontradoException() {
        super("Usuário não encontrado.");
    }
}
