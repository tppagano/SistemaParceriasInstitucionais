package br.com.parcerias.gui;

import br.com.parcerias.algoritmo.RecomendadorParcerias;
import br.com.parcerias.algoritmo.ResultadoPageRank;
import br.com.parcerias.gerador.GeradorDadosSinteticos;
import br.com.parcerias.grafo.GrafoParcerias;
import br.com.parcerias.grafo.TipoRelacionamento;
import br.com.parcerias.grafo.Vertice;
import br.com.parcerias.modelo.AreaConhecimento;
import br.com.parcerias.modelo.Competencia;
import br.com.parcerias.modelo.DemandaTecnologica;
import br.com.parcerias.modelo.Empresa;
import br.com.parcerias.modelo.Entidade;
import br.com.parcerias.modelo.Laboratorio;
import br.com.parcerias.modelo.Pesquisador;
import br.com.parcerias.modelo.Tecnologia;
import br.com.parcerias.repositorio.BaseDados;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Janela principal da interface simples (Swing).
 * Controles à esquerda, grafo no centro, passo atual embaixo.
 * Ao abrir, já gera os dados sintéticos com semente fixa.
 * O Main de console continua existindo, sem alteração.
 */
public class MainGui extends JFrame {

    private static final long SEMENTE = 42L;

    private final GrafoParcerias grafo;
    private final PainelGrafo painelGrafo = new PainelGrafo();
    private final JComboBox<String> comboAlgoritmo =
            new JComboBox<>(new String[]{"BFS", "DFS", "Caminhos"});
    private final JComboBox<Vertice> comboOrigem = new JComboBox<>();
    private final JComboBox<Vertice> comboDestino = new JComboBox<>();
    private final JButton botaoExecutar = new JButton("Executar");
    private final JLabel rotuloPasso = new JLabel("Escolha e clique em Executar.");
    private Timer timer;
    private List<ResultadoPageRank> ultimasRecomendacoes = List.of();
    private Vertice ultimaDemanda;
    private boolean ultimoCaminhos;

