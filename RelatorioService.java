package service;

import dao.Repositorio;
import model.Locacao;
import model.Maquina;
import model.Situacao;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Relatórios. Receita conta só locações já devolvidas (as em aberto ainda não têm total final). */
public class RelatorioService {
    private final Repositorio<Maquina, String> maquinas;
    private final Repositorio<Locacao, Integer> locacoes;

    public RelatorioService(Repositorio<Maquina, String> maquinas, Repositorio<Locacao, Integer> locacoes) {
        this.maquinas = maquinas;
        this.locacoes = locacoes;
    }

    public Map<String, Double> receitaPorTipo() throws IOException {
        Map<String, Double> receita = new TreeMap<>();
        for (Locacao locacao : locacoesDevolvidas()) {
            receita.merge(locacao.getMaquina().getTipo(), locacao.getTotal(), Double::sum);
        }
        return receita;
    }

    public double receitaTotal() throws IOException {
        double total = 0;
        for (Locacao locacao : locacoesDevolvidas()) {
            total += locacao.getTotal();
        }
        return total;
    }

    public double totalMultas() throws IOException {
        double total = 0;
        for (Locacao locacao : locacoesDevolvidas()) {
            total += locacao.getMulta();
        }
        return total;
    }

    /** Disponíveis da menor para a maior diária; empate desfeito pelo código. */
    public List<Maquina> disponiveisPorDiaria() throws IOException {
        List<Maquina> disponiveis = new ArrayList<>();
        for (Maquina maquina : maquinas.listar()) {
            if (maquina.getSituacao() == Situacao.DISPONIVEL) {
                disponiveis.add(maquina);
            }
        }
        disponiveis.sort(Comparator.comparingDouble(Maquina::getDiaria).thenComparing(Maquina::getCodigo));
        return disponiveis;
    }

    private List<Locacao> locacoesDevolvidas() throws IOException {
        List<Locacao> devolvidas = new ArrayList<>();
        for (Locacao locacao : locacoes.listar()) {
            if (!locacao.isEmAberto()) {
                devolvidas.add(locacao);
            }
        }
        return devolvidas;
    }
}
