package model;

public class Cliente {
    private final String documento;
    private String nome;
    private String cidade;
    private String telefone;

    public Cliente(String documento, String nome, String cidade, String telefone) {
        this.documento = validarDocumento(documento);
        setNome(nome);
        this.cidade = cidade;
        this.telefone = telefone;
    }

    private static String validarDocumento(String documento) {
        if (documento == null) {
            throw new IllegalArgumentException("Documento obrigatório: informe um CPF (11 dígitos) ou CNPJ (14 dígitos).");
        }
        String digitos = somenteDigitos(documento);
        if (digitos.length() != 11 && digitos.length() != 14) {
            throw new IllegalArgumentException("Documento inválido: \"" + documento + "\" tem "
                    + digitos.length() + " dígitos. Informe 11 (CPF) ou 14 (CNPJ).");
        }
        return digitos;
    }

    /** Remove máscara (pontos, traço, barra) e deixa só os dígitos. */
    public static String somenteDigitos(String documento) {
        return documento == null ? "" : documento.replaceAll("\\D", "");
    }

    public String getDocumento() { return documento; }
    public String getNome() { return nome; }
    public String getCidade() { return cidade; }
    public String getTelefone() { return telefone; }

    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome obrigatório: informe o nome do cliente.");
        }
        this.nome = nome.trim();
    }

    public void setCidade(String cidade) { this.cidade = cidade; }
    public void setTelefone(String telefone) { this.telefone = telefone; }

    @Override
    public String toString() {
        return nome + " (" + documento + ")";
    }
}
