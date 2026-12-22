
package br.com.parcerias.algoritmo;

import br.com.parcerias.grafo.GrafoParcerias;
import br.com.parcerias.grafo.Vertice;
import br.com.parcerias.gerador.GeradorDadosSinteticos;
import br.com.parcerias.modelo.DemandaTecnologica;
import br.com.parcerias.modelo.Entidade;
import br.com.parcerias.modelo.Laboratorio;
import br.com.parcerias.modelo.Pesquisador;
import br.com.parcerias.repositorio.BaseDados;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AvaliacaoPageRank {

    private static final int LIMITE_TOP = 10;

    public static void executar() {
        System.out.println("===== AVALIAÇÃO DO PAGERANK PERSONALIZADO =====");

        BaseDados base = GeradorDadosSinteticos.gerarPadrao(42L);
        GrafoParcerias grafo = base.montarGrafo();

        List<DemandaTecnologica> demandas =
                base.getDemandas().listarTodos();

        RecomendadorParcerias recomendador = new RecomendadorParcerias();
        BuscaPalavraChave busca = new BuscaPalavraChave();

        if (demandas.isEmpty()) {
            System.out.println("Nenhuma demanda encontrada.");
            return;
        }

        int demandasAvaliadas = 0;
        int filtrosValidos = 0;
        int ordenacoesValidas = 0;
        double somaCoincidencias = 0;

        for (DemandaTecnologica demanda : demandas) {
            Vertice verticeDemanda = grafo.obterVertice(demanda);

            if (verticeDemanda == null) {
                continue;
            }

            List<ResultadoPageRank> rankingPageRank =
                    recomendador.recomendar(grafo, verticeDemanda);

            List<ResultadoBusca> rankingBusca =
                    busca.buscarPorDemanda(demanda, grafo, false);

            boolean filtroValido = rankingPageRank.stream()
                    .allMatch(r -> ehParceiro(r.getEntidade()));

            boolean ordenacaoValida = true;

            for (int i = 1; i < rankingPageRank.size(); i++) {
                if (rankingPageRank.get(i - 1).getPontuacao()
                        < rankingPageRank.get(i).getPontuacao()) {
                    ordenacaoValida = false;
                    break;
                }
            }

            List<ResultadoPageRank> topPageRank =
                    rankingPageRank.subList(
                            0, Math.min(LIMITE_TOP, rankingPageRank.size()));

            List<ResultadoBusca> topBusca =
                    rankingBusca.subList(
                            0, Math.min(LIMITE_TOP, rankingBusca.size()));

            Set<Entidade> entidadesPageRank = new HashSet<>();
            for (ResultadoPageRank resultado : topPageRank) {
                entidadesPageRank.add(resultado.getEntidade());
            }

            Set<Entidade> entidadesBusca = new HashSet<>();
            for (ResultadoBusca resultado : topBusca) {
                entidadesBusca.add(resultado.getEntidade());
            }

            Set<Entidade> comuns = new HashSet<>(entidadesPageRank);
            comuns.retainAll(entidadesBusca);

            int menorRanking = Math.min(
                    entidadesPageRank.size(), entidadesBusca.size());

            double coincidencia = menorRanking == 0
                    ? 0
                    : comuns.size() * 100.0 / menorRanking;

            demandasAvaliadas++;
            if (filtroValido) filtrosValidos++;
            if (ordenacaoValida) ordenacoesValidas++;
            somaCoincidencias += coincidencia;

            System.out.printf("%nDemanda: %s%n", demanda.getNome());
            System.out.printf("PageRank: %d resultados%n",
                    rankingPageRank.size());
            System.out.printf("Busca por palavras-chave: %d resultados%n",
                    rankingBusca.size());
            System.out.printf("Entidades em comum no Top 10: %d%n",
                    comuns.size());
            System.out.printf("Coincidência entre os rankings: %.2f%%%n",
                    coincidencia);
        }

        if (demandasAvaliadas == 0) {
            System.out.println("Nenhuma demanda pôde ser avaliada.");
            return;
        }

        System.out.println("\n===== RESUMO DA AVALIAÇÃO =====");
        System.out.println("Demandas avaliadas: " + demandasAvaliadas);
        System.out.println("Filtros de entidades válidos: "
                + filtrosValidos + "/" + demandasAvaliadas);
        System.out.println("Ordenações válidas: "
                + ordenacoesValidas + "/" + demandasAvaliadas);
        System.out.printf("Coincidência média entre rankings: %.2f%%%n",
                somaCoincidencias / demandasAvaliadas);

        System.out.println("\nObservação: coincidência mede semelhança");
        System.out.println("entre os rankings, não a precisão das recomendações.");
        System.out.println("Os dados utilizados são sintéticos.");
    }

    private static boolean ehParceiro(Entidade entidade) {
        return entidade instanceof Pesquisador
                || entidade instanceof Laboratorio;
    }
}
