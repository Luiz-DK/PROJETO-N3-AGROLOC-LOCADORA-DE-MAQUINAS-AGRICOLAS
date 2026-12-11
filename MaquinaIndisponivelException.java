package excecao;

public class MaquinaIndisponivelException extends AgroLocException {
    public MaquinaIndisponivelException(String codigoMaquina) {
        super("A máquina " + codigoMaquina + " está locada e não pode ser locada de novo. "
                + "Escolha uma máquina disponível ou aguarde a devolução.");
    }
}
