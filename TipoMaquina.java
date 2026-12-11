package model;

/**
 * Os três tipos de máquina da AgroLoc. Quem precisa criar uma máquina a partir do tipo escolhido
 * (a tela de cadastro, o arquivo) pergunta aqui, em vez de repetir um if por tipo.
 */
public enum TipoMaquina {
    TRATOR("Trator", "Potência (cv)") {
        @Override
        public Maquina criar(String codigo, String modelo, int ano, double atributoProprio) {
            return new Trator(codigo, modelo, ano, atributoProprio);
        }
    },
    COLHEITADEIRA("Colheitadeira", "Largura da plataforma (m)") {
        @Override
        public Maquina criar(String codigo, String modelo, int ano, double atributoProprio) {
            return new Colheitadeira(codigo, modelo, ano, atributoProprio);
        }
    },
    PULVERIZADOR("Pulverizador", "Capacidade (L)") {
        @Override
        public Maquina criar(String codigo, String modelo, int ano, double atributoProprio) {
            return new Pulverizador(codigo, modelo, ano, atributoProprio);
        }
    };

    private final String nome;
    private final String rotuloAtributoProprio;

    TipoMaquina(String nome, String rotuloAtributoProprio) {
        this.nome = nome;
        this.rotuloAtributoProprio = rotuloAtributoProprio;
    }

    public String getNome() { return nome; }

    public String getRotuloAtributoProprio() { return rotuloAtributoProprio; }

    public abstract Maquina criar(String codigo, String modelo, int ano, double atributoProprio);

    /** Procura o tipo pelo nome gravado em arquivo ou devolvido por {@link Maquina#getTipo()}. */
    public static TipoMaquina porNome(String nome) {
        for (TipoMaquina tipo : values()) {
            if (tipo.nome.equals(nome)) {
                return tipo;
            }
        }
        throw new IllegalArgumentException("tipo de máquina desconhecido: " + nome);
    }

    @Override
    public String toString() { return nome; }
}
