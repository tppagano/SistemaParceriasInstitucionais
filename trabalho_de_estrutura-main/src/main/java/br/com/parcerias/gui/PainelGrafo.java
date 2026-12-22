package br.com.parcerias.gui;

import br.com.parcerias.grafo.GrafoParcerias;
import br.com.parcerias.grafo.Relacionamento;
import br.com.parcerias.grafo.Vertice;
import com.mxgraph.model.mxGraphModel;
import com.mxgraph.swing.mxGraphComponent;
import com.mxgraph.view.mxGraph;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * Desenha o grafo com JGraphX dentro de um painel Swing.
 * Mostra só o subgrafo em volta da entidade escolhida (vizinhos até
 * 2 níveis), senão os 134 vértices de uma vez viram bagunça.
 */
public class PainelGrafo extends JPanel {

    private static final int NIVEIS = 1;

    // Cor de fundo por tipo de entidade (nome simples da classe).
    private static final Map<String, String> COR_POR_TIPO = Map.of(
            "Empresa", "#4a90d9",
            "Pesquisador", "#a8d88a",
            "Laboratorio", "#9b7ed9",
            "DemandaTecnologica", "#f5a623",
            "Competencia", "#f28bb4",
            "AreaConhecimento", "#f2d13d",
            "Tecnologia", "#4fc3b8");

    private final mxGraph graph = new mxGraph();
    private final mxGraphComponent componente = new mxGraphComponent(graph);
    private final Map<Vertice, Object> celulaPorVertice = new HashMap<>();
    private final Map<Vertice, String> estiloPorVertice = new HashMap<>();
    private Vertice destacado;
    private final Set<Vertice> visitados = new HashSet<>();
    private GrafoParcerias ultimoGrafo;
    private Vertice ultimaOrigem;
    private Set<Vertice> ultimoIncluir = Set.of();
    private Timer redesenho;
    private boolean porRedimensionamento;

