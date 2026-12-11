package br.com.aluguelcarros.exception;

public class TokenRecuperacaoInvalidoException extends RuntimeException {

    public TokenRecuperacaoInvalidoException(String mensagem) {
        super(mensagem);
    }

    public TokenRecuperacaoInvalidoException(String mensagem, Throwable cause) {
        super(mensagem, cause);
    }
}
