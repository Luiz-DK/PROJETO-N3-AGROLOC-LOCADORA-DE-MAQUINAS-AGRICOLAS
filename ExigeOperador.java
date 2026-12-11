package model;

/**
 * Implementada somente pelas máquinas que precisam de operador (colheitadeira e pulverizador).
 * O trator não implementa: operador é característica de PARTE das máquinas.
 */
public interface ExigeOperador {
    double CUSTO_OPERADOR_DIA = 250.0;

    default double custoOperador(long dias) {
        return CUSTO_OPERADOR_DIA * dias;
    }
}
