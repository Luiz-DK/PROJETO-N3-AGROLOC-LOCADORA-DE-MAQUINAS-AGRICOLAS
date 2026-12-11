package excecao;

public class RegistroNaoEncontradoException extends AgroLocException {
    public RegistroNaoEncontradoException(String entidade, Object chave) {
        super(entidade + " não encontrado(a): " + chave + ". Confira o valor informado ou cadastre o registro antes.");
    }
}
