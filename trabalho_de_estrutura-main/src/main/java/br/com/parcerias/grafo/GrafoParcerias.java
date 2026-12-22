package br.com.parcerias.grafo;

import br.com.parcerias.modelo.Entidade;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Implementação própria de grafo heterogêneo por listas de adjacência tipadas.
 * As arestas são armazenadas como direcionadas: origem -> destino.
 */
public class GrafoParcerias {
    private final Map<String, Vertice> verticesPorId = new LinkedHashMap<>();
    private final Map<String, List<Relacionamento>> listasAdjacenciaTipadas = new LinkedHashMap<>();
    private final List<Vertice> vertices = new ArrayList<>();
    private final List<Relacionamento> arestas = new ArrayList<>();

    public Vertice adicionarVertice(Entidade entidade) {
        Objects.requireNonNull(entidade, "A entidade não pode ser nula.");
        String id = entidade.getId().toString();
        Vertice existente = verticesPorId.get(id);
        if (existente != null) return existente;
        Vertice novo = new Vertice(entidade);
        verticesPorId.put(id, novo);
        vertices.add(novo);
        return novo;
    }

    public Relacionamento adicionarRelacionamento(Entidade origem, Entidade destino,
                                                   TipoRelacionamento tipo, double peso) {
        Vertice vOrigem = adicionarVertice(origem);
        Vertice vDestino = adicionarVertice(destino);
        boolean duplicado = vOrigem.getArestasSaindo().stream()
                .anyMatch(r -> r.getDestino().equals(vDestino) && r.getTipo() == tipo);
        if (duplicado) {
            throw new IllegalArgumentException(
                    "Já existe um relacionamento desse tipo entre os vértices informados.");
        }
        Relacionamento relacionamento = new Relacionamento(vOrigem, vDestino, tipo, peso);
        arestas.add(relacionamento);
        vOrigem.adicionarArestaSaindo(relacionamento);
        vDestino.adicionarArestaEntrando(relacionamento);
        listasAdjacenciaTipadas.computeIfAbsent(chave(vOrigem, tipo), k -> new ArrayList<>())
                .add(relacionamento);
        return relacionamento;
    }

    private String chave(Vertice origem, TipoRelacionamento tipo) {
        return origem.getId() + "|" + tipo.name();
    }

    public Vertice obterVertice(Entidade entidade) {
        if (entidade == null) return null;
        return verticesPorId.get(entidade.getId().toString());
    }

    public Vertice obterVertice(String id) { return verticesPorId.get(id); }

    /** Retorna somente arestas cuja origem é o vértice informado. */
    public List<Relacionamento> obterRelacionamentosSaindo(Vertice vertice) {
        if (vertice == null) return Collections.emptyList();
        return vertice.getArestasSaindo();
    }

    /**
     * Retorna arestas incidentes ao vértice, tanto de saída quanto de entrada.
     * A direção original de cada relacionamento é preservada.
     */
    public List<Relacionamento> obterRelacionamentosConectados(Vertice vertice) {
        if (vertice == null) return Collections.emptyList();
        return arestas.stream()
                .filter(r -> r.getOrigem() == vertice || r.getDestino() == vertice)
                .collect(Collectors.toUnmodifiableList());
    }

    public List<Relacionamento> obterRelacionamentosSaindo(Vertice vertice, TipoRelacionamento tipo) {
        if (vertice == null || tipo == null) return Collections.emptyList();
        return Collections.unmodifiableList(
                listasAdjacenciaTipadas.getOrDefault(chave(vertice, tipo), List.of()));
    }

    public List<Vertice> obterVertices() { return Collections.unmodifiableList(vertices); }
    public List<Relacionamento> obterArestas() { return Collections.unmodifiableList(arestas); }

    public List<Vertice> obterVizinhos(Vertice vertice) {
        return obterRelacionamentosSaindo(vertice).stream()
                .map(Relacionamento::getDestino).collect(Collectors.toUnmodifiableList());
    }

    public List<Relacionamento> obterRelacionamentosEntre(Vertice origem, Vertice destino) {
        if (origem == null || destino == null) return Collections.emptyList();
        return origem.getArestasSaindo().stream()
                .filter(r -> r.getDestino().equals(destino))
                .collect(Collectors.toUnmodifiableList());
    }

    /** Remove um relacionamento de todas as estruturas internas do grafo. */
    public boolean removerRelacionamento(Relacionamento relacionamento) {
        if (relacionamento == null || !arestas.remove(relacionamento)) return false;

        relacionamento.getOrigem().removerArestaSaindo(relacionamento);
        relacionamento.getDestino().removerArestaEntrando(relacionamento);

        String chave = chave(relacionamento.getOrigem(), relacionamento.getTipo());
        List<Relacionamento> tipadas = listasAdjacenciaTipadas.get(chave);
        if (tipadas != null) {
            tipadas.remove(relacionamento);
            if (tipadas.isEmpty()) listasAdjacenciaTipadas.remove(chave);
        }
        return true;
    }

    /** Remove um vértice e todos os relacionamentos incidentes. */
    public boolean removerVertice(Vertice vertice) {
        if (vertice == null || verticesPorId.get(vertice.getId()) != vertice) return false;

        for (Relacionamento relacionamento : new ArrayList<>(obterRelacionamentosConectados(vertice))) {
            removerRelacionamento(relacionamento);
        }
        verticesPorId.remove(vertice.getId());
        vertices.remove(vertice);
        listasAdjacenciaTipadas.keySet().removeIf(k -> k.startsWith(vertice.getId() + "|"));
        return true;
    }

    /**
     * Atualiza o peso sem alterar a posição lógica da aresta nas listas do grafo.
     * Relacionamento é imutável, portanto uma nova instância substitui a anterior.
     */
    public Relacionamento atualizarPeso(Relacionamento antigo, double novoPeso) {
        if (antigo == null) {
            throw new IllegalArgumentException("O relacionamento não pode ser nulo.");
        }
        int indiceGeral = arestas.indexOf(antigo);
        if (indiceGeral < 0) {
            throw new IllegalArgumentException("O relacionamento não pertence ao grafo.");
        }

        Relacionamento atualizado = new Relacionamento(
                antigo.getOrigem(), antigo.getDestino(), antigo.getTipo(), novoPeso);

        String chave = chave(antigo.getOrigem(), antigo.getTipo());
        List<Relacionamento> tipadas = listasAdjacenciaTipadas.get(chave);
        if (tipadas == null) {
            throw new IllegalStateException("A lista de adjacência tipada está inconsistente.");
        }
        int indiceTipado = tipadas.indexOf(antigo);
        if (indiceTipado < 0) {
            throw new IllegalStateException("O relacionamento não está na lista de adjacência.");
        }

        arestas.set(indiceGeral, atualizado);
        tipadas.set(indiceTipado, atualizado);
        antigo.getOrigem().substituirArestaSaindo(antigo, atualizado);
        antigo.getDestino().substituirArestaEntrando(antigo, atualizado);
        return atualizado;
    }

    public int quantidadeVertices() { return vertices.size(); }
    public int quantidadeArestas() { return arestas.size(); }
}
