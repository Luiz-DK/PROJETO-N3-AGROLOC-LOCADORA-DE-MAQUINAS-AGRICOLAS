package view;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

/** Conversões entre o texto das telas (padrão brasileiro) e os valores do modelo. */
final class Formato {
    private static final Locale BR = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Formato() { }

    static String moeda(double valor) {
        return NumberFormat.getCurrencyInstance(BR).format(valor).replace('\u00A0', ' ');
    }

    /** 125.0 vira "125" e 9.5 vira "9,5": é o que o usuário digitaria. */
    static String decimal(double valor) {
        return BigDecimal.valueOf(valor).stripTrailingZeros().toPlainString().replace('.', ',');
    }

    /** Aceita vírgula ou ponto como separador decimal; o Java só entende ponto, então trocamos antes. */
    static double lerDecimal(String texto, String campo) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new NumberFormatException("O campo " + campo + " precisa ser um número, mas está com \""
                    + texto.trim() + "\". Digite só números, com vírgula nos decimais (ex.: 9,5).");
        }
    }

    static int lerInteiro(String texto, String campo) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new NumberFormatException("O campo " + campo + " precisa ser um número inteiro, mas está com \""
                    + texto.trim() + "\". Digite só dígitos (ex.: 2022).");
        }
    }

    static String data(LocalDate data) {
        return data.format(DATA);
    }

    /** Lê dd/MM/aaaa. Recusa datas que não existem, como 31/02/2026. */
    static LocalDate lerData(String texto, String campo) {
        try {
            return LocalDate.parse(texto.trim(), DATA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("O campo " + campo + " precisa ser uma data válida no formato "
                    + "dd/MM/aaaa, mas está com \"" + texto.trim() + "\". Digite, por exemplo, 03/11/2026.", e);
        }
    }
}
