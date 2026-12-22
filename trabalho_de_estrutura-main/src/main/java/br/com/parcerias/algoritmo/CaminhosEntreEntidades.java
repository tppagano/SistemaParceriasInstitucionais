package br.com.parcerias.algoritmo;

import br.com.parcerias.grafo.GrafoParcerias;
import br.com.parcerias.grafo.Relacionamento;
import br.com.parcerias.grafo.TipoRelacionamento;
import br.com.parcerias.grafo.Vertice;
import br.com.parcerias.modelo.Entidade;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Algoritmo 2 do projeto: caminhos entre entidades.
 * Responde "por que esta empresa e este pesquisador estão conectados?" listando
 * os caminhos simples (sem repetir vértice) que ligam as duas entidades.
 *
 * Os caminhos são ordenados por custo (relacionamentos de peso maior custam menos)
 * e, em caso de empate, pelo menor número de passos.
 */
public class CaminhosEntreEntidades {
    public static final int LIMITE_PADRAO = 100;

    private final GrafoParcerias grafo;

    public CaminhosEntreEntidades(GrafoParcerias grafo) {
        this.grafo = Objects.requireNonNull(grafo, "O grafo não pode ser nulo.");
    }

    /**
     * Enumera caminhos simples de origem até destino com no máximo maxPassos arestas.
     *
     * @param ignorarDirecao true = percorre as arestas nos dois sentidos (o usual para
     *                       explicar conexões); false = respeita origem -> destino.
     * @param tiposPermitidos se não for nulo/vazio, só usa arestas desses tipos.
     * @param limite máximo de caminhos devolvidos (evita explosão combinatória).
     */
    public List<Caminho> encontrarCaminhos(Vertice origem, Vertice destino, int maxPassos,
                                           boolean ignorarDirecao,
                                           Set<TipoRelacionamento> tiposPermitidos, int limite) {
        if (origem == null || destino == null) return Collections.emptyList();
        if (maxPassos < 1) throw new IllegalArgumentException("maxPassos deve ser >= 1.");
        if (limite < 1) throw new IllegalArgumentException("limite deve ser >= 1.");
        if (origem == destino) return Collections.emptyList();

        List<Caminho> encontrados = new ArrayList<>();
        Set<Vertice> visitados = new HashSet<>();
        Deque<Vertice> pilhaVertices = new ArrayDeque<>();
        Deque<Relacionamento> pilhaArestas = new ArrayDeque<>();
        visitados.add(origem);
        pilhaVertices.addLast(origem);

        buscar(origem, destino, maxPassos, ignorarDirecao, tiposPermitidos, limite,
                visitados, pilhaVertices, pilhaArestas, encontrados);

        // Ordena por custo; o desempate evita ordem instável entre caminhos equivalentes.
        encontrados.sort(Comparator.comparingDouble(Caminho::getCusto)
                .thenComparingInt(Caminho::tamanho));
        return Collections.unmodifiableList(encontrados);
    }

    private void buscar(Vertice atual, Vertice destino, int passosRestantes, boolean ignorarDirecao,
                        Set<TipoRelacionamento> tipos, int limite, Set<Vertice> visitados,
                        Deque<Vertice> pilhaVertices, Deque<Relacionamento> pilhaArestas,
                        List<Caminho> encontrados) {
        if (passosRestantes == 0 || encontrados.size() >= limite) return;

        for (Relacionamento r : arestasDe(atual, ignorarDirecao)) {
            if (encontrados.size() >= limite) return;
            if (!tipoPermitido(r, tipos)) continue;

            Vertice proximo = (r.getOrigem() == atual) ? r.getDestino() : r.getOrigem();
            if (visitados.contains(proximo)) continue;

            pilhaVertices.addLast(proximo);
            pilhaArestas.addLast(r);

            if (proximo == destino) {
                encontrados.add(new Caminho(new ArrayList<>(pilhaVertices),
                        new ArrayList<>(pilhaArestas)));
            } else {
                visitados.add(proximo);
                buscar(proximo, destino, passosRestantes - 1, ignorarDirecao, tipos, limite,
                        visitados, pilhaVertices, pilhaArestas, encontrados);
                visitados.remove(proximo);
            }

            pilhaArestas.removeLast();
            pilhaVertices.removeLast();
        }
    }

    /** Caminho com menos arestas entre os dois vértices (busca em largura), ou null se não houver. */
    public Caminho caminhoMaisCurto(Vertice origem, Vertice destino, boolean ignorarDirecao) {
        if (origem == null || destino == null || origem == destino) return null;

        Map<Vertice, Relacionamento> arestaDeChegada = new HashMap<>();
        Map<Vertice, Vertice> anterior = new HashMap<>();
        Set<Vertice> visitados = new HashSet<>();
        Deque<Vertice> fila = new ArrayDeque<>();
        visitados.add(origem);
        fila.add(origem);

        while (!fila.isEmpty()) {
            Vertice atual = fila.poll();
            if (atual == destino) break;
            for (Relacionamento r : arestasDe(atual, ignorarDirecao)) {
                Vertice proximo = (r.getOrigem() == atual) ? r.getDestino() : r.getOrigem();
                if (visitados.add(proximo)) {
                    anterior.put(proximo, atual);
                    arestaDeChegada.put(proximo, r);
                    fila.add(proximo);
                }
            }
        }
        if (!visitados.contains(destino)) return null;

        List<Vertice> vertices = new ArrayList<>();
        List<Relacionamento> arestas = new ArrayList<>();
        for (Vertice v = destino; v != null; v = anterior.get(v)) {
            vertices.add(v);
            if (arestaDeChegada.containsKey(v)) arestas.add(arestaDeChegada.get(v));
        }
        Collections.reverse(vertices);
        Collections.reverse(arestas);
        return new Caminho(vertices, arestas);
    }

    /** Atalho: caminhos nos dois sentidos, sem filtro de tipo e com o limite padrão. */
    public List<Caminho> encontrarCaminhos(Entidade origem, Entidade destino, int maxPassos) {
        return encontrarCaminhos(grafo.obterVertice(origem), grafo.obterVertice(destino),
                maxPassos, true, null, LIMITE_PADRAO);
    }

    /** Atalho para o caminho mais curto entre duas entidades, nos dois sentidos. */
    public Caminho caminhoMaisCurto(Entidade origem, Entidade destino) {
        return caminhoMaisCurto(grafo.obterVertice(origem), grafo.obterVertice(destino), true);
    }

    private List<Relacionamento> arestasDe(Vertice v, boolean ignorarDirecao) {
        return ignorarDirecao ? grafo.obterRelacionamentosConectados(v)
                              : grafo.obterRelacionamentosSaindo(v);
    }

    private boolean tipoPermitido(Relacionamento r, Set<TipoRelacionamento> tipos) {
        return tipos == null || tipos.isEmpty() || tipos.contains(r.getTipo());
    }
}
