package br.com.igor.servicofinanceiro.modelo;

// para que serve um token mandado por e-mail
public enum TipoToken {
    CONFIRMACAO_EMAIL,   // link "Confirmar e-mail" do cadastro
    REDEFINICAO_SENHA    // link "Criar nova senha" (próximo passo)
}
