import dao.ClienteDAO;
import dao.LocacaoDAO;
import dao.MaquinaDAO;
import excecao.AgroLocException;
import excecao.ExclusaoNaoPermitidaException;
import excecao.MaquinaIndisponivelException;
import excecao.RegistroDuplicadoException;
import excecao.RegistroNaoEncontradoException;
import model.Cliente;
import model.Colheitadeira;
import model.Locacao;
import model.Maquina;
import model.Pulverizador;
import model.Situacao;
import model.Trator;
import service.CadastroService;
import service.LocacaoService;
import service.RelatorioService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class TesteEntrega2 {
    private static final Locale BR = Locale.forLanguageTag("pt-BR");
    private static int acertos = 0;
    private static int total = 0;

    /** Monta o sistema inteiro com objetos novos: chamar de novo equivale a "reabrir o programa". */
    private static class Sistema {
        final ClienteDAO clientes = new ClienteDAO();
        final MaquinaDAO maquinas = new MaquinaDAO();
        final LocacaoDAO locacoes = new LocacaoDAO(clientes, maquinas);
        final CadastroService cadastro = new CadastroService(clientes, maquinas, locacoes);
        final LocacaoService locacao = new LocacaoService(clientes, maquinas, locacoes);
        final RelatorioService relatorio = new RelatorioService(maquinas, locacoes);
    }

    private interface Acao {
        void executar() throws Exception;
    }

    public static void main(String[] args) {
        try {
            limparDados();
            Sistema sistema = new Sistema();
            cadastrarMassa(sistema);
            executarCenario(sistema);
            conferirRelatorios(sistema);
            provocarErros(sistema);
            provocarFalhaDeArquivo();
            reabrirArquivos();
            System.out.println("\nResultado: " + acertos + " de " + total + " conferências corretas.");
        } catch (IOException e) {
            System.out.println("ERRO DE ARQUIVO (chegou até o main): " + e.getMessage());
        } catch (AgroLocException e) {
            System.out.println("ERRO DE NEGÓCIO inesperado: " + e.getMessage());
        }
    }

    private static void limparDados() throws IOException {
        for (String nome : List.of("clientes.txt", "maquinas.txt", "locacoes.txt")) {
            Files.deleteIfExists(Path.of("dados", nome));
        }
    }

    private static void cadastrarMassa(Sistema s) throws IOException, AgroLocException {
        s.cadastro.cadastrarCliente(new Cliente("11111111111", "Fazenda Boa Vista", "Rio Verde", ""));
        s.cadastro.cadastrarCliente(new Cliente("22222222222", "Agro Santa Fé", "Jataí", ""));
        s.cadastro.cadastrarCliente(new Cliente("33333333333", "João Batista Silva", "Rio Verde", ""));
        s.cadastro.cadastrarMaquina(new Trator("T-01", "John Deere 6125J", 2022, 125));
        s.cadastro.cadastrarMaquina(new Colheitadeira("C-01", "Case 7250", 2021, 9));
        s.cadastro.cadastrarMaquina(new Pulverizador("P-01", "Jacto Uniport", 2020, 3000));
        s.cadastro.cadastrarMaquina(new Trator("T-02", "New Holland T7", 2020, 180));
        s.cadastro.cadastrarMaquina(new Pulverizador("P-02", "Stara Imperador", 2023, 2500));
    }

    private static void executarCenario(Sistema s) throws IOException, AgroLocException {
        System.out.println("== Cenário de locações ==");
        Locacao aberta1 = s.locacao.locar("11111111111", "T-01", data(2, 11), data(12, 11));
        Locacao l1 = s.locacao.devolver(aberta1.getId(), data(12, 11));
        Locacao aberta2 = s.locacao.locar("22222222222", "C-01", data(3, 11), data(8, 11));
        Locacao l2 = s.locacao.devolver(aberta2.getId(), data(10, 11));
        Locacao aberta3 = s.locacao.locar("33333333333", "P-01", data(5, 11), data(9, 11));
        Locacao l3 = s.locacao.devolver(aberta3.getId(), data(9, 11));
        s.locacao.locar("11111111111", "T-02", data(10, 11), data(13, 11));

        confere("Total devolvido da locação 1", l1.getTotal(), 8100.00);
        confere("Total devolvido da locação 2", l2.getTotal(), 15020.00);
        confere("Total devolvido da locação 3", l3.getTotal(), 9000.00);
        confere("Locações em aberto", s.locacao.locacoesEmAberto().size(), 1);
        confereTexto("T-02 disponível?", disponivel(s, "T-02") ? "sim" : "não", "não");
    }

    private static void conferirRelatorios(Sistema s) throws IOException, AgroLocException {
        System.out.println("\n== Relatórios (Map e Comparator) ==");
        Map<String, Double> receita = s.relatorio.receitaPorTipo();
        confere("Receita Colheitadeira", receita.get("Colheitadeira"), 15020.00);
        confere("Receita Pulverizador", receita.get("Pulverizador"), 9000.00);
        confere("Receita Trator", receita.get("Trator"), 8100.00);
        confere("Receita total", s.relatorio.receitaTotal(), 32120.00);
        confere("Total de multas", s.relatorio.totalMultas(), 1020.00);
        confereTexto("Disponíveis por diária", codigos(s.relatorio.disponiveisPorDiaria()), "T-01, P-02, P-01, C-01");
        confere("Diária do T-02", s.maquinas.buscar("T-02").getDiaria(), 1120.00);
        confere("Diária do P-02", s.maquinas.buscar("P-02").getDiaria(), 1750.00);
    }

    private static void provocarErros(Sistema s) {
        System.out.println("\n== Erros provocados (cada um com uma exceção diferente) ==");
        provocar("Locar o T-02 (já locado)", MaquinaIndisponivelException.class,
                () -> s.locacao.locar("22222222222", "T-02", data(14, 11), data(15, 11)));
        provocar("Locar para o cliente 99999999999", RegistroNaoEncontradoException.class,
                () -> s.locacao.locar("99999999999", "P-02", data(14, 11), data(15, 11)));
        provocar("Cadastrar de novo o cliente 11111111111", RegistroDuplicadoException.class,
                () -> s.cadastro.cadastrarCliente(new Cliente("11111111111", "Outro Nome", "Rio Verde", "")));
        provocar("Excluir a Fazenda Boa Vista (tem locações)", ExclusaoNaoPermitidaException.class,
                () -> s.cadastro.excluirCliente("11111111111"));
    }

    /** Aponta o DAO para uma pasta em vez de um arquivo: a IOException não é engolida, sobe até aqui. */
    private static void provocarFalhaDeArquivo() {
        System.out.println("\n== Falha de arquivo (IOException sobe até quem avisa o usuário) ==");
        total++;
        try {
            new ClienteDAO(Path.of("dados")).listar();
            System.out.println("[ERRO] deveria ter lançado IOException");
        } catch (IOException e) {
            acertos++;
            System.out.println("[OK] IOException chegou ao main -> " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    private static void reabrirArquivos() throws IOException, AgroLocException {
        System.out.println("\n== Reabrindo os arquivos com objetos novos ==");
        Sistema novo = new Sistema();
        confere("Clientes lidos do arquivo", novo.clientes.listar().size(), 3);
        confere("Máquinas lidas do arquivo", novo.maquinas.listar().size(), 5);
        confere("Locações em aberto", novo.locacao.locacoesEmAberto().size(), 1);
        confere("Receita total após reabrir", novo.relatorio.receitaTotal(), 32120.00);
        confereTexto("T-02 continua locado?", disponivel(novo, "T-02") ? "não" : "sim", "sim");
        confereTexto("Tipo recriado de T-01", novo.maquinas.buscar("T-01").getClass().getSimpleName(), "Trator");
    }

    private static boolean disponivel(Sistema s, String codigo) throws IOException, AgroLocException {
        return s.maquinas.buscar(codigo).getSituacao() == Situacao.DISPONIVEL;
    }

    private static String codigos(List<Maquina> maquinas) {
        List<String> codigos = new ArrayList<>();
        for (Maquina m : maquinas) {
            codigos.add(m.getCodigo());
        }
        return String.join(", ", codigos);
    }

    private static LocalDate data(int dia, int mes) {
        return LocalDate.of(2026, mes, dia);
    }

    private static void confere(String descricao, double obtido, double esperado) {
        total++;
        boolean ok = Math.abs(obtido - esperado) < 0.005;
        if (ok) {
            acertos++;
        }
        System.out.printf(BR, "[%s] %s: obtido %,.2f | esperado %,.2f%n", ok ? "OK" : "ERRO", descricao, obtido, esperado);
    }

    private static void confereTexto(String descricao, String obtido, String esperado) {
        total++;
        boolean ok = obtido.equals(esperado);
        if (ok) {
            acertos++;
        }
        System.out.println("[" + (ok ? "OK" : "ERRO") + "] " + descricao + ": obtido " + obtido + " | esperado " + esperado);
    }

    private static void provocar(String descricao, Class<? extends AgroLocException> esperada, Acao acao) {
        total++;
        try {
            acao.executar();
            System.out.println("[ERRO] " + descricao + ": deveria ter lançado " + esperada.getSimpleName());
        } catch (Exception e) {
            boolean ok = e.getClass() == esperada;
            if (ok) {
                acertos++;
            }
            System.out.println("[" + (ok ? "OK" : "ERRO") + "] " + descricao + " -> "
                    + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}
