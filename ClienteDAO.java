package dao;

import model.Cliente;

import java.nio.file.Path;

public class ClienteDAO extends RepositorioArquivo<Cliente, String> {
    public ClienteDAO() {
        this(Path.of("dados", "clientes.txt"));
    }

    public ClienteDAO(Path arquivo) {
        super(arquivo, "Cliente");
    }

    @Override
    protected String paraLinha(Cliente c) {
        return String.join(SEPARADOR, campo(c.getDocumento()), campo(c.getNome()),
                campo(c.getCidade()), campo(c.getTelefone()));
    }

    @Override
    protected Cliente deLinha(String linha) {
        String[] p = separar(linha, 4);
        return new Cliente(p[0], p[1], p[2], p[3]);
    }

    @Override
    protected String chaveDe(Cliente c) {
        return c.getDocumento();
    }
}
