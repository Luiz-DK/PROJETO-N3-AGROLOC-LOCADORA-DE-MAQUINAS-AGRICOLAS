package dao;

import excecao.AgroLocException;
import excecao.RegistroDuplicadoException;
import excecao.RegistroNaoEncontradoException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Toda a lógica de arquivo de texto (ler, gravar, procurar pela chave) fica aqui, uma única vez.
 * Cada entidade só ensina como virar linha, como voltar de linha e qual é a sua chave.
 */
public abstract class RepositorioArquivo<T, K> implements Repositorio<T, K> {
    protected static final String SEPARADOR = ";";

    private final Path arquivo;
    private final String entidade;

    protected RepositorioArquivo(Path arquivo, String entidade) {
        this.arquivo = arquivo;
        this.entidade = entidade;
    }

    protected abstract String paraLinha(T item);

    protected abstract T deLinha(String linha) throws AgroLocException, IOException;

    protected abstract K chaveDe(T item);

    @Override
    public List<T> listar() throws IOException {
        List<T> itens = new ArrayList<>();
        if (!Files.exists(arquivo)) {
            return itens;
        }
        int numero = 0;
        for (String linha : Files.readAllLines(arquivo, StandardCharsets.UTF_8)) {
            numero++;
            if (!linha.isBlank()) {
                itens.add(converter(linha, numero));
            }
        }
        return itens;
    }

    @Override
    public T buscar(K chave) throws IOException, RegistroNaoEncontradoException {
        for (T item : listar()) {
            if (chaveDe(item).equals(chave)) {
                return item;
            }
        }
        throw new RegistroNaoEncontradoException(entidade, chave);
    }

    @Override
    public void salvar(T item) throws IOException, RegistroDuplicadoException {
        List<T> itens = listar();
        if (indiceDe(itens, chaveDe(item)) >= 0) {
            throw new RegistroDuplicadoException(entidade, chaveDe(item));
        }
        itens.add(item);
        gravar(itens);
    }

    @Override
    public void atualizar(T item) throws IOException, RegistroNaoEncontradoException {
        List<T> itens = listar();
        int indice = indiceDe(itens, chaveDe(item));
        if (indice < 0) {
            throw new RegistroNaoEncontradoException(entidade, chaveDe(item));
        }
        itens.set(indice, item);
        gravar(itens);
    }

    @Override
    public void remover(K chave) throws IOException, RegistroNaoEncontradoException {
        List<T> itens = listar();
        int indice = indiceDe(itens, chave);
        if (indice < 0) {
            throw new RegistroNaoEncontradoException(entidade, chave);
        }
        itens.remove(indice);
        gravar(itens);
    }

    private int indiceDe(List<T> itens, K chave) {
        for (int i = 0; i < itens.size(); i++) {
            if (chaveDe(itens.get(i)).equals(chave)) {
                return i;
            }
        }
        return -1;
    }

    /** Converte todas as linhas antes de escrever: se algo for inválido, o arquivo não é tocado. */
    private void gravar(List<T> itens) throws IOException {
        List<String> linhas = new ArrayList<>();
        for (T item : itens) {
            linhas.add(paraLinha(item));
        }
        Path pasta = arquivo.toAbsolutePath().getParent();
        if (pasta != null) {
            Files.createDirectories(pasta);
        }
        Files.write(arquivo, linhas, StandardCharsets.UTF_8);
    }

    private T converter(String linha, int numero) throws IOException {
        try {
            return deLinha(linha);
        } catch (AgroLocException | RuntimeException e) {
            throw new IOException("Linha " + numero + " inválida em " + arquivo + ": " + e.getMessage(), e);
        }
    }

    /** Texto livre não pode conter o separador nem quebra de linha, senão corrompe o arquivo. */
    protected static String campo(String valor) {
        if (valor == null) {
            return "";
        }
        if (valor.contains(SEPARADOR) || valor.contains("\n") || valor.contains("\r")) {
            throw new IllegalArgumentException("O texto \"" + valor + "\" contém ';' ou quebra de linha, "
                    + "que não são permitidos. Remova esse caractere.");
        }
        return valor;
    }

    /** split com -1 preserva campos vazios no fim da linha (ex.: telefone em branco). */
    protected static String[] separar(String linha, int esperados) {
        String[] partes = linha.split(SEPARADOR, -1);
        if (partes.length != esperados) {
            throw new IllegalArgumentException("esperava " + esperados + " campos, encontrou " + partes.length);
        }
        return partes;
    }
}
