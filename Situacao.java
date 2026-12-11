package model;

public enum Situacao {
    DISPONIVEL("Disponível"),
    LOCADA("Locada");

    private final String rotulo;

    Situacao(String rotulo) {
        this.rotulo = rotulo;
    }

    /** Texto para mostrar ao usuário; no arquivo continua o nome do enum (DISPONIVEL, LOCADA). */
    public String getRotulo() { return rotulo; }
}
