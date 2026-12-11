package dao;

import excecao.AgroLocException;
import excecao.RegistroDuplicadoException;
import model.Cliente;
import model.Locacao;
import model.Maquina;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;

/**
 * Formato da linha: id;documentoCliente;codigoMaquina;inicio;prevista;real
 * Guarda só as chaves do cliente e da máquina; os objetos são recuperados dos outros repositórios.
 */
public class LocacaoDAO extends RepositorioArquivo<Locacao, Integer> {
    private final Repositorio<Cliente, String> clientes;
    private final Repositorio<Maquina, String> maquinas;

    public LocacaoDAO(Repositorio<Cliente, String> clientes, Repositorio<Maquina, String> maquinas) {
        this(Path.of("dados", "locacoes.txt"), clientes, maquinas);
    }

    public LocacaoDAO(Path arquivo, Repositorio<Cliente, String> clientes,
                      Repositorio<Maquina, String> maquinas) {
        super(arquivo, "Locação");
        this.clientes = clientes;
        this.maquinas = maquinas;
    }

    @Override
    public void salvar(Locacao locacao) throws IOException, RegistroDuplicadoException {
        if (locacao.getId() == 0) {
            locacao.setId(proximoId());
        }
        super.salvar(locacao);
    }

    private int proximoId() throws IOException {
        int maior = 0;
        for (Locacao l : listar()) {
            maior = Math.max(maior, l.getId());
        }
        return maior + 1;
    }

    @Override
    protected String paraLinha(Locacao l) {
        String dataReal = l.getDataReal() == null ? "" : l.getDataReal().toString();
        return String.join(SEPARADOR, String.valueOf(l.getId()), l.getCliente().getDocumento(),
                l.getMaquina().getCodigo(), l.getDataInicio().toString(), l.getDataPrevista().toString(), dataReal);
    }

    @Override
    protected Locacao deLinha(String linha) throws AgroLocException, IOException {
        String[] p = separar(linha, 6);
        Locacao locacao = new Locacao(Integer.parseInt(p[0]), clientes.buscar(p[1]), maquinas.buscar(p[2]),
                LocalDate.parse(p[3]), LocalDate.parse(p[4]));
        if (!p[5].isEmpty()) {
            locacao.registrarDevolucao(LocalDate.parse(p[5]));
        }
        return locacao;
    }

    @Override
    protected Integer chaveDe(Locacao l) {
        return l.getId();
    }
}
