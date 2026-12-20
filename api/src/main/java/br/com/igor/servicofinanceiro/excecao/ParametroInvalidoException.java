package br.com.igor.servicofinanceiro.excecao;

// um parâmetro da URL veio com valor fora do permitido (ex.: ?meses=50)
// (vira HTTP 400 Bad Request no TratadorDeErros)
public class ParametroInvalidoException extends RuntimeException {

    public ParametroInvalidoException(String mensagem) {
        super(mensagem);
    }
}
