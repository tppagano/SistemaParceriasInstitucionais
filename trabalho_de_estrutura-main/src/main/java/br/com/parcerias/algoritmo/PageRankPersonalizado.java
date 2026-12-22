package br.com.parcerias.algoritmo;

import br.com.parcerias.grafo.GrafoParcerias;
import br.com.parcerias.grafo.Relacionamento;
import br.com.parcerias.grafo.Vertice;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PageRankPersonalizado {

    private static final double AMORTECIMENTO = 0.85;
    private static final double TOLERANCIA = 0.00000001;
    private static final int MAX_ITERACOES = 100;

    private static class Percurso {
        private final Vertice destino;
        private final Relacionamento relacionamentoOriginal;
        private final boolean inverso;

        private Percurso(
                Vertice destino,
                Relacionamento relacionamentoOriginal,
                boolean inverso) {
            this.destino = destino;
            this.relacionamentoOriginal = relacionamentoOriginal;
            this.inverso = inverso;
        }
    }

    public Map<Vertice, Double> calcular(
            GrafoParcerias grafo,
            Vertice demandaInicial) {

        if (grafo == null || demandaInicial == null) {
            throw new IllegalArgumentException("Grafo e demanda são obrigatórios.");
        }

        List<Vertice> vertices = grafo.obterVertices();

        if (!vertices.contains(demandaInicial)) {
            throw new IllegalArgumentException(
                    "A demanda inicial não pertence ao grafo.");
        }

        Map<Vertice, List<Percurso>> percursos = new LinkedHashMap<>();

        for (Vertice vertice : vertices) {
            percursos.put(vertice, new ArrayList<>());
        }

        // Cria percursos internos nos dois sentidos,
        // sem modificar os relacionamentos originais.
        for (Relacionamento relacionamento : grafo.obterArestas()) {
            Vertice origem = relacionamento.getOrigem();
            Vertice destino = relacionamento.getDestino();

            percursos.get(origem).add(
                    new Percurso(destino, relacionamento, false));

            if (!origem.equals(destino)) {
                percursos.get(destino).add(
                        new Percurso(origem, relacionamento, true));
            }
        }

        Map<Vertice, Double> pontuacoes = new LinkedHashMap<>();

        for (Vertice vertice : vertices) {
            pontuacoes.put(vertice,
                    vertice.equals(demandaInicial) ? 1.0 : 0.0);
        }

        for (int iteracao = 0; iteracao < MAX_ITERACOES; iteracao++) {

            Map<Vertice, Double> novasPontuacoes = new LinkedHashMap<>();

            for (Vertice vertice : vertices) {
                novasPontuacoes.put(vertice, 0.0);
            }

            double massaSemSaida = 0.0;

            for (Vertice atual : vertices) {
                double pontuacaoAtual = pontuacoes.get(atual);
                List<Percurso> saidas = percursos.get(atual);

                double somaPesos = saidas.stream()
                        .mapToDouble(p -> p.relacionamentoOriginal.getPeso())
                        .filter(peso -> peso > 0)
                        .sum();

                if (somaPesos == 0.0) {
                    massaSemSaida += pontuacaoAtual;
                    continue;
                }

                for (Percurso percurso : saidas) {
                    double peso = percurso.relacionamentoOriginal.getPeso();

                    if (peso <= 0) {
                        continue;
                    }

                    double contribuicao = AMORTECIMENTO
                            * pontuacaoAtual
                            * (peso / somaPesos);

                    novasPontuacoes.merge(
                            percurso.destino,
                            contribuicao,
                            Double::sum);
                }
            }

            // A demanda é o ponto de retorno da personalização.
            double retorno = (1.0 - AMORTECIMENTO)
                    + (AMORTECIMENTO * massaSemSaida);

            novasPontuacoes.merge(
                    demandaInicial, retorno, Double::sum);

            double diferenca = 0.0;

            for (Vertice vertice : vertices) {
                diferenca += Math.abs(
                        novasPontuacoes.get(vertice)
                                - pontuacoes.get(vertice));
            }

            pontuacoes = novasPontuacoes;

            if (diferenca < TOLERANCIA) {
                break;
            }
        }

        Map<Vertice, Double> ordenadas = new LinkedHashMap<>();

        pontuacoes.entrySet().stream()
                .sorted(Map.Entry.<Vertice, Double>comparingByValue(
                        Comparator.reverseOrder()))
                .forEach(entrada ->
                        ordenadas.put(entrada.getKey(), entrada.getValue()));

        return ordenadas;
    }
}
