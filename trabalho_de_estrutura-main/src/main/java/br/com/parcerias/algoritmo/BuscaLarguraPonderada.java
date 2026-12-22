package br.com.parcerias.algoritmo;

import br.com.parcerias.grafo.GrafoParcerias;
import br.com.parcerias.grafo.Relacionamento;
import br.com.parcerias.grafo.Vertice;
import br.com.parcerias.modelo.Entidade;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/** BFS ponderada: mantém a fila FIFO e prioriza vizinhos de maior peso em cada nível. */
public class BuscaLarguraPonderada {
    /** Mantém compatibilidade com chamadas antigas. */
    public List<Entidade> executar(GrafoParcerias grafo, Entidade inicio) {
        return executar(grafo, inicio, true);
    }

    public List<Entidade> executar(GrafoParcerias grafo, Entidade inicio,
                                   boolean considerarEntradaESaida) {
        List<Entidade> entidades = new ArrayList<>();
        for (ResultadoPercurso passo : executarDetalhado(grafo, inicio, considerarEntradaESaida)) {
            entidades.add(passo.getEntidade());
        }
        return entidades;
    }

    /** Retorna profundidade, predecessor, aresta usada e caminho de cada vértice. */
    public List<ResultadoPercurso> executarDetalhado(GrafoParcerias grafo, Entidade inicio) {
        return executarDetalhado(grafo, inicio, true);
    }

    public List<ResultadoPercurso> executarDetalhado(GrafoParcerias grafo, Entidade inicio,
                                                       boolean considerarEntradaESaida) {
        if (grafo == null || inicio == null || grafo.obterVertice(inicio) == null) {
            throw new IllegalArgumentException("Grafo ou entidade inicial não encontrado.");
        }

        List<ResultadoPercurso> resultados = new ArrayList<>();
        Queue<Vertice> fila = new ArrayDeque<>();
        Set<Vertice> visitados = new HashSet<>();
        Map<Vertice, Integer> profundidades = new HashMap<>();
        Map<Vertice, Vertice> anteriores = new HashMap<>();
        Map<Vertice, Relacionamento> arestasAnteriores = new HashMap<>();
        Map<Vertice, Boolean> sentidosInversos = new HashMap<>();

        Vertice primeiro = grafo.obterVertice(inicio);
        fila.add(primeiro);
        visitados.add(primeiro);
        profundidades.put(primeiro, 0);

        while (!fila.isEmpty()) {
            Vertice atual = fila.poll();
            List<Entidade> caminho = reconstruirCaminho(atual, anteriores);
            resultados.add(new ResultadoPercurso(atual.getEntidade(), profundidades.get(atual),
                    anteriores.containsKey(atual) ? anteriores.get(atual).getEntidade() : null,
                    arestasAnteriores.get(atual), Boolean.TRUE.equals(sentidosInversos.get(atual)), caminho));

            List<Relacionamento> relacionamentos = new ArrayList<>(considerarEntradaESaida
                    ? grafo.obterRelacionamentosConectados(atual)
                    : grafo.obterRelacionamentosSaindo(atual));

            relacionamentos.sort(Comparator.comparingDouble(Relacionamento::getPeso).reversed());

            for (Relacionamento relacionamento : relacionamentos) {
                Vertice vizinho = obterVizinho(atual, relacionamento, considerarEntradaESaida);
                if (vizinho != null && visitados.add(vizinho)) {
                    fila.add(vizinho);
                    profundidades.put(vizinho, profundidades.get(atual) + 1);
                    anteriores.put(vizinho, atual);
                    arestasAnteriores.put(vizinho, relacionamento);
                    sentidosInversos.put(vizinho, relacionamento.getDestino() == atual);
                }
            }
        }
        return resultados;
    }

    private List<Entidade> reconstruirCaminho(Vertice atual, Map<Vertice, Vertice> anteriores) {
        List<Entidade> caminho = new ArrayList<>();
        Vertice cursor = atual;
        while (cursor != null) {
            caminho.add(0, cursor.getEntidade());
            cursor = anteriores.get(cursor);
        }
        return caminho;
    }

    private Vertice obterVizinho(Vertice atual, Relacionamento relacionamento,
                                 boolean considerarEntradaESaida) {
        if (relacionamento.getOrigem() == atual) return relacionamento.getDestino();
        if (considerarEntradaESaida && relacionamento.getDestino() == atual) return relacionamento.getOrigem();
        return null;
    }

    public void imprimir(GrafoParcerias grafo, Entidade inicio) {
        executar(grafo, inicio).forEach(e -> System.out.println(e.getNome()));
    }
}
