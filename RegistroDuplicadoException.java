package excecao;

public class RegistroDuplicadoException extends AgroLocException {
    public RegistroDuplicadoException(String entidade, Object chave) {
        super("Já existe " + entidade + " com a chave " + chave + ". Use outra chave ou altere o registro existente.");
    }
}
