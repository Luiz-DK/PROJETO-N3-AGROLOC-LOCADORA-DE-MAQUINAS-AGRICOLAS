package view;

import excecao.AgroLocException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Esqueleto de uma aba de cadastro: tabela, campos e botões Salvar, Excluir e Novo.
 * Sem linha selecionada, Salvar cria; com linha selecionada, Salvar altera. Nenhuma subclasse abre
 * arquivo nem calcula regra: tudo passa pelo service.
 */
abstract class PainelCadastro<T> extends JPanel implements Atualizavel {
    private final TabelaSomenteLeitura tabela;
    private final JPanel campos = new JPanel(new GridBagLayout());
    private final List<T> registros = new ArrayList<>();
    private int linhaDosCampos = 0;

    protected PainelCadastro(String[] colunas) {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tabela = new TabelaSomenteLeitura(colunas);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                aoMudarSelecao();
            }
        });
        add(new JScrollPane(tabela), BorderLayout.CENTER);
    }

    /** Chamado pela subclasse no fim do seu construtor, depois de criar os campos. */
    protected final void montarRodape() {
        JButton salvar = new JButton("Salvar");
        JButton excluir = new JButton("Excluir");
        JButton novo = new JButton("Novo");
        salvar.addActionListener(e -> salvar());
        excluir.addActionListener(e -> excluir());
        novo.addActionListener(e -> novo());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(salvar);
        botoes.add(excluir);
        botoes.add(novo);
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.add(campos, BorderLayout.NORTH);
        rodape.add(botoes, BorderLayout.SOUTH);
        add(rodape, BorderLayout.SOUTH);
        recarregar();
    }

    // ---- o que cada aba precisa dizer ----

    protected abstract List<T> carregar() throws IOException;

    protected abstract Object[] linhaDaTabela(T item);

    protected abstract void preencherCampos(T item);

    protected abstract void limparCampos();

    protected abstract void bloquearChave(boolean bloqueada);

    protected abstract void criar() throws IOException, AgroLocException;

    protected abstract void alterar() throws IOException, AgroLocException;

    protected abstract void excluir(T item) throws IOException, AgroLocException;

    protected abstract String descricao(T item);

    protected abstract String nomeDaEntidade();

    // ---- montagem de campos ----

    protected final void adicionarCampo(JComponent rotulo, JComponent campo) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = linhaDosCampos++;
        c.insets = new Insets(3, 3, 3, 8);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        campos.add(rotulo, c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        campos.add(campo, c);
    }

    protected final void adicionarCampo(String rotulo, JComponent campo) {
        adicionarCampo(new JLabel(rotulo), campo);
    }

    // ---- comportamento comum ----

    protected final T selecionado() {
        int linha = tabela.getSelectedRow();
        return linha < 0 ? null : registros.get(linha);
    }

    protected final boolean temSelecao() {
        return tabela.getSelectedRow() >= 0;
    }

    /** Relê os dados e redesenha a tabela; também serve para a janela atualizar a aba ao ser aberta. */
    @Override
    public final void recarregar() {
        registros.clear();
        Mensagens.tratar(this, nomeDaEntidade(), "Salvar", () -> registros.addAll(carregar()));
        List<Object[]> linhas = new ArrayList<>();
        for (T item : registros) {
            linhas.add(linhaDaTabela(item));
        }
        tabela.preencher(linhas);
    }

    private void aoMudarSelecao() {
        T item = selecionado();
        if (item == null) {
            bloquearChave(false);
            return;
        }
        preencherCampos(item);
        bloquearChave(true);
    }

    private void novo() {
        tabela.clearSelection();
        limparCampos();
        bloquearChave(false);
    }

    private void salvar() {
        boolean salvou = Mensagens.tratar(this, nomeDaEntidade(), "Salvar", this::criarOuAlterar);
        if (salvou) {
            recarregar();
            novo();
        }
    }

    private void criarOuAlterar() throws IOException, AgroLocException {
        if (temSelecao()) {
            alterar();
        } else {
            criar();
        }
    }

    private void excluir() {
        T item = selecionado();
        if (item == null) {
            Mensagens.aviso(this, "Nenhuma linha selecionada",
                    "Nenhum registro foi escolhido para excluir.\nClique em uma linha da tabela e tente de novo.");
            return;
        }
        if (!Mensagens.confirmar(this, "Confirmar exclusão", "Excluir " + descricao(item) + "?")) {
            return;
        }
        if (Mensagens.tratar(this, nomeDaEntidade(), "Excluir", () -> excluir(item))) {
            recarregar();
            novo();
        }
    }
}
