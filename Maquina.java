package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public abstract class Maquina {
    public static final int ANO_MINIMO = 1980;
    public static final int ANO_MAXIMO = 2100;

    private final String codigo;
    private String modelo;
    private int anoFabricacao;
    private Situacao situacao = Situacao.DISPONIVEL;

    protected Maquina(String codigo, String modelo, int anoFabricacao) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("Código obrigatório: informe o código da máquina (ex.: T-01).");
        }
        this.codigo = codigo.trim();
        setModelo(modelo);
        setAnoFabricacao(anoFabricacao);
    }

    /** Diária da máquina, sem desconto e sem operador. Cada tipo define a sua fórmula. */
    public abstract double getDiaria();

    /** Nome do tipo, usado em relatórios e no arquivo. */
    public abstract String getTipo();

    /** Valor do atributo próprio do tipo (cv, metros ou litros); usado para gravar em arquivo. */
    public abstract double getAtributoProprio();

    /** Valor das diárias para uma quantidade de dias (sem operador). Subclasses podem sobrescrever. */
    public double calcularLocacao(long dias) {
        return getDiaria() * Math.max(1, dias);
    }

    /** Sobrecarga: o mesmo cálculo a partir de duas datas (mínimo 1 dia). */
    public double calcularLocacao(LocalDate inicio, LocalDate fim) {
        return calcularLocacao(ChronoUnit.DAYS.between(inicio, fim));
    }

    public String getCodigo() { return codigo; }
    public String getModelo() { return modelo; }
    public int getAnoFabricacao() { return anoFabricacao; }
    public Situacao getSituacao() { return situacao; }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException("Modelo obrigatório: informe o modelo da máquina.");
        }
        this.modelo = modelo.trim();
    }

    public void setAnoFabricacao(int anoFabricacao) {
        if (anoFabricacao < ANO_MINIMO || anoFabricacao > ANO_MAXIMO) {
            throw new IllegalArgumentException("Ano de fabricação inválido: " + anoFabricacao
                    + ". Use um ano entre " + ANO_MINIMO + " e " + ANO_MAXIMO + ".");
        }
        this.anoFabricacao = anoFabricacao;
    }

    public void setSituacao(Situacao situacao) {
        if (situacao == null) {
            throw new IllegalArgumentException("Situação obrigatória: DISPONIVEL ou LOCADA.");
        }
        this.situacao = situacao;
    }

    @Override
    public String toString() {
        return codigo + " - " + modelo + " (" + anoFabricacao + ")";
    }
}
