package view;

import service.CadastroService;
import service.ExportadorCsv;
import service.LocacaoService;
import service.RelatorioService;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;

/** Janela única do sistema. Ao entrar numa aba, ela relê os dados para mostrar o que as outras gravaram. */
public class JanelaPrincipal extends JFrame {
    public JanelaPrincipal(CadastroService cadastro, LocacaoService locacoes, RelatorioService relatorio,
                           ExportadorCsv exportador) {
        super("AgroLoc - Locadora de Máquinas Agrícolas");
        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Clientes", new PainelClientes(cadastro));
        abas.addTab("Máquinas", new PainelMaquinas(cadastro));
        abas.addTab("Locações", new PainelLocacoes(cadastro, locacoes, relatorio));
        abas.addTab("Relatórios", new PainelRelatorios(relatorio, exportador));
        abas.addChangeListener(e -> ((Atualizavel) abas.getSelectedComponent()).recarregar());

        add(abas);
        setSize(900, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }
}
