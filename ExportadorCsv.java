package service;

import model.Maquina;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;

/** Grava os relatórios em um arquivo CSV (separador ";", números com vírgula) usando Apache Commons CSV. */
public class ExportadorCsv {
    private static final Locale BR = Locale.forLanguageTag("pt-BR");
    private static final CSVFormat FORMATO = CSVFormat.DEFAULT.builder()
            .setDelimiter(';')
            .setHeader("Seção", "Item", "Valor")
            .build();

    private final RelatorioService relatorio;

    public ExportadorCsv(RelatorioService relatorio) {
        this.relatorio = relatorio;
    }

    public void exportar(Path destino) throws IOException {
        try (Writer escritor = Files.newBufferedWriter(destino, StandardCharsets.UTF_8);
             CSVPrinter csv = new CSVPrinter(escritor, FORMATO)) {
            for (Map.Entry<String, Double> receita : relatorio.receitaPorTipo().entrySet()) {
                csv.printRecord("Receita por tipo", receita.getKey(), dinheiro(receita.getValue()));
            }
            csv.printRecord("Resumo", "Receita total", dinheiro(relatorio.receitaTotal()));
            csv.printRecord("Resumo", "Total de multas", dinheiro(relatorio.totalMultas()));
            for (Maquina maquina : relatorio.disponiveisPorDiaria()) {
                csv.printRecord("Disponíveis por diária", maquina.getCodigo() + " - " + maquina.getModelo(),
                        dinheiro(maquina.getDiaria()));
            }
        }
    }

    private static String dinheiro(double valor) {
        return String.format(BR, "%.2f", valor);
    }
}
