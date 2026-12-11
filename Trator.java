package model;

public class Trator extends Maquina {
    public static final int DIAS_PARA_DESCONTO = 7;
    public static final double DESCONTO = 0.10;

    private double potenciaCv;

    public Trator(String codigo, String modelo, int anoFabricacao, double potenciaCv) {
        super(codigo, modelo, anoFabricacao);
        setPotenciaCv(potenciaCv);
    }

    public double getPotenciaCv() { return potenciaCv; }

    public void setPotenciaCv(double potenciaCv) {
        if (!(potenciaCv > 0) || Double.isInfinite(potenciaCv)) {
            throw new IllegalArgumentException("Potência inválida: " + potenciaCv + " cv. Informe um valor maior que zero.");
        }
        this.potenciaCv = potenciaCv;
    }

    @Override
    public double getDiaria() {
        return 400 + 4 * potenciaCv;
    }

    @Override
    public String getTipo() { return "Trator"; }

    @Override
    public double getAtributoProprio() { return potenciaCv; }

    /** Sobreposição: a partir de 7 diárias, 10% de desconto. */
    @Override
    public double calcularLocacao(long dias) {
        double valor = super.calcularLocacao(dias);
        if (Math.max(1, dias) >= DIAS_PARA_DESCONTO) {
            valor = valor * (1 - DESCONTO);
        }
        return valor;
    }
}
