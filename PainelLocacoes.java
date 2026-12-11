package view;

import excecao.AgroLocException;
import model.Cliente;
import model.Locacao;
import model.Maquina;
import service.CadastroService;
import service.LocacaoService;
import service.RelatorioService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Aba de locações: locar uma máquina disponível, calcular o valor antes de gravar e devolver
 * uma locação em aberto. Nenhum cálculo é feito aqui: a tela só pergunta ao modelo e ao service.
 */
public class PainelLocacoes extends JPanel implements Atualizavel {
    private static final String ENTIDADE = "locações";

    private final CadastroService cadastro;
    private final LocacaoService locacoes;
    private final RelatorioService relatorio;
    private final List<Locacao> emAberto = new ArrayList<>();

    private final JComboBox<Cliente> cmbClientes = new JComboBox<>();
    private final JComboBox<Maquina> cmbMaquinas = new JComboBox<>();
    private final JTextField txtInicio = new JTextField(10);
    private final JTextField txtPrevista = new JTextField(10);
    private final JTextField txtDataReal = new JTextField(10);
    private final JLabel lblResultado = new JLabel(" ");
    private final TabelaSomenteLeitura tabela = new TabelaSomenteLeitura(
            "Nº", "Cliente", "Máquina", "Início", "Prevista", "Valor previsto");

    public PainelLocacoes(CadastroService cadastro, LocacaoService locacoes, RelatorioService relatorio) {
        super(new BorderLayout(8, 8));
        this.cadastro = cadastro;
        this.locacoes = locacoes;
        this.relatorio = relatorio;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(montarFormularioDeLocacao(), BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(montarAreaDeDevolucao(), BorderLayout.SOUTH);
        recarregar();
    }

    private JPanel montarFormularioDeLocacao() {
        JButton calcular = new JButton("Calcular valor");
        JButton locar = new JButton("Locar");
        calcular.addActionListener(e -> calcularValor());
        locar.addActionListener(e -> locar());

        JPanel campos = new JPanel(new GridLayout(2, 4, 8, 4));
        campos.add(new JLabel("Cliente:"));
        campos.add(new JLabel("Máquina disponível:"));
        campos.add(new JLabel("Início (dd/MM/aaaa):"));
        campos.add(new JLabel("Devolução prevista (dd/MM/aaaa):"));
        campos.add(cmbClientes);
        campos.add(cmbMaquinas);
        campos.add(txtInicio);
        campos.add(txtPrevista);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(calcular);
        botoes.add(locar);
        botoes.add(lblResultado);

        JPanel formulario = new JPanel(new BorderLayout(0, 6));
        formulario.setBorder(BorderFactory.createTitledBorder("Nova locação"));
        formulario.add(campos, BorderLayout.CENTER);
        formulario.add(botoes, BorderLayout.SOUTH);
        return formulario;
    }

    private JPanel montarAreaDeDevolucao() {
        JButton devolver = new JButton("Devolver");
        devolver.addActionListener(e -> devolver());
        JPanel area = new JPanel(new FlowLayout(FlowLayout.LEFT));
        area.setBorder(BorderFactory.createTitledBorder("Devolução da locação selecionada"));
        area.add(new JLabel("Data real (dd/MM/aaaa):"));
        area.add(txtDataReal);
        area.add(devolver);
        return area;
    }

    @Override
    public void recarregar() {
        Mensagens.tratar(this, ENTIDADE, "Locar", this::carregarListasEsuspensas);
        Mensagens.tratar(this, ENTIDADE, "Devolver", this::carregarLocacoesEmAberto);
    }

    private void carregarListasEsuspensas() throws IOException {
        cmbClientes.setModel(new javax.swing.DefaultComboBoxModel<>(cadastro.listarClientes().toArray(new Cliente[0])));
        cmbMaquinas.setModel(new javax.swing.DefaultComboBoxModel<>(
                relatorio.disponiveisPorDiaria().toArray(new Maquina[0])));
    }

    private void carregarLocacoesEmAberto() throws IOException {
        emAberto.clear();
        emAberto.addAll(locacoes.locacoesEmAberto());
        List<Object[]> linhas = new ArrayList<>();
        for (Locacao locacao : emAberto) {
            linhas.add(new Object[]{locacao.getId(), locacao.getCliente().getNome(), locacao.getMaquina(),
                    Formato.data(locacao.getDataInicio()), Formato.data(locacao.getDataPrevista()),
                    Formato.moeda(locacao.getValorLocacao())});
        }
        tabela.preencher(linhas);
    }

    private void calcularValor() {
        Mensagens.tratar(this, "locação", "Calcular valor", () ->
                lblResultado.setText("Valor previsto: " + descreverValor(simularLocacaoDigitada())));
    }

    private void locar() {
        Mensagens.tratar(this, "locação", "Locar", () -> {
            Locacao simulada = simularLocacaoDigitada();
            Locacao gravada = locacoes.locar(simulada.getCliente().getDocumento(),
                    simulada.getMaquina().getCodigo(), simulada.getDataInicio(), simulada.getDataPrevista());
            Mensagens.informar(this, "Locação registrada",
                    "Locação nº " + gravada.getId() + " registrada.\nValor previsto: " + descreverValor(gravada));
            limparFormularioDeLocacao();
        });
        recarregar();
    }

    private void devolver() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            Mensagens.aviso(this, "Nenhuma locação selecionada",
                    "Nenhuma locação foi escolhida para devolver.\nClique em uma linha da tabela, informe a data real e tente de novo.");
            return;
        }
        int idLocacao = emAberto.get(linha).getId();
        Mensagens.tratar(this, "devolução", "Devolver", () -> {
            LocalDate dataReal = Formato.lerData(txtDataReal.getText(), "Data real");
            Locacao devolvida = locacoes.devolver(idLocacao, dataReal);
            txtDataReal.setText("");
            Mensagens.informar(this, "Locação devolvida", "Locação nº " + idLocacao + " devolvida.\n"
                    + "Atraso: " + devolvida.getDiasAtraso() + " dia(s)\n"
                    + "Multa: " + Formato.moeda(devolvida.getMulta()) + "\n"
                    + "Total: " + Formato.moeda(devolvida.getTotal()));
        });
        recarregar();
    }

    /** Monta a locação com o que está na tela, sem gravar nada. */
    private Locacao simularLocacaoDigitada() {
        Cliente cliente = (Cliente) cmbClientes.getSelectedItem();
        Maquina maquina = (Maquina) cmbMaquinas.getSelectedItem();
        if (cliente == null || maquina == null) {
            throw new IllegalArgumentException("Escolha um cliente e uma máquina disponível. "
                    + "Se a lista de clientes ou de máquinas estiver vazia, cadastre ou devolva antes.");
        }
        LocalDate inicio = Formato.lerData(txtInicio.getText(), "Início");
        LocalDate prevista = Formato.lerData(txtPrevista.getText(), "Devolução prevista");
        return locacoes.simular(cliente, maquina, inicio, prevista);
    }

    private static String descreverValor(Locacao locacao) {
        return Formato.moeda(locacao.getValorLocacao()) + " (" + locacao.getDias() + " dia(s): diárias "
                + Formato.moeda(locacao.getValorDiarias()) + " + operador "
                + Formato.moeda(locacao.getCustoOperador()) + ")";
    }

    private void limparFormularioDeLocacao() {
        txtInicio.setText("");
        txtPrevista.setText("");
        lblResultado.setText(" ");
    }
}
