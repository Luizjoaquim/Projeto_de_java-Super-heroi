package SuperHeroi.Exceptions;

/** Exceção-base para erros esperados pelas regras de negócio do cadastro. */
public class ErroDominioException extends RuntimeException {
    public ErroDominioException(String mensagem) {
        super(mensagem);
    }
}
