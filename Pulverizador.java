package model;

public class Pulverizador extends Maquina implements ExigeOperador {
    private double capacidadeLitros;

    public Pulverizador(String codigo, String modelo, int anoFabricacao, double capacidadeLitros) {
        super(codigo, modelo, anoFabricacao);
        setCapacidadeLitros(capacidadeLitros);
    }

    public double getCapacidadeLitros() { return capacidadeLitros; }

    public void setCapacidadeLitros(double capacidadeLitros) {
        if (!(capacidadeLitros > 0) || Double.isInfinite(capacidadeLitros)) {
            throw new IllegalArgumentException("Capacidade inválida: " + capacidadeLitros
                    + " L. Informe um valor maior que zero.");
        }
        this.capacidadeLitros = capacidadeLitros;
    }

    @Override
    public double getDiaria() {
        return 500 + 0.5 * capacidadeLitros;
    }

    @Override
    public String getTipo() { return "Pulverizador"; }

    @Override
    public double getAtributoProprio() { return capacidadeLitros; }
}
