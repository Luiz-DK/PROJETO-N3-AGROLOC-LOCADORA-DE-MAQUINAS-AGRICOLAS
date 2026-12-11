import dao.ClienteDAO;
import dao.LocacaoDAO;
import dao.MaquinaDAO;
import service.CadastroService;
import service.ExportadorCsv;
import service.LocacaoService;
import service.RelatorioService;
import view.JanelaPrincipal;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Ponto de entrada da interface gráfica. Rode a partir da pasta do projeto (onde ficam "dados" e "lib"). */
public class AgroLocApp {
    private static final Logger LOG = Logger.getLogger(AgroLocApp.class.getName());

    public static void main(String[] args) {
        SwingUtilities.invokeLater(AgroLocApp::abrirJanela);
    }

    private static void abrirJanela() {
        usarVisualDoSistema();
        ClienteDAO clientes = new ClienteDAO();
        MaquinaDAO maquinas = new MaquinaDAO();
        LocacaoDAO locacoes = new LocacaoDAO(clientes, maquinas);
        RelatorioService relatorio = new RelatorioService(maquinas, locacoes);
        new JanelaPrincipal(
                new CadastroService(clientes, maquinas, locacoes),
                new LocacaoService(clientes, maquinas, locacoes),
                relatorio,
                new ExportadorCsv(relatorio)).setVisible(true);
    }

    private static void usarVisualDoSistema() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
            LOG.log(Level.WARNING, "Visual do sistema indisponível; usando o visual padrão do Swing.", e);
        }
    }
}
