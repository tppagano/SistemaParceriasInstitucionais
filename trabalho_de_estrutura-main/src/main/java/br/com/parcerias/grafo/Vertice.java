package br.com.parcerias.grafo;

import br.com.parcerias.modelo.Entidade;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Representa um vértice e mantém suas arestas de entrada e saída. */
public class Vertice {
    private final String id;
    private final String tipo;
    private final Entidade entidade;
    private final List<Relacionamento> arestasEntrando = new ArrayList<>();
    private final List<Relacionamento> arestasSaindo = new ArrayList<>();

    public Vertice(Entidade entidade) {
        this.entidade = Objects.requireNonNull(entidade, "A entidade não pode ser nula.");
        this.id = entidade.getId().toString();
        this.tipo = entidade.getClass().getSimpleName();
    }

    public String getId() { return id; }
    public String getTipo() { return tipo; }
    public Entidade getEntidade() { return entidade; }
    public List<Relacionamento> getArestasEntrando() { return Collections.unmodifiableList(arestasEntrando); }
    public List<Relacionamento> getArestasSaindo() { return Collections.unmodifiableList(arestasSaindo); }
    public int getGrau() { return arestasEntrando.size() + arestasSaindo.size(); }

    void adicionarArestaSaindo(Relacionamento relacionamento) { arestasSaindo.add(relacionamento); }
    void adicionarArestaEntrando(Relacionamento relacionamento) { arestasEntrando.add(relacionamento); }
    void removerArestaSaindo(Relacionamento relacionamento) { arestasSaindo.remove(relacionamento); }
    void removerArestaEntrando(Relacionamento relacionamento) { arestasEntrando.remove(relacionamento); }
    void substituirArestaSaindo(Relacionamento antiga, Relacionamento nova) {
        int indice = arestasSaindo.indexOf(antiga);
        if (indice >= 0) arestasSaindo.set(indice, nova);
    }
    void substituirArestaEntrando(Relacionamento antiga, Relacionamento nova) {
        int indice = arestasEntrando.indexOf(antiga);
        if (indice >= 0) arestasEntrando.set(indice, nova);
    }

    @Override public boolean equals(Object obj) { return obj instanceof Vertice v && id.equals(v.id); }
    @Override public int hashCode() { return id.hashCode(); }
    @Override public String toString() { return tipo + ": " + entidade.getNome(); }
}
