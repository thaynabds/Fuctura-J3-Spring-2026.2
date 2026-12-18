package br.com.fuctura.biblioteca.sabado.exception;

/** Operação recusada porque entra em conflito com dados já existentes (HTTP 409). */
public class ConflitoException extends RuntimeException {

    public ConflitoException(String message) {
        super(message);
    }
}
