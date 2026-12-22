package br.com.parcerias.gui;

import br.com.parcerias.algoritmo.BuscaLargura;
import br.com.parcerias.algoritmo.BuscaProfundidade;
import br.com.parcerias.algoritmo.Caminho;
import br.com.parcerias.algoritmo.CaminhosEntreEntidades;
import br.com.parcerias.algoritmo.ResultadoPercurso;
import br.com.parcerias.grafo.GrafoParcerias;
import br.com.parcerias.grafo.Vertice;

import java.util.ArrayList;
import java.util.List;

/**
 * Traduz o resultado dos algoritmos que já existem na main para a
 * lista de passos que a janela anima. Nenhum algoritmo é reimplementado.
 */
public final class AlgoritmosVisuais {

    /**
     * Máximo de passos exibidos na tela em BFS/DFS. O algoritmo continua
     * visitando o grafo inteiro; só a animação mostra os primeiros passos,
     * para o desenho não virar um emaranhado.
     */
    private static final int LIMITE_PASSOS = 25;

    private AlgoritmosVisuais() {
    }

    public static List<PassoVisual> bfs(GrafoParcerias grafo, Vertice origem) {
        return percurso(grafo,
                new BuscaLargura().executarDetalhado(grafo, origem.getEntidade()));
    }

    public static List<PassoVisual> dfs(GrafoParcerias grafo, Vertice origem) {
        return percurso(grafo,
                new BuscaProfundidade().executarDetalhado(grafo, origem.getEntidade()));
    }

    public static List<PassoVisual> caminho(GrafoParcerias grafo,
                                             Vertice origem, Vertice destino) {
        Caminho caminho = new CaminhosEntreEntidades(grafo)
                .caminhoMaisCurto(origem.getEntidade(), destino.getEntidade());
        List<PassoVisual> passos = new ArrayList<>();
        if (caminho == null || caminho.getVertices().isEmpty()) {
            passos.add(new PassoVisual(origem,
                    "Nenhum caminho encontrado entre as duas entidades."));
            return passos;
        }
        int total = caminho.getVertices().size();
        for (int i = 0; i < total; i++) {
            Vertice v = caminho.getVertices().get(i);
            passos.add(new PassoVisual(v, "Passo " + (i + 1) + " de " + total
                    + ": " + v.getEntidade().getNome()));
        }
        return passos;
    }

    private static List<PassoVisual> percurso(GrafoParcerias grafo,
                                              List<ResultadoPercurso> resultado) {
        List<PassoVisual> passos = new ArrayList<>();
        int mostrar = Math.min(resultado.size(), LIMITE_PASSOS);
        for (int i = 0; i < mostrar; i++) {
            ResultadoPercurso r = resultado.get(i);
            Vertice v = grafo.obterVertice(r.getEntidade());
            if (v != null) {
                passos.add(new PassoVisual(v, "Passo " + (i + 1) + " de "
                        + mostrar + " (o algoritmo visita " + resultado.size()
                        + " no total): visitando "
                        + r.getEntidade().getNome()
                        + " (nível " + r.getProfundidade() + ")"));
            }
        }
        return passos;
    }
}