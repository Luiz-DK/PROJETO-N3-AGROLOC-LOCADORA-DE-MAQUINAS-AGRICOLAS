import model.Cliente;
import model.Colheitadeira;
import model.ExigeOperador;
import model.Locacao;
import model.Maquina;
import model.Pulverizador;
import model.Trator;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

public class TesteEntrega1 {
    private static int acertos = 0;
    private static int total = 0;

    public static void main(String[] args) {
        Maquina t01 = new Trator("T-01", "John Deere 6125J", 2022, 125);
        Maquina c01 = new Colheitadeira("C-01", "Case 7250", 2021, 9);
        Maquina p01 = new Pulverizador("P-01", "Jacto Uniport", 2020, 3000);
        List<Maquina> maquinas = List.of(t01, c01, p01);

        System.out.println("== Diárias (polimorfismo: laço único, sem if por tipo) ==");
        double[] diariasEsperadas = {900.00, 2550.00, 2000.00};
        for (int i = 0; i < maquinas.size(); i++) {
            Maquina m = maquinas.get(i);
            confere("Diária do " + m.getCodigo() + " (" + m.getTipo() + ")", m.getDiaria(), diariasEsperadas[i]);
        }

        System.out.println("\n== Trator: sobrecarga e sobreposição ==");
        confere("T-01 por 3 dias", t01.calcularLocacao(3), 2700.00);
        confere("T-01 por 10 dias (10% de desconto)", t01.calcularLocacao(10), 8100.00);
        confere("T-01 de 02/11 a 12/11 (por datas)",
                t01.calcularLocacao(data(2, 11), data(12, 11)), 8100.00);

        System.out.println("\n== Colheitadeira C-01, 03/11 a 08/11 ==");
        Cliente cliente = new Cliente("22222222222", "Agro Santa Fé", "Jataí", "64 99999-0000");
        Locacao locC01 = new Locacao(cliente, c01, data(3, 11), data(8, 11));
        confere("Operador (5 dias x R$ 250,00)", locC01.getCustoOperador(), 1250.00);
        confere("Valor da locação", locC01.getValorLocacao(), 14000.00);
        locC01.registrarDevolucao(data(10, 11));
        confere("Dias de atraso (devolvida em 10/11)", locC01.getDiasAtraso(), 2);
        confere("Multa", locC01.getMulta(), 1020.00);
        confere("Total", locC01.getTotal(), 15020.00);

        System.out.println("\n== Pulverizador P-01, 05/11 a 09/11 ==");
        Locacao locP01 = new Locacao(cliente, p01, data(5, 11), data(9, 11));
        confere("Total (4 dias)", locP01.getTotal(), 9000.00);

        System.out.println("\n== Interface só em parte das máquinas ==");
        int semOperador = 0;
        for (Maquina m : maquinas) {
            if (!(m instanceof ExigeOperador)) {
                semOperador++;
            }
        }
        confere("Máquinas que NÃO exigem operador", semOperador, 1);

        System.out.println("\n== Validações (erro com mensagem clara) ==");
        esperaErro("Trator com potência -5", () -> new Trator("T-99", "Teste", 2020, -5));
        esperaErro("Cliente com documento 123", () -> new Cliente("123", "Fulano", "Rio Verde", ""));
        esperaErro("Colheitadeira com ano 1979", () -> new Colheitadeira("C-99", "Teste", 1979, 5));
        esperaErro("Pulverizador com capacidade 0", () -> new Pulverizador("P-99", "Teste", 2020, 0));
        esperaErro("Cliente sem nome", () -> new Cliente("11111111111", "  ", "Rio Verde", ""));

        System.out.println("\nResultado: " + acertos + " de " + total + " conferências corretas.");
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
        System.out.printf(Locale.forLanguageTag("pt-BR"), "[%s] %s: obtido %,.2f | esperado %,.2f%n",
                ok ? "OK" : "ERRO", descricao, obtido, esperado);
    }

    private static void esperaErro(String descricao, Supplier<Object> criacao) {
        total++;
        try {
            criacao.get();
            System.out.println("[ERRO] " + descricao + ": deveria ter lançado exceção");
        } catch (IllegalArgumentException e) {
            acertos++;
            System.out.println("[OK] " + descricao + " -> " + e.getMessage());
        }
    }
}
