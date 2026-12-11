package dao;

import excecao.RegistroDuplicadoException;
import excecao.RegistroNaoEncontradoException;

import java.io.IOException;
import java.util.List;

/**
 * Contrato de persistência para qualquer entidade.
 *
 * @param <T> tipo da entidade
 * @param <K> tipo da chave (documento, código, id)
 */
public interface Repositorio<T, K> {
    List<T> listar() throws IOException;

    T buscar(K chave) throws IOException, RegistroNaoEncontradoException;

    void salvar(T item) throws IOException, RegistroDuplicadoException;

    void atualizar(T item) throws IOException, RegistroNaoEncontradoException;

    void remover(K chave) throws IOException, RegistroNaoEncontradoException;
}
