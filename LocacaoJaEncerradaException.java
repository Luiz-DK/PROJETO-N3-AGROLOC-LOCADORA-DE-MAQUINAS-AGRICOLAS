package excecao;

public class LocacaoJaEncerradaException extends AgroLocException {
    public LocacaoJaEncerradaException(int idLocacao) {
        super("A locação " + idLocacao + " já foi devolvida. Escolha uma locação em aberto.");
    }
}
