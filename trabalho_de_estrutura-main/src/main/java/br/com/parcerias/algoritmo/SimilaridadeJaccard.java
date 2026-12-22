package br.com.parcerias.algoritmo;

import br.com.parcerias.grafo.GrafoParcerias;
import br.com.parcerias.grafo.Relacionamento;
import br.com.parcerias.grafo.Vertice;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** Calcula similaridade entre vértices pela sobreposição de seus vizinhos. */
public final class SimilaridadeJaccard {

    /**
     * Trata relacionamentos de entrada e saída como adjacências, sem duplicar
     * vizinhos conectados por mais de uma aresta.
     */
    public ResultadoSimilaridade calcular(
            GrafoParcerias grafo, Vertice referencia, Vertice comparado) {
        validarVertice(grafo, referencia);
        validarVertice(grafo, comparado);

        List<Vertice> vizinhosReferencia = obterVizinhos(grafo, referencia);
        List<Vertice> vizinhosComparado = obterVizinhos(grafo, comparado);
        Set<Vertice> conjuntoReferencia = new LinkedHashSet<>(vizinhosReferencia);
        Set<Vertice> conjuntoComparado = new LinkedHashSet<>(vizinhosComparado);

        List<Vertice> comuns = vizinhosReferencia.stream()
                .filter(conjuntoComparado::contains)
                .toList();
        Set<Vertice> uniao = new LinkedHashSet<>(conjuntoReferencia);
        uniao.addAll(conjuntoComparado);

        double valor = uniao.isEmpty() ? 0.0 : (double) comuns.size() / uniao.size();
        return new ResultadoSimilaridade(
                referencia, comparado, vizinhosReferencia, vizinhosComparado,
                comuns, new ArrayList<>(uniao), valor);
    }

    /**
     * Produz ranking decrescente. Um tipo nulo/em branco não filtra; limite nulo
     * retorna todos os candidatos, exceto o próprio vértice de referência.
     */
    public List<ResultadoSimilaridade> buscarMaisSimilares(
            GrafoParcerias grafo, Vertice referencia, String tipo, Integer limite) {
        validarVertice(grafo, referencia);
        if (limite != null && limite < 1) {
            throw new IllegalArgumentException("O limite deve ser pelo menos 1.");
        }

        String filtro = tipo == null || tipo.isBlank() ? null : tipo.trim();
        List<ResultadoSimilaridade> resultados = new ArrayList<>();
        for (Vertice candidato : grafo.obterVertices()) {
            if (candidato.equals(referencia)) continue;
            if (filtro != null && !candidato.getTipo().equalsIgnoreCase(filtro)) continue;
            resultados.add(calcular(grafo, referencia, candidato));
        }

        resultados.sort(Comparator
                .comparingDouble(ResultadoSimilaridade::getSimilaridade).reversed()
                .thenComparing(r -> r.getVerticeComparado().getEntidade().getNome(),
                        String.CASE_INSENSITIVE_ORDER)
                .thenComparing(r -> r.getVerticeComparado().getId()));
        if (limite != null && resultados.size() > limite) {
            return List.copyOf(resultados.subList(0, limite));
        }
        return List.copyOf(resultados);
    }

    private static List<Vertice> obterVizinhos(GrafoParcerias grafo, Vertice vertice) {
        Set<Vertice> vizinhos = new LinkedHashSet<>();
        for (Relacionamento relacionamento : grafo.obterRelacionamentosConectados(vertice)) {
            if (relacionamento.getOrigem().equals(vertice)) {
                vizinhos.add(relacionamento.getDestino());
            }
            if (relacionamento.getDestino().equals(vertice)) {
                vizinhos.add(relacionamento.getOrigem());
            }
        }
        return grafo.obterVertices().stream()
                .filter(vizinhos::contains)
                .toList();
    }

    private static void validarVertice(GrafoParcerias grafo, Vertice vertice) {
        Objects.requireNonNull(grafo, "O grafo não pode ser nulo.");
        Objects.requireNonNull(vertice, "O vértice não pode ser nulo.");
        if (grafo.obterVertice(vertice.getId()) != vertice) {
            throw new IllegalArgumentException("O vértice informado não pertence ao grafo.");
        }
    }
}
