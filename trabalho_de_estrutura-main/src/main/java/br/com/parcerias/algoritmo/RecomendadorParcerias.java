package br.com.parcerias.algoritmo;

import br.com.parcerias.grafo.GrafoParcerias;
import br.com.parcerias.grafo.Vertice;
import br.com.parcerias.modelo.DemandaTecnologica;
import br.com.parcerias.modelo.Entidade;
import br.com.parcerias.modelo.Laboratorio;
import br.com.parcerias.modelo.Pesquisador;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Recomenda pesquisadores e laboratórios para uma demanda tecnológica
 * usando as pontuações produzidas pelo PageRank personalizado.
 */
public class RecomendadorParcerias {

    private final PageRankPersonalizado pageRank = new PageRankPersonalizado();

    /**
     * Retorna parceiros alcançáveis a partir da demanda, em ordem decrescente
     * de pontuação. Entidades intermediárias (empresa, competência, área etc.)
     * não aparecem no ranking final.
     */
    public List<ResultadoPageRank> recomendar(
            GrafoParcerias grafo,
            Vertice verticeDemanda) {

        if (grafo == null || verticeDemanda == null) {
            throw new IllegalArgumentException("Grafo e demanda são obrigatórios.");
        }

        if (!(verticeDemanda.getEntidade() instanceof DemandaTecnologica)) {
            throw new IllegalArgumentException(
                    "O vértice selecionado não representa uma demanda tecnológica.");
        }

        Map<Vertice, Double> pontuacoes =
                pageRank.calcular(grafo, verticeDemanda);

        List<ResultadoPageRank> resultados = new ArrayList<>();

        for (Map.Entry<Vertice, Double> entrada : pontuacoes.entrySet()) {
            Entidade entidade = entrada.getKey().getEntidade();
            double pontuacao = entrada.getValue();

            boolean ehParceiro = entidade instanceof Pesquisador
                    || entidade instanceof Laboratorio;

            // Não exibe candidatos desconectados da demanda ou sem peso de ligação positivo.
            if (ehParceiro && pontuacao > 0.0) {
                resultados.add(new ResultadoPageRank(entidade, pontuacao));
            }
        }

        // PageRankPersonalizado já devolve um mapa ordenado; esta ordenação
        // mantém a garantia mesmo se a implementação do algoritmo mudar.
        resultados.sort((a, b) ->
                Double.compare(b.getPontuacao(), a.getPontuacao()));

        return List.copyOf(resultados);
    }
}
