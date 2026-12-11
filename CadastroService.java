package service;

import dao.Repositorio;
import excecao.AgroLocException;
import excecao.ExclusaoNaoPermitidaException;
import model.Cliente;
import model.Locacao;
import model.Maquina;

import java.io.IOException;
import java.util.List;

/** Cadastro de clientes e máquinas, incluindo a regra de integridade na exclusão. */
public class CadastroService {
    private final Repositorio<Cliente, String> clientes;
    private final Repositorio<Maquina, String> maquinas;
    private final Repositorio<Locacao, Integer> locacoes;

    public CadastroService(Repositorio<Cliente, String> clientes, Repositorio<Maquina, String> maquinas,
                           Repositorio<Locacao, Integer> locacoes) {
        this.clientes = clientes;
        this.maquinas = maquinas;
        this.locacoes = locacoes;
    }

    public void cadastrarCliente(Cliente cliente) throws IOException, AgroLocException {
        clientes.salvar(cliente);
    }

    public void cadastrarMaquina(Maquina maquina) throws IOException, AgroLocException {
        maquinas.salvar(maquina);
    }

    public List<Cliente> listarClientes() throws IOException {
        return clientes.listar();
    }

    public List<Maquina> listarMaquinas() throws IOException {
        return maquinas.listar();
    }

    public void atualizarCliente(Cliente cliente) throws IOException, AgroLocException {
        clientes.atualizar(cliente);
    }

    /** Alterar dados da máquina não muda a situação (disponível/locada): ela é preservada. */
    public void atualizarMaquina(Maquina maquina) throws IOException, AgroLocException {
        maquina.setSituacao(maquinas.buscar(maquina.getCodigo()).getSituacao());
        maquinas.atualizar(maquina);
    }

    public void excluirCliente(String documento) throws IOException, AgroLocException {
        String chave = Cliente.somenteDigitos(documento);
        Cliente cliente = clientes.buscar(chave);
        long total = locacoes.listar().stream().filter(l -> l.getCliente().getDocumento().equals(chave)).count();
        if (total > 0) {
            throw new ExclusaoNaoPermitidaException("Não é possível excluir o cliente " + cliente.getNome()
                    + ": ele tem " + total + " locação(ões) registrada(s). "
                    + "Clientes com histórico de locação devem ser mantidos.");
        }
        clientes.remover(chave);
    }

    public void excluirMaquina(String codigo) throws IOException, AgroLocException {
        String chave = codigo.trim();
        Maquina maquina = maquinas.buscar(chave);
        long total = locacoes.listar().stream().filter(l -> l.getMaquina().getCodigo().equals(chave)).count();
        if (total > 0) {
            throw new ExclusaoNaoPermitidaException("Não é possível excluir a máquina " + maquina.getCodigo()
                    + ": ela tem " + total + " locação(ões) registrada(s). "
                    + "Máquinas com histórico de locação devem ser mantidas.");
        }
        maquinas.remover(chave);
    }
}
