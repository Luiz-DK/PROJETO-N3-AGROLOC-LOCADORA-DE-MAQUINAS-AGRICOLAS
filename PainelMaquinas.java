package view;

import excecao.AgroLocException;
import model.Maquina;
import model.TipoMaquina;
import service.CadastroService;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import java.io.IOException;
import java.util.List;

public class PainelMaquinas extends PainelCadastro<Maquina> {
    private final CadastroService cadastro;
    private final JTextField txtCodigo = new JTextField(10);
    private final JComboBox<TipoMaquina> cmbTipo = new JComboBox<>(TipoMaquina.values());
    private final JTextField txtModelo = new JTextField(24);
    private final JTextField txtAno = new JTextField(8);
    private final JLabel lblAtributo = new JLabel();
    private final JTextField txtAtributo = new JTextField(10);

    public PainelMaquinas(CadastroService cadastro) {
        super(new String[]{"Código", "Tipo", "Modelo", "Ano", "Diária", "Situação"});
        this.cadastro = cadastro;
        adicionarCampo("Código:", txtCodigo);
        adicionarCampo("Tipo:", cmbTipo);
        adicionarCampo("Modelo:", txtModelo);
        adicionarCampo("Ano de fabricação:", txtAno);
        adicionarCampo(lblAtributo, txtAtributo);
        cmbTipo.addActionListener(e -> atualizarRotuloDoAtributo());
        atualizarRotuloDoAtributo();
        montarRodape();
    }

    private void atualizarRotuloDoAtributo() {
        TipoMaquina tipo = (TipoMaquina) cmbTipo.getSelectedItem();
        lblAtributo.setText(tipo.getRotuloAtributoProprio() + ":");
    }

    private Maquina lerMaquina() {
        TipoMaquina tipo = (TipoMaquina) cmbTipo.getSelectedItem();
        int ano = Formato.lerInteiro(txtAno.getText(), "Ano de fabricação");
        double atributo = Formato.lerDecimal(txtAtributo.getText(), tipo.getRotuloAtributoProprio());
        return tipo.criar(txtCodigo.getText(), txtModelo.getText(), ano, atributo);
    }

    @Override
    protected List<Maquina> carregar() throws IOException {
        return cadastro.listarMaquinas();
    }

    @Override
    protected Object[] linhaDaTabela(Maquina m) {
        return new Object[]{m.getCodigo(), m.getTipo(), m.getModelo(), m.getAnoFabricacao(),
                Formato.moeda(m.getDiaria()), m.getSituacao().getRotulo()};
    }

    @Override
    protected void preencherCampos(Maquina m) {
        txtCodigo.setText(m.getCodigo());
        cmbTipo.setSelectedItem(TipoMaquina.porNome(m.getTipo()));
        txtModelo.setText(m.getModelo());
        txtAno.setText(String.valueOf(m.getAnoFabricacao()));
        txtAtributo.setText(Formato.decimal(m.getAtributoProprio()));
    }

    @Override
    protected void limparCampos() {
        txtCodigo.setText("");
        cmbTipo.setSelectedIndex(0);
        txtModelo.setText("");
        txtAno.setText("");
        txtAtributo.setText("");
        txtCodigo.requestFocusInWindow();
    }

    /** Na edição, código e tipo ficam fixos: trocar o tipo seria trocar a máquina por outra. */
    @Override
    protected void bloquearChave(boolean bloqueada) {
        txtCodigo.setEditable(!bloqueada);
        cmbTipo.setEnabled(!bloqueada);
    }

    @Override
    protected void criar() throws IOException, AgroLocException {
        cadastro.cadastrarMaquina(lerMaquina());
    }

    @Override
    protected void alterar() throws IOException, AgroLocException {
        cadastro.atualizarMaquina(lerMaquina());
    }

    @Override
    protected void excluir(Maquina m) throws IOException, AgroLocException {
        cadastro.excluirMaquina(m.getCodigo());
    }

    @Override
    protected String descricao(Maquina m) {
        return "a máquina " + m.getCodigo() + " (" + m.getModelo() + ")";
    }

    @Override
    protected String nomeDaEntidade() {
        return "máquinas";
    }
}
