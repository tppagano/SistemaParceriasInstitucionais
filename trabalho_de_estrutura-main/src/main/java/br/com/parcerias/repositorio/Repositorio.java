package br.com.parcerias.repositorio;

import br.com.parcerias.modelo.Entidade;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Repositório genérico em memória para qualquer entidade do modelo
 * (Pesquisador, Empresa, Laboratorio, Competencia, ...).
 * A chave é o id da entidade em texto, a mesma usada pelo GrafoParcerias.
 */
public class Repositorio<T extends Entidade> {
    private final Map<String, T> itens = new LinkedHashMap<>();

    /** Insere ou substitui (mesmo id). */
    public T salvar(T entidade) {
        Objects.requireNonNull(entidade, "A entidade não pode ser nula.");
        itens.put(entidade.getId().toString(), entidade);
        return entidade;
    }

    public Optional<T> buscarPorId(String id) {
        return Optional.ofNullable(itens.get(id));
    }

    public List<T> listarTodos() {
        return new ArrayList<>(itens.values());
    }

    public boolean remover(String id) {
        return itens.remove(id) != null;
    }

    public int quantidade() { return itens.size(); }
}