    public PainelGrafo() {
        super(new BorderLayout());
        graph.setCellsEditable(false);
        graph.setCellsMovable(true);
        graph.setCellsResizable(false);
        graph.setConnectableEdges(false);
        componente.getViewport().setBackground(Color.WHITE);

        JLabel cabecalho = new JLabel("Grafo de Parcerias");
        cabecalho.setFont(cabecalho.getFont().deriveFont(Font.PLAIN, 15f));
        cabecalho.setOpaque(true);
        cabecalho.setBackground(new Color(0xee, 0xee, 0xee));
        cabecalho.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0,
                        new Color(0xbb, 0xbb, 0xbb)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        add(cabecalho, BorderLayout.NORTH);

        add(componente, BorderLayout.CENTER);
        add(legenda(), BorderLayout.SOUTH);
        setBorder(BorderFactory.createLineBorder(new Color(0xbb, 0xbb, 0xbb)));

        // Ao maximizar/redimensionar, redistribui os vértices pela
        // área nova em vez de deixar o grafo apertado num canto.
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                if (ultimoGrafo == null) {
                    return;
                }
                if (redesenho != null) {
                    redesenho.stop();
                }
                redesenho = new Timer(250, ev -> {
                    porRedimensionamento = true;
                    mostrar(ultimoGrafo, ultimaOrigem, ultimoIncluir);
                });
                redesenho.setRepeats(false);
                redesenho.start();
            }
        });
    }

    /**
     * Faixa de legenda embaixo do grafo, alinhada à direita.
     * Fica fora da área do desenho, então nunca é tapada pelo
     * fundo branco nem cobre vértice nenhum.
     */
    private JPanel legenda() {
        JPanel legenda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 6));
        legenda.setBackground(new Color(0xf7, 0xf7, 0xf7));
        legenda.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0,
                new Color(0xbb, 0xbb, 0xbb)));
        JLabel titulo = new JLabel("Legenda:");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 12f));
        legenda.add(titulo);
        String[][] itens = {
                {"#4a90d9", "Empresa"},
                {"#a8d88a", "Pesquisador"},
                {"#9b7ed9", "Laboratório"},
                {"#f5a623", "Demanda"},
                {"#f28bb4", "Competência"},
                {"#f2d13d", "Área de Conhecimento"},
                {"#4fc3b8", "Tecnologia"}};
        for (String[] item : itens) {
            JLabel linha = new JLabel("<html><font color='" + item[0]
                    + "'>●</font> " + item[1] + "</html>");
            linha.setFont(linha.getFont().deriveFont(12f));
            legenda.add(linha);
        }
        return legenda;
    }

    /**
     * (Re)desenha o subgrafo em volta de {@code origem}.
     * {@code incluir} garante que todos os vértices dos passos da
     * animação apareçam, mesmo se estiverem além dos 2 níveis.
     */
    public void mostrar(GrafoParcerias grafo, Vertice origem, Set<Vertice> incluir) {
        ultimoGrafo = grafo;
        ultimaOrigem = origem;
        ultimoIncluir = incluir;
        Map<Vertice, Integer> nivel = subgrafo(grafo, origem);
        Set<Vertice> visiveis = new HashSet<>(nivel.keySet());
        visiveis.addAll(incluir);

        // Preserva os destaques se for só um redesenho por
        // redimensionamento da janela.
        Vertice destacadoAnterior = porRedimensionamento ? destacado : null;
        Set<Vertice> visitadosAnteriores = porRedimensionamento
                ? new HashSet<>(visitados) : Set.of();
        porRedimensionamento = false;
        celulaPorVertice.clear();
        estiloPorVertice.clear();
        visitados.clear();
        destacado = null;

        Object pai = graph.getDefaultParent();
        graph.getModel().beginUpdate();
        try {
            graph.removeCells(graph.getChildCells(pai, true, true));
            // Distribuição em espiral (ângulo áureo) preenchendo a
            // área do grafo: a origem fica no centro, os vizinhos
            // perto dela e os demais se espalham com espaçamento
            // parecido entre si, em vez de todos enfileirados num
            // anel com o meio vazio e os nomes se sobrepondo.
            List<Vertice> ordenados = new ArrayList<>(visiveis);
            ordenados.sort(Comparator
                    .comparingInt((Vertice v) -> nivel.getOrDefault(v, 3))
                    .thenComparing(Vertice::getTipo)
                    .thenComparing(v -> v.getEntidade().getNome()));
            int total = ordenados.size();
            int diametro = total > 70 ? 28 : total > 35 ? 34 : 42;
            int fonte = total > 70 ? 9 : 11;
            double largura = Math.max(820, componente.getWidth());
            double altura = Math.max(600, componente.getHeight());
            // Centro um pouco pra esquerda/cima, pra legenda do
            // canto inferior direito não ficar em cima dos vértices.
            double centroX = largura / 2 - 70;
            double centroY = altura / 2 - 40;
            double raioX = largura / 2 - 110;
            double raioY = altura / 2 - 80;
            for (int i = 0; i < total; i++) {
                Vertice v = ordenados.get(i);
                double angulo = i * 2.399963; // ângulo áureo
                double fracao = i == 0 ? 0
                        : Math.sqrt((i + 0.5) / total);
                double x = centroX + raioX * fracao * Math.cos(angulo)
                        - diametro / 2.0;
                double y = centroY + raioY * fracao * Math.sin(angulo)
                        - diametro / 2.0;
                // Nome ao lado do círculo, virado pra dentro da janela
                // nos vértices da metade direita pra não cortar o texto.
                boolean direita = x + diametro / 2.0 > centroX + 60;
                String estilo = "shape=ellipse;fillColor="
                        + COR_POR_TIPO.getOrDefault(v.getTipo(), "#cccccc")
                        + ";strokeColor=#555555;fontSize=" + fonte
                        + ";fontColor=#222222;labelBackgroundColor=#ffffff"
                        + ";verticalLabelPosition=middle"
                        + (direita
                                ? ";labelPosition=left;align=right;spacingRight=4"
                                : ";labelPosition=right;align=left;spacingLeft=4");
                String nome = v.getEntidade().getNome();
                if (nome.length() > 22) {
                    nome = nome.substring(0, 21) + "…";
                }
                Object celula = graph.insertVertex(pai, v.getId(),
                        nome, x, y, diametro, diametro, estilo);
                celulaPorVertice.put(v, celula);
                estiloPorVertice.put(v, estilo);
            }
            for (Relacionamento r : grafo.obterArestas()) {
                Object de = celulaPorVertice.get(r.getOrigem());
                Object para = celulaPorVertice.get(r.getDestino());
                if (de != null && para != null) {
                    graph.insertEdge(pai, null, "", de, para,
                            "strokeColor=#d3d3d3;endArrow=classic;endSize=6");
                }
            }
        } finally {
            graph.getModel().endUpdate();
        }
        mxGraphModel modelo = (mxGraphModel) graph.getModel();
        for (Vertice v : visitadosAnteriores) {
            if (celulaPorVertice.containsKey(v)) {
                visitados.add(v);
                modelo.setStyle(celulaPorVertice.get(v),
                        estiloPorVertice.get(v)
                                + ";strokeColor=#1a9e1a;strokeWidth=3");
            }
        }
        if (destacadoAnterior != null
                && celulaPorVertice.containsKey(destacadoAnterior)) {
            destacado = destacadoAnterior;
            modelo.setStyle(celulaPorVertice.get(destacadoAnterior),
                    estiloPorVertice.get(destacadoAnterior)
                            + ";strokeColor=#d40000;strokeWidth=4;fontStyle=1");
        }
        SwingUtilities.invokeLater(() -> {
            componente.getHorizontalScrollBar().setValue(0);
            componente.getVerticalScrollBar().setValue(0);
        });
    }

    /**
     * Destaca o vértice do passo atual com borda vermelha grossa.
     * Os vértices dos passos anteriores ficam com borda verde grossa,
     * pra dar pra ver por onde o algoritmo já passou. Os demais
     * mantêm a cor clarinha do tipo.
     */
    public void destacar(Vertice vertice) {
        mxGraphModel modelo = (mxGraphModel) graph.getModel();
        if (destacado != null && !destacado.equals(vertice)) {
            visitados.add(destacado);
            if (celulaPorVertice.containsKey(destacado)) {
                modelo.setStyle(celulaPorVertice.get(destacado),
                        estiloPorVertice.get(destacado)
                                + ";strokeColor=#1a9e1a;strokeWidth=3");
            }
        }
        Object celula = celulaPorVertice.get(vertice);
        if (celula != null) {
            modelo.setStyle(celula, estiloPorVertice.get(vertice)
                    + ";strokeColor=#d40000;strokeWidth=4;fontStyle=1");
        }
        destacado = vertice;
    }

    /**
     * Remove os destaques vermelho/verde sem redesenhar o grafo:
     * os vértices e as posições continuam exatamente os mesmos.
     * Usado ao trocar de algoritmo, porque o grafo é a estrutura
     * de dados (fixa) e só a ordem de visitação muda.
     */
    public void limparDestaques() {
        mxGraphModel modelo = (mxGraphModel) graph.getModel();
        celulaPorVertice.forEach((vertice, celula) ->
                modelo.setStyle(celula, estiloPorVertice.get(vertice)));
        visitados.clear();
        destacado = null;
    }

    /**
     * Vértices alcançáveis a partir da origem em até {@link #NIVEIS}
     * passos, com o nível (distância) de cada um.
     */
    private Map<Vertice, Integer> subgrafo(GrafoParcerias grafo, Vertice origem) {
        Queue<Vertice> fila = new ArrayDeque<>();
        Map<Vertice, Integer> nivel = new HashMap<>();
        fila.add(origem);
        nivel.put(origem, 0);
        while (!fila.isEmpty()) {
            Vertice atual = fila.poll();
            if (nivel.get(atual) >= NIVEIS) {
                continue;
            }
            for (Relacionamento r : grafo.obterRelacionamentosConectados(atual)) {
                Vertice vizinho = r.getOrigem().equals(atual)
                        ? r.getDestino() : r.getOrigem();
                if (!nivel.containsKey(vizinho)) {
                    nivel.put(vizinho, nivel.get(atual) + 1);
                    fila.add(vizinho);
                }
            }
        }
        return nivel;
    }
}