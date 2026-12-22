package br.com.parcerias.algoritmo;

import br.com.parcerias.grafo.Relacionamento;
import br.com.parcerias.grafo.Vertice;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Caminho entre duas entidades: sequência de vértices e as arestas que os ligam.
 * Sempre há uma aresta a menos do que vértices.
 */
public class Caminho {
    private final List<Vertice> vertices;
    private final List<Relacionamento> arestas;
    private final double custo;

    public Caminho(List<Vertice> vertices, List<Relacionamento> arestas) {
        if (vertices == null || vertices.isEmpty()) {
            throw new IllegalArgumentException("O caminho precisa ter ao menos um vértice.");
        }
        if (arestas == null || arestas.size() != vertices.size() - 1) {
            throw new IllegalArgumentException("O caminho deve ter uma aresta a menos que vértices.");
        }
        this.vertices = Collections.unmodifiableList(new ArrayList<>(vertices));
        this.arestas = Collections.unmodifiableList(new ArrayList<>(arestas));
        this.custo = calcularCusto(this.arestas);
    }

    /** Relacionamentos mais fortes (peso maior) custam menos: custo = soma de 1/peso. */
    private static double calcularCusto(List<Relacionamento> arestas) {
        double total = 0;
        for (Relacionamento r : arestas) {
            double peso = r.getPeso();
            total += peso > 0 ? 1.0 / peso : 1.0;
        }
        return total;
    }

    public List<Vertice> getVertices() { return vertices; }
    public List<Relacionamento> getArestas() { return arestas; }
    public double getCusto() { return custo; }
    public Vertice getOrigem() { return vertices.get(0); }
    public Vertice getDestino() { return vertices.get(vertices.size() - 1); }

    /** Número de arestas (passos) do caminho. */
    public int tamanho() { return arestas.size(); }

    /** Ex.: Empresa: AgroSoluções -[APRESENTA_DEMANDA]-> DemandaTecnologica: Monitoramento de lavouras */
    public String descricaoLegivel() {
        StringBuilder sb = new StringBuilder(String.valueOf(vertices.get(0)));
        for (int i = 0; i < arestas.size(); i++) {
            Relacionamento r = arestas.get(i);
            Vertice atual = vertices.get(i);
            Vertice proximo = vertices.get(i + 1);
            boolean sentidoOriginal = r.getOrigem() == atual && r.getDestino() == proximo;
            String tipo = String.valueOf(r.getTipo());
            sb.append(sentidoOriginal ? " -[" + tipo + "]-> " : " <-[" + tipo + "]- ");
            sb.append(proximo);
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return descricaoLegivel() + String.format("  (passos=%d, custo=%.3f)", tamanho(), custo);
    }
}
