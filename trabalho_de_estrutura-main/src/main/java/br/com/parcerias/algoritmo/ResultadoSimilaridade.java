package br.com.parcerias.algoritmo;

import br.com.parcerias.grafo.Vertice;
import java.util.List;
import java.util.Objects;

/** Resultado detalhado da similaridade de Jaccard entre dois vértices. */
public final class ResultadoSimilaridade {
    private final Vertice verticeReferencia;
    private final Vertice verticeComparado;
    private final List<Vertice> vizinhosReferencia;
    private final List<Vertice> vizinhosComparado;
    private final List<Vertice> vizinhosComuns;
    private final List<Vertice> uniaoVizinhos;
    private final double similaridade;

    public ResultadoSimilaridade(
            Vertice verticeReferencia,
            Vertice verticeComparado,
            List<Vertice> vizinhosReferencia,
            List<Vertice> vizinhosComparado,
            List<Vertice> vizinhosComuns,
            List<Vertice> uniaoVizinhos,
            double similaridade) {
        this.verticeReferencia = Objects.requireNonNull(verticeReferencia);
        this.verticeComparado = Objects.requireNonNull(verticeComparado);
        this.vizinhosReferencia = List.copyOf(vizinhosReferencia);
        this.vizinhosComparado = List.copyOf(vizinhosComparado);
        this.vizinhosComuns = List.copyOf(vizinhosComuns);
        this.uniaoVizinhos = List.copyOf(uniaoVizinhos);
        this.similaridade = similaridade;
    }

    public Vertice getVerticeReferencia() { return verticeReferencia; }
    public Vertice getVerticeComparado() { return verticeComparado; }
    public Vertice getReferencia() { return verticeReferencia; }
    public Vertice getComparado() { return verticeComparado; }
    public List<Vertice> getVizinhosReferencia() { return vizinhosReferencia; }
    public List<Vertice> getVizinhosComparado() { return vizinhosComparado; }
    public List<Vertice> getVizinhosComuns() { return vizinhosComuns; }
    public List<Vertice> getUniaoVizinhos() { return uniaoVizinhos; }
    public double getSimilaridade() { return similaridade; }
}
