package excecao;

/** Raiz da hierarquia de exceções de negócio do AgroLoc (checked). */
public class AgroLocException extends Exception {
    public AgroLocException(String mensagem) {
        super(mensagem);
    }
}