    public MainGui() {
        super("Sistema de Parcerias — grafo");
        BaseDados base = GeradorDadosSinteticos.gerarPadrao(SEMENTE);
        this.grafo = base.montarGrafo();

        List<Vertice> vertices = new ArrayList<>(grafo.obterVertices());
        vertices.sort(Comparator.comparing(Vertice::getTipo)
                .thenComparing(v -> v.getEntidade().getNome()));
        vertices.forEach(v -> {
            comboOrigem.addItem(v);
            comboDestino.addItem(v);
        });
        if (vertices.size() > 1) {
            comboDestino.setSelectedIndex(1);
        }

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(0xe6, 0xe6, 0xe6));
        add(controles(), BorderLayout.WEST);
        add(painelGrafo, BorderLayout.CENTER);
        rotuloPasso.setOpaque(true);
        rotuloPasso.setBackground(new Color(0xff, 0xf3, 0xcd));
        rotuloPasso.setFont(rotuloPasso.getFont().deriveFont(14f));
        rotuloPasso.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xbb, 0xbb, 0xbb)),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        add(rotuloPasso, BorderLayout.SOUTH);

        // Trocar partida/destino redesenha o grafo na hora.
        // Trocar só o algoritmo NÃO redesenha: o grafo é a
        // estrutura de dados, fixa; o que muda é a ordem de
        // visitação quando executar (ver trocarAlgoritmo).
        comboAlgoritmo.addActionListener(e -> trocarAlgoritmo());
        comboOrigem.addActionListener(e -> atualizarGrafo());
        comboDestino.addActionListener(e -> atualizarGrafo());
        botaoExecutar.addActionListener(e -> executar());
        atualizarDestino();
        atualizarGrafo();
        setSize(1150, 720);
        setLocationRelativeTo(null);
    }

    private JPanel controles() {
        JPanel painel = new JPanel();
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        painel.setBackground(new Color(0xf2, 0xf2, 0xf2));
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 0),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(0xbb, 0xbb, 0xbb)),
                        BorderFactory.createEmptyBorder(18, 16, 18, 16))));
        painel.setPreferredSize(new Dimension(300, 0));
        // Altura fixa nas caixinhas, senão o BoxLayout estica tudo
        // pra preencher a janela inteira.
        Dimension caixa = new Dimension(Integer.MAX_VALUE, 32);
        comboAlgoritmo.setMaximumSize(caixa);
        comboOrigem.setMaximumSize(caixa);
        comboDestino.setMaximumSize(caixa);
        // Mesmo alinhamento pra tudo, senão o BoxLayout joga os
        // rótulos pra direita e corta o texto deles.
        comboAlgoritmo.setAlignmentX(LEFT_ALIGNMENT);
        comboOrigem.setAlignmentX(LEFT_ALIGNMENT);
        comboDestino.setAlignmentX(LEFT_ALIGNMENT);
        botaoExecutar.setAlignmentX(LEFT_ALIGNMENT);
        botaoExecutar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        botaoExecutar.setBackground(new Color(0x0b, 0x6f, 0xc4));
        botaoExecutar.setForeground(Color.WHITE);
        botaoExecutar.setFont(botaoExecutar.getFont().deriveFont(Font.BOLD, 15f));
        botaoExecutar.setOpaque(true);
        botaoExecutar.setBorderPainted(false);
        botaoExecutar.setFocusPainted(false);
        painel.add(rotulo("Algoritmo"));
        painel.add(comboAlgoritmo);
        painel.add(Box.createVerticalStrut(14));
        painel.add(rotulo("Entidade de partida"));
        painel.add(comboOrigem);
        painel.add(Box.createVerticalStrut(14));
        painel.add(rotulo("Destino (só Caminhos)"));
        painel.add(comboDestino);
        painel.add(Box.createVerticalStrut(18));
        painel.add(botaoExecutar);
        painel.add(Box.createVerticalStrut(22));
        painel.add(rotulo("Produto"));
        painel.add(Box.createVerticalStrut(6));
        painel.add(botaoSecundario("Cadastrar entidade", this::abrirCadastro));
        painel.add(Box.createVerticalStrut(8));
        painel.add(botaoSecundario("Recomendar parceiros", this::abrirRecomendacoes));
        painel.add(Box.createVerticalStrut(8));
        painel.add(botaoSecundario("Gerar relatório", this::gerarRelatorio));
        painel.add(Box.createVerticalGlue());
        return painel;
    }

    private JLabel rotulo(String texto) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setAlignmentX(LEFT_ALIGNMENT);
        rotulo.setFont(rotulo.getFont().deriveFont(Font.BOLD, 14f));
        return rotulo;
    }

    private void atualizarDestino() {
        comboDestino.setEnabled("Caminhos".equals(comboAlgoritmo.getSelectedItem()));
    }

    /**
     * Troca de algoritmo sem mudar o grafo desenhado: limpa os
     * destaques da execução anterior, destaca a partida e avisa
     * na faixa de baixo o que vai mudar ao executar. Só redesenha
     * ao entrar/sair do Caminhos, porque aí o destino precisa
     * entrar (ou sair) da visualização — os dados não mudam.
     */
    private void trocarAlgoritmo() {
        atualizarDestino();
        if (timer != null) {
            timer.stop();
        }
        botaoExecutar.setEnabled(true);
        String algoritmo = (String) comboAlgoritmo.getSelectedItem();
        boolean caminhos = "Caminhos".equals(algoritmo);
        if (caminhos != ultimoCaminhos) {
            ultimoCaminhos = caminhos;
            atualizarGrafo();
        } else {
            painelGrafo.limparDestaques();
            Vertice origem = (Vertice) comboOrigem.getSelectedItem();
            if (origem != null) {
                painelGrafo.destacar(origem);
            }
        }
        rotuloPasso.setText(switch (algoritmo) {
            case "DFS" -> "DFS: mesmo grafo, muda a ordem de visitação "
                    + "(mergulha fundo por um caminho). Clique em Executar.";
            case "Caminhos" -> "Caminhos: mesmo grafo, destino em verde. "
                    + "Clique em Executar pra ver a rota mais curta.";
            default -> "BFS: mesmo grafo, muda a ordem de visitação "
                    + "(nível por nível). Clique em Executar.";
        });
    }

    /**
     * Redesenha o grafo conforme as opções escolhidas: subgrafo em
     * volta da entidade de partida (destacada em vermelho) e, no
     * Caminhos, o destino incluído e destacado em verde.
     */
    private void atualizarGrafo() {
        Vertice origem = (Vertice) comboOrigem.getSelectedItem();
        if (origem == null) {
            return;
        }
        if (timer != null) {
            timer.stop();
        }
        botaoExecutar.setEnabled(true);
        boolean caminhos = "Caminhos".equals(comboAlgoritmo.getSelectedItem());
        Vertice destino = (Vertice) comboDestino.getSelectedItem();
        Set<Vertice> incluir = caminhos && destino != null
                ? Set.of(destino) : Set.of();
        painelGrafo.mostrar(grafo, origem, incluir);
        if (caminhos && destino != null && !destino.equals(origem)) {
            painelGrafo.destacar(destino);
        }
        painelGrafo.destacar(origem);
        rotuloPasso.setText("Escolha e clique em Executar.");
    }

    private void executar() {
        Vertice origem = (Vertice) comboOrigem.getSelectedItem();
        Vertice destino = (Vertice) comboDestino.getSelectedItem();
        if (origem == null) {
            return;
        }
        String algoritmo = (String) comboAlgoritmo.getSelectedItem();
        List<PassoVisual> passos = switch (algoritmo) {
            case "DFS" -> AlgoritmosVisuais.dfs(grafo, origem);
            case "Caminhos" -> AlgoritmosVisuais.caminho(grafo, origem, destino);
            default -> AlgoritmosVisuais.bfs(grafo, origem);
        };
        if (passos.isEmpty()) {
            rotuloPasso.setText("Nada para mostrar a partir dessa entidade.");
            return;
        }

        Set<Vertice> dosPassos = new HashSet<>();
        passos.forEach(p -> dosPassos.add(p.vertice()));
        painelGrafo.mostrar(grafo, origem, dosPassos);

        if (timer != null) {
            timer.stop();
        }
        botaoExecutar.setEnabled(false);
        int[] indice = {0};
        timer = new Timer(500, e -> {
            PassoVisual passo = passos.get(indice[0]++);
            painelGrafo.destacar(passo.vertice());
            rotuloPasso.setText(passo.texto());
            if (indice[0] >= passos.size()) {
                timer.stop();
                botaoExecutar.setEnabled(true);
            }
        });
        timer.setInitialDelay(0);
        timer.start();
    }

    private JButton botaoSecundario(String texto, Runnable acao) {
        JButton botao = new JButton(texto);
        botao.setAlignmentX(LEFT_ALIGNMENT);
        botao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        botao.setBackground(Color.WHITE);
        botao.setForeground(new Color(0x0b, 0x6f, 0xc4));
        botao.setFont(botao.getFont().deriveFont(Font.BOLD, 13f));
        botao.setBorder(BorderFactory.createLineBorder(
                new Color(0x0b, 0x6f, 0xc4)));
        botao.setFocusPainted(false);
        botao.addActionListener(e -> acao.run());
        return botao;
    }

    /**
     * Cadastro simples: cria a entidade, adiciona como vértice do
     * grafo e, se escolhido, liga a uma entidade existente.
     * Cobre empresas, demandas, pesquisadores, competências,
     * laboratórios, áreas e tecnologias (os tipos do modelo).
     */
    private void abrirCadastro() {
        JComboBox<String> comboTipo = new JComboBox<>(new String[]{
                "Empresa", "Demanda Tecnológica", "Pesquisador",
                "Competência", "Laboratório", "Área de Conhecimento",
                "Tecnologia"});
        JTextField campoNome = new JTextField();
        JTextField campoDetalhe = new JTextField();
        JComboBox<Vertice> comboLigar = new JComboBox<>();
        grafo.obterVertices().forEach(comboLigar::addItem);

        JPanel formulario = new JPanel(new GridLayout(0, 1, 4, 4));
        formulario.add(new JLabel("Tipo:"));
        formulario.add(comboTipo);
        formulario.add(new JLabel("Nome:"));
        formulario.add(campoNome);
        formulario.add(new JLabel("Detalhe (setor, descrição, instituição...):"));
        formulario.add(campoDetalhe);
        formulario.add(new JLabel("Ligar a (opcional):"));
        formulario.add(comboLigar);

        int opcao = JOptionPane.showConfirmDialog(this, formulario,
                "Cadastrar entidade", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (opcao != JOptionPane.OK_OPTION) {
            return;
        }
        String nome = campoNome.getText().trim();
        if (nome.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe o nome.");
            return;
        }
        String detalhe = campoDetalhe.getText().trim();
        Entidade nova = switch ((String) comboTipo.getSelectedItem()) {
            case "Empresa" -> new Empresa(nome, detalhe, "Não informado");
            case "Demanda Tecnológica" -> new DemandaTecnologica(nome, detalhe);
            case "Pesquisador" -> new Pesquisador(nome, detalhe, "Não informado");
            case "Competência" -> new Competencia(nome,
                    detalhe.isEmpty() ? "Não informado" : detalhe);
            case "Laboratório" -> new Laboratorio(nome, detalhe);
            case "Área de Conhecimento" -> new AreaConhecimento(
                    detalhe.isEmpty() ? "GERAL" : detalhe, nome);
            default -> new Tecnologia(nome, detalhe);
        };
        Vertice vertice = grafo.adicionarVertice(nova);
        Vertice ligar = (Vertice) comboLigar.getSelectedItem();
        if (ligar != null) {
            try {
                grafo.adicionarRelacionamento(nova, ligar.getEntidade(),
                        TipoRelacionamento.OUTRO, 1.0);
            } catch (IllegalArgumentException ex) {
                // Ligação já existente: cadastro segue sem duplicar.
            }
        }
        comboOrigem.addItem(vertice);
        comboDestino.addItem(vertice);
        comboOrigem.setSelectedItem(vertice);
        atualizarGrafo();
        rotuloPasso.setText("Cadastrado no grafo: " + vertice);
    }

    /**
     * Recomendação de parceiros para uma demanda, usando o
     * RecomendadorParcerias (PageRank personalizado) que já existia.
     */
    private void abrirRecomendacoes() {
        JComboBox<Vertice> comboDemanda = new JComboBox<>();
        grafo.obterVertices().stream()
                .filter(v -> v.getEntidade() instanceof DemandaTecnologica)
                .forEach(comboDemanda::addItem);
        if (comboDemanda.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    "Nenhuma demanda tecnológica no grafo.");
            return;
        }
        Vertice origem = (Vertice) comboOrigem.getSelectedItem();
        if (origem != null
                && origem.getEntidade() instanceof DemandaTecnologica) {
            comboDemanda.setSelectedItem(origem);
        }
        JTextArea area = new JTextArea(14, 46);
        area.setEditable(false);
        JButton botao = new JButton("Recomendar");
        botao.addActionListener(e -> {
            Vertice demanda = (Vertice) comboDemanda.getSelectedItem();
            List<ResultadoPageRank> resultados =
                    new RecomendadorParcerias().recomendar(grafo, demanda);
            ultimasRecomendacoes = resultados;
            ultimaDemanda = demanda;
            StringBuilder texto = new StringBuilder(
                    "Parceiros recomendados para: "
                            + demanda.getEntidade().getNome() + "\n\n");
            if (resultados.isEmpty()) {
                texto.append("Nenhum parceiro alcançável a partir da demanda.");
            }
            int limite = Math.min(10, resultados.size());
            for (int i = 0; i < limite; i++) {
                ResultadoPageRank r = resultados.get(i);
                texto.append(i + 1).append(". ")
                        .append(r.getEntidade().getClass().getSimpleName())
                        .append(": ").append(r.getEntidade().getNome())
                        .append("  (pontuação ")
                        .append(String.format("%.4f", r.getPontuacao()))
                        .append(")\n");
            }
            area.setText(texto.toString());
            area.setCaretPosition(0);
        });

        JPanel painel = new JPanel(new BorderLayout(6, 6));
        JPanel topo = new JPanel(new BorderLayout(6, 6));
        topo.add(new JLabel("Demanda:"), BorderLayout.WEST);
        topo.add(comboDemanda, BorderLayout.CENTER);
        topo.add(botao, BorderLayout.EAST);
        painel.add(topo, BorderLayout.NORTH);
        painel.add(new JScrollPane(area), BorderLayout.CENTER);

        JDialog dialogo = new JDialog(this, "Recomendar parceiros", true);
        dialogo.setContentPane(painel);
        dialogo.pack();
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    /** Gera um relatório de oportunidades em arquivo de texto. */
    private void gerarRelatorio() {
        JFileChooser seletor = new JFileChooser();
        seletor.setSelectedFile(new File("relatorio-oportunidades.txt"));
        if (seletor.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Map<String, Integer> porTipo = new LinkedHashMap<>();
        grafo.obterVertices().forEach(v ->
                porTipo.merge(v.getTipo(), 1, Integer::sum));
        List<Vertice> maisConectados = new ArrayList<>(grafo.obterVertices());
        maisConectados.sort((a, b) -> Integer.compare(b.getGrau(), a.getGrau()));

        StringBuilder texto = new StringBuilder();
        texto.append("Relatório de oportunidades de parceria\n");
        texto.append("Gerado em ").append(LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n\n");
        texto.append("Grafo: ").append(grafo.quantidadeVertices())
                .append(" vértices, ").append(grafo.quantidadeArestas())
                .append(" relacionamentos\n");
        porTipo.forEach((tipo, qtd) ->
                texto.append("- ").append(tipo).append(": ").append(qtd).append("\n"));
        texto.append("\nEntidades mais conectadas:\n");
        maisConectados.stream().limit(10).forEach(v -> texto.append("- ")
                .append(v).append(" (grau ").append(v.getGrau()).append(")\n"));
        if (ultimaDemanda != null && !ultimasRecomendacoes.isEmpty()) {
            texto.append("\nParceiros recomendados para ")
                    .append(ultimaDemanda.getEntidade().getNome()).append(":\n");
            ultimasRecomendacoes.stream().limit(10).forEach(r -> texto
                    .append("- ").append(r.getEntidade().getClass().getSimpleName())
                    .append(": ").append(r.getEntidade().getNome())
                    .append(" (pontuação ")
                    .append(String.format("%.4f", r.getPontuacao())).append(")\n"));
        }
        try {
            Files.writeString(seletor.getSelectedFile().toPath(),
                    texto.toString(), StandardCharsets.UTF_8);
            rotuloPasso.setText("Relatório gerado: "
                    + seletor.getSelectedFile().getName());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível gerar o relatório: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainGui().setVisible(true));
    }
}
