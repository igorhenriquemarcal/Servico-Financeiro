package br.com.igor.servicofinanceiro.excecao;

// "já existe" ou "não dá por causa de outro dado": e-mail repetido, nome de conta repetido...
// (vira HTTP 409 Conflict no TratadorDeErros)
public class ConflitoException extends RuntimeException {

    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
