package br.com.parcerias.algoritmo;

import br.com.parcerias.grafo.GrafoParcerias;
import br.com.parcerias.grafo.Relacionamento;
import br.com.parcerias.grafo.Vertice;
import br.com.parcerias.modelo.Entidade;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** DFS ponderada: mantém a recursão e aprofunda primeiro pelo vizinho de maior peso. */
public class BuscaProfundidadePonderada {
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

    public List<ResultadoPercurso> executarDetalhado(GrafoParcerias grafo, Entidade inicio) {
        return executarDetalhado(grafo, inicio, true);
    }

    public List<ResultadoPercurso> executarDetalhado(GrafoParcerias grafo, Entidade inicio,
                                                       boolean considerarEntradaESaida) {
        if (grafo == null || inicio == null || grafo.obterVertice(inicio) == null) {
            throw new IllegalArgumentException("Grafo ou entidade inicial não encontrado.");
        }
        List<ResultadoPercurso> resultados = new ArrayList<>();
        Set<Vertice> visitados = new HashSet<>();
        visitar(grafo, grafo.obterVertice(inicio), null, null, false, 0,
                visitados, resultados, considerarEntradaESaida, new ArrayList<>());
        return resultados;
    }

    private void visitar(GrafoParcerias grafo, Vertice atual, Vertice anterior,
                         Relacionamento relacionamentoAnterior, boolean sentidoInverso,
                         int profundidade, Set<Vertice> visitados,
                         List<ResultadoPercurso> resultados, boolean considerarEntradaESaida,
                         List<Entidade> caminhoAnterior) {
        visitados.add(atual);
        List<Entidade> caminho = new ArrayList<>(caminhoAnterior);
        caminho.add(atual.getEntidade());
        resultados.add(new ResultadoPercurso(atual.getEntidade(), profundidade,
                anterior == null ? null : anterior.getEntidade(), relacionamentoAnterior,
                sentidoInverso, caminho));

        List<Relacionamento> relacionamentos = new ArrayList<>(considerarEntradaESaida
                ? grafo.obterRelacionamentosConectados(atual)
                : grafo.obterRelacionamentosSaindo(atual));

        relacionamentos.sort(Comparator.comparingDouble(Relacionamento::getPeso).reversed());

        for (Relacionamento relacionamento : relacionamentos) {
            Vertice vizinho = obterVizinho(atual, relacionamento, considerarEntradaESaida);
            if (vizinho != null && !visitados.contains(vizinho)) {
                boolean inverso = relacionamento.getDestino() == atual;
                visitar(grafo, vizinho, atual, relacionamento, inverso, profundidade + 1,
                        visitados, resultados, considerarEntradaESaida, caminho);
            }
        }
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
