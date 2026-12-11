package view;

import service.ExportadorCsv;
import service.RelatorioService;
import model.Maquina;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Aba de relatórios. Os números vêm prontos do {@link RelatorioService}. */
public class PainelRelatorios extends JPanel implements Atualizavel {
    private final RelatorioService relatorio;
    private final ExportadorCsv exportador;
    private final JLabel lblReceitaTotal = new JLabel();
    private final JLabel lblMultas = new JLabel();
    private final TabelaSomenteLeitura tabelaReceita = new TabelaSomenteLeitura("Tipo de máquina", "Receita");
    private final TabelaSomenteLeitura tabelaDisponiveis =
            new TabelaSomenteLeitura("Código", "Tipo", "Modelo", "Diária");

    public PainelRelatorios(RelatorioService relatorio, ExportadorCsv exportador) {
        super(new BorderLayout(8, 8));
        this.relatorio = relatorio;
        this.exportador = exportador;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(montarResumo(), BorderLayout.NORTH);
        add(montarTabelas(), BorderLayout.CENTER);
        recarregar();
    }

    private JPanel montarResumo() {
        JButton exportar = new JButton("Exportar CSV...");
        exportar.addActionListener(e -> exportar());
        JPanel resumo = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 4));
        resumo.add(lblReceitaTotal);
        resumo.add(lblMultas);
        resumo.add(exportar);
        return resumo;
    }

    private JPanel montarTabelas() {
        JPanel tabelas = new JPanel(new GridLayout(1, 2, 8, 0));
        tabelas.add(comTitulo(tabelaReceita, "Receita por tipo (locações devolvidas)"));
        tabelas.add(comTitulo(tabelaDisponiveis, "Disponíveis, da menor para a maior diária"));
        return tabelas;
    }

    private static JScrollPane comTitulo(TabelaSomenteLeitura tabela, String titulo) {
        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBorder(BorderFactory.createTitledBorder(titulo));
        return rolagem;
    }

    @Override
    public void recarregar() {
        Mensagens.tratar(this, "relatórios", "Exportar CSV", this::atualizarNumeros);
    }

    private void atualizarNumeros() throws IOException {
        lblReceitaTotal.setText("Receita total: " + Formato.moeda(relatorio.receitaTotal()));
        lblMultas.setText("Total de multas: " + Formato.moeda(relatorio.totalMultas()));

        List<Object[]> receita = new ArrayList<>();
        for (Map.Entry<String, Double> linha : relatorio.receitaPorTipo().entrySet()) {
            receita.add(new Object[]{linha.getKey(), Formato.moeda(linha.getValue())});
        }
        tabelaReceita.preencher(receita);

        List<Object[]> disponiveis = new ArrayList<>();
        for (Maquina maquina : relatorio.disponiveisPorDiaria()) {
            disponiveis.add(new Object[]{maquina.getCodigo(), maquina.getTipo(), maquina.getModelo(),
                    Formato.moeda(maquina.getDiaria())});
        }
        tabelaDisponiveis.preencher(disponiveis);
    }

    private void exportar() {
        JFileChooser seletor = new JFileChooser();
        seletor.setSelectedFile(new File("relatorio-agroloc.csv"));
        if (seletor.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File arquivo = seletor.getSelectedFile();
        boolean exportou = Mensagens.tratar(this, "relatórios", "Exportar CSV",
                () -> exportador.exportar(arquivo.toPath()));
        if (exportou) {
            Mensagens.informar(this, "Relatório exportado", "Relatório gravado em:\n" + arquivo.getAbsolutePath());
        }
    }
}
