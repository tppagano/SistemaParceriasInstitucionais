package br.com.parcerias;

import br.com.parcerias.algoritmo.Caminho;
import br.com.parcerias.algoritmo.CaminhosEntreEntidades;
import br.com.parcerias.gerador.GeradorDadosSinteticos;
import br.com.parcerias.grafo.GrafoParcerias;
import br.com.parcerias.modelo.DemandaTecnologica;
import br.com.parcerias.modelo.Pesquisador;
import br.com.parcerias.repositorio.BaseDados;
import br.com.parcerias.repositorio.PersistenciaCsv;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/** Demonstra: gerar dados -> salvar -> recarregar -> montar grafo -> caminhos entre entidades. */
public class TesteCaminhos {
    public static void main(String[] args) throws IOException {
        Path pasta = Path.of("dados_sinteticos");

        BaseDados gerada = GeradorDadosSinteticos.gerarPadrao(42);
        PersistenciaCsv.salvar(gerada, pasta);
        System.out.println("Dados salvos em: " + pasta.toAbsolutePath());

        BaseDados base = PersistenciaCsv.carregar(pasta);
        GrafoParcerias grafo = base.montarGrafo();
        System.out.printf("Recarregado: %d vértices, %d arestas (original: %d entidades, %d ligações)%n",
                grafo.quantidadeVertices(), grafo.quantidadeArestas(),
                gerada.todasEntidades().size(), gerada.getLigacoes().size());

        CaminhosEntreEntidades algoritmo = new CaminhosEntreEntidades(grafo);
        DemandaTecnologica demanda = base.getDemandas().listarTodos().get(0);
        System.out.println("\nDemanda: " + demanda.getNome());

        int mostrados = 0;
        for (Pesquisador pesquisador : base.getPesquisadores().listarTodos()) {
            List<Caminho> caminhos = algoritmo.encontrarCaminhos(demanda, pesquisador, 3);
            if (caminhos.isEmpty()) continue;

            System.out.println("\nPesquisador: " + pesquisador.getNome()
                    + " (" + caminhos.size() + " caminho(s) de até 3 passos)");
            caminhos.stream().limit(3).forEach(c -> System.out.println("  " + c));
            System.out.println("  mais curto: " + algoritmo.caminhoMaisCurto(demanda, pesquisador));
            if (++mostrados == 3) break;
        }
    }
}