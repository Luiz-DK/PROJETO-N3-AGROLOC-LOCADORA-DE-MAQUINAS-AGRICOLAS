package view;

import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.util.List;

/** Tabela com seleção de uma linha só e células que o usuário não consegue editar. */
final class TabelaSomenteLeitura extends JTable {
    private final DefaultTableModel modelo;

    TabelaSomenteLeitura(String... colunas) {
        super(new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        });
        modelo = (DefaultTableModel) getModel();
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    void preencher(List<Object[]> linhas) {
        modelo.setRowCount(0);
        for (Object[] linha : linhas) {
            modelo.addRow(linha);
        }
    }
}
