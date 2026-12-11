package service;

import dao.Repositorio;
import excecao.AgroLocException;
import excecao.LocacaoJaEncerradaException;
import excecao.MaquinaIndisponivelException;
import model.Cliente;
import model.Locacao;
import model.Maquina;
import model.Situacao;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Regras de locar e devolver. Nem a tela nem o DAO carregam essas regras. */
public class LocacaoService {
    private final Repositorio<Cliente, String> clientes;
    private final Repositorio<Maquina, String> maquinas;
    private final Repositorio<Locacao, Integer> locacoes;

    public LocacaoService(Repositorio<Cliente, String> clientes, Repositorio<Maquina, String> maquinas,
                          Repositorio<Locacao, Integer> locacoes) {
        this.clientes = clientes;
        this.maquinas = maquinas;
        this.locacoes = locacoes;
    }

    public Locacao locar(String documentoCliente, String codigoMaquina, LocalDate inicio, LocalDate prevista)
            throws IOException, AgroLocException {
        Cliente cliente = clientes.buscar(Cliente.somenteDigitos(documentoCliente));
        Maquina maquina = maquinas.buscar(codigoMaquina.trim());
        if (maquina.getSituacao() != Situacao.DISPONIVEL) {
            throw new MaquinaIndisponivelException(maquina.getCodigo());
        }
        Locacao locacao = new Locacao(cliente, maquina, inicio, prevista);
        locacoes.salvar(locacao);
        mudarSituacao(maquina, Situacao.LOCADA);
        return locacao;
    }

    /** Calcula uma locação sem gravar nada: serve para mostrar o valor previsto antes de locar. */
    public Locacao simular(Cliente cliente, Maquina maquina, LocalDate inicio, LocalDate prevista) {
        return new Locacao(cliente, maquina, inicio, prevista);
    }

    public Locacao devolver(int idLocacao, LocalDate dataReal) throws IOException, AgroLocException {
        Locacao locacao = locacoes.buscar(idLocacao);
        if (!locacao.isEmAberto()) {
            throw new LocacaoJaEncerradaException(idLocacao);
        }
        locacao.registrarDevolucao(dataReal);
        locacoes.atualizar(locacao);
        mudarSituacao(maquinas.buscar(locacao.getMaquina().getCodigo()), Situacao.DISPONIVEL);
        return locacao;
    }

    public List<Locacao> locacoesEmAberto() throws IOException {
        List<Locacao> emAberto = new ArrayList<>();
        for (Locacao locacao : locacoes.listar()) {
            if (locacao.isEmAberto()) {
                emAberto.add(locacao);
            }
        }
        return emAberto;
    }

    private void mudarSituacao(Maquina maquina, Situacao situacao) throws IOException, AgroLocException {
        maquina.setSituacao(situacao);
        maquinas.atualizar(maquina);
    }
}
