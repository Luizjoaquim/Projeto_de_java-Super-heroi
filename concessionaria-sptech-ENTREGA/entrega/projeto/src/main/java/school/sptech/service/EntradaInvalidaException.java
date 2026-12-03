package school.sptech.service;

/**
 * Sinaliza dados digitados pelo usuário que não passam na validação da interface.
 * A mensagem já é amigável e pode ser exibida diretamente.
 */
public class EntradaInvalidaException extends RuntimeException {
    public EntradaInvalidaException(String message) {
        super(message);
    }
}
