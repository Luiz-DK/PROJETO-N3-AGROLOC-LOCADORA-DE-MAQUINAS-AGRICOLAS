package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Locacao {
    public static final double PERCENTUAL_MULTA_DIA = 0.20;

    private int id; // 0 = ainda não gravada; o DAO atribui ao salvar
    private final Cliente cliente;
    private final Maquina maquina;
    private final LocalDate dataInicio;
    private final LocalDate dataPrevista;
    private LocalDate dataReal; // null enquanto a máquina não voltou

    public Locacao(Cliente cliente, Maquina maquina, LocalDate dataInicio, LocalDate dataPrevista) {
        this(0, cliente, maquina, dataInicio, dataPrevista);
    }

    public Locacao(int id, Cliente cliente, Maquina maquina, LocalDate dataInicio, LocalDate dataPrevista) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente obrigatório: informe o cliente da locação.");
        }
        if (maquina == null) {
            throw new IllegalArgumentException("Máquina obrigatória: informe a máquina da locação.");
        }
        if (dataInicio == null || dataPrevista == null) {
            throw new IllegalArgumentException("Datas obrigatórias: informe o início e a devolução prevista.");
        }
        if (dataPrevista.isBefore(dataInicio)) {
            throw new IllegalArgumentException("Devolução prevista (" + dataPrevista
                    + ") não pode ser anterior ao início (" + dataInicio + ").");
        }
        this.cliente = cliente;
        this.maquina = maquina;
        this.dataInicio = dataInicio;
        this.dataPrevista = dataPrevista;
        this.id = id;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Cliente getCliente() { return cliente; }
    public Maquina getMaquina() { return maquina; }
    public LocalDate getDataInicio() { return dataInicio; }
    public LocalDate getDataPrevista() { return dataPrevista; }
    public LocalDate getDataReal() { return dataReal; }
    public boolean isEmAberto() { return dataReal == null; }

    public void registrarDevolucao(LocalDate dataReal) {
        if (dataReal == null) {
            throw new IllegalArgumentException("Data de devolução obrigatória.");
        }
        if (dataReal.isBefore(dataInicio)) {
            throw new IllegalArgumentException("Devolução real (" + dataReal
                    + ") não pode ser anterior ao início (" + dataInicio + ").");
        }
        this.dataReal = dataReal;
    }

    public long getDias() {
        return Math.max(1, ChronoUnit.DAYS.between(dataInicio, dataPrevista));
    }

    public double getCustoOperador() {
        if (maquina instanceof ExigeOperador operador) {
            return operador.custoOperador(getDias());
        }
        return 0.0;
    }

    /** Diárias da máquina pelo período, já com o desconto do trator quando couber; sem operador. */
    public double getValorDiarias() {
        return maquina.calcularLocacao(dataInicio, dataPrevista);
    }

    public double getValorLocacao() {
        return getValorDiarias() + getCustoOperador();
    }

    public long getDiasAtraso() {
        if (dataReal == null || !dataReal.isAfter(dataPrevista)) {
            return 0;
        }
        return ChronoUnit.DAYS.between(dataPrevista, dataReal);
    }

    public double getMulta() {
        return PERCENTUAL_MULTA_DIA * maquina.getDiaria() * getDiasAtraso();
    }

    public double getTotal() {
        return getValorLocacao() + getMulta();
    }
}
