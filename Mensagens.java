package view;

import excecao.AgroLocException;
import excecao.ExclusaoNaoPermitidaException;
import excecao.RegistroDuplicadoException;

import javax.swing.JOptionPane;
import java.awt.Component;
import java.io.IOException;

/** Caixas de mensagem padronizadas: dizem o quê, onde e como resolver. */
final class Mensagens {
    private Mensagens() { }

    /** Uma ação da tela que pode falhar por regra de negócio ou por arquivo. */
    @FunctionalInterface
    interface Acao {
        void executar() throws IOException, AgroLocException;
    }

    static void aviso(Component pai, String titulo, String texto) {
        JOptionPane.showMessageDialog(pai, texto, titulo, JOptionPane.WARNING_MESSAGE);
    }

    static void erro(Component pai, String titulo, String texto) {
        JOptionPane.showMessageDialog(pai, texto, titulo, JOptionPane.ERROR_MESSAGE);
    }

    static void informar(Component pai, String titulo, String texto) {
        JOptionPane.showMessageDialog(pai, texto, titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    static boolean confirmar(Component pai, String titulo, String texto) {
        return JOptionPane.showConfirmDialog(pai, texto, titulo, JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /**
     * Executa a ação e traduz cada tipo de falha numa mensagem para o usuário.
     *
     * @param entidade nome do que está sendo tratado (aparece nas mensagens)
     * @param botao    botão que o usuário deve clicar de novo depois de corrigir
     * @return true se a ação terminou sem erro
     */
    static boolean tratar(Component pai, String entidade, String botao, Acao acao) {
        try {
            acao.executar();
            return true;
        } catch (RuntimeException e) {
            dadoInvalido(pai, entidade, botao, e);
        } catch (AgroLocException e) {
            regraDeNegocio(pai, e);
        } catch (IOException e) {
            falhaDeArquivo(pai, entidade, e);
        }
        return false;
    }

    /** Dados digitados que o modelo ou a conversão de número/data recusaram. Nada foi gravado. */
    static void dadoInvalido(Component pai, String entidade, String botao, RuntimeException e) {
        aviso(pai, "Dado inválido em " + entidade,
                e.getMessage() + "\n\nNada foi gravado. Corrija o campo e clique em " + botao + " de novo.");
    }

    static void regraDeNegocio(Component pai, AgroLocException e) {
        if (e instanceof RegistroDuplicadoException) {
            aviso(pai, "Registro duplicado", e.getMessage()
                    + "\n\nPara mudar um registro que já existe, clique nele na tabela e use Salvar.");
        } else if (e instanceof ExclusaoNaoPermitidaException) {
            aviso(pai, "Exclusão recusada", e.getMessage());
        } else {
            erro(pai, "Operação não realizada", e.getMessage());
        }
    }

    static void falhaDeArquivo(Component pai, String entidade, IOException e) {
        erro(pai, "Falha no arquivo de dados",
                "Não foi possível ler ou gravar os dados de " + entidade + ".\n"
                        + e.getMessage() + "\n\nFeche o arquivo se ele estiver aberto em outro programa, "
                        + "confira a pasta \"dados\" e tente de novo.");
    }
}
