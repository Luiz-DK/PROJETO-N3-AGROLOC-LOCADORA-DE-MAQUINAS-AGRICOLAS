package model;

public class Colheitadeira extends Maquina implements ExigeOperador {
    private double larguraPlataformaM;

    public Colheitadeira(String codigo, String modelo, int anoFabricacao, double larguraPlataformaM) {
        super(codigo, modelo, anoFabricacao);
        setLarguraPlataformaM(larguraPlataformaM);
    }

    public double getLarguraPlataformaM() { return larguraPlataformaM; }

    public void setLarguraPlataformaM(double larguraPlataformaM) {
        if (!(larguraPlataformaM > 0) || Double.isInfinite(larguraPlataformaM)) {
            throw new IllegalArgumentException("Largura da plataforma inválida: " + larguraPlataformaM
                    + " m. Informe um valor maior que zero.");
        }
        this.larguraPlataformaM = larguraPlataformaM;
    }

    @Override
    public double getDiaria() {
        return 1200 + 150 * larguraPlataformaM;
    }

    @Override
    public String getTipo() { return "Colheitadeira"; }

    @Override
    public double getAtributoProprio() { return larguraPlataformaM; }
}
