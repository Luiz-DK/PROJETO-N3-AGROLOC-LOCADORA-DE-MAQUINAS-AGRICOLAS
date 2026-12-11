package view;

import excecao.AgroLocException;
import model.Cliente;
import service.CadastroService;

import javax.swing.JTextField;
import java.io.IOException;
import java.util.List;

public class PainelClientes extends PainelCadastro<Cliente> {
    private final CadastroService cadastro;
    private final JTextField txtDocumento = new JTextField(16);
    private final JTextField txtNome = new JTextField(24);
    private final JTextField txtCidade = new JTextField(16);
    private final JTextField txtTelefone = new JTextField(16);

    public PainelClientes(CadastroService cadastro) {
        super(new String[]{"Documento", "Nome", "Cidade", "Telefone"});
        this.cadastro = cadastro;
        adicionarCampo("Documento (CPF ou CNPJ):", txtDocumento);
        adicionarCampo("Nome:", txtNome);
        adicionarCampo("Cidade:", txtCidade);
        adicionarCampo("Telefone:", txtTelefone);
        montarRodape();
    }

    private Cliente lerCliente() {
        return new Cliente(txtDocumento.getText(), txtNome.getText(), txtCidade.getText().trim(),
                txtTelefone.getText().trim());
    }

    @Override
    protected List<Cliente> carregar() throws IOException {
        return cadastro.listarClientes();
    }

    @Override
    protected Object[] linhaDaTabela(Cliente c) {
        return new Object[]{c.getDocumento(), c.getNome(), c.getCidade(), c.getTelefone()};
    }

    @Override
    protected void preencherCampos(Cliente c) {
        txtDocumento.setText(c.getDocumento());
        txtNome.setText(c.getNome());
        txtCidade.setText(c.getCidade());
        txtTelefone.setText(c.getTelefone());
    }

    @Override
    protected void limparCampos() {
        txtDocumento.setText("");
        txtNome.setText("");
        txtCidade.setText("");
        txtTelefone.setText("");
        txtDocumento.requestFocusInWindow();
    }

    @Override
    protected void bloquearChave(boolean bloqueada) {
        txtDocumento.setEditable(!bloqueada);
    }

    @Override
    protected void criar() throws IOException, AgroLocException {
        cadastro.cadastrarCliente(lerCliente());
    }

    @Override
    protected void alterar() throws IOException, AgroLocException {
        cadastro.atualizarCliente(lerCliente());
    }

    @Override
    protected void excluir(Cliente c) throws IOException, AgroLocException {
        cadastro.excluirCliente(c.getDocumento());
    }

    @Override
    protected String descricao(Cliente c) {
        return "o cliente " + c.getNome();
    }

    @Override
    protected String nomeDaEntidade() {
        return "clientes";
    }
}
