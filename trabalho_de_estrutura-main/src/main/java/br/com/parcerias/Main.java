package br.com.parcerias;


import br.com.parcerias.algoritmo.BuscaLargura;
import br.com.parcerias.algoritmo.BuscaLarguraPonderada;
import br.com.parcerias.algoritmo.BuscaPalavraChave;
import br.com.parcerias.algoritmo.BuscaProfundidade;
import br.com.parcerias.algoritmo.BuscaProfundidadePonderada;
import br.com.parcerias.algoritmo.Caminho;
import br.com.parcerias.algoritmo.CaminhosEntreEntidades;
import br.com.parcerias.algoritmo.DeteccaoComunidades;
import br.com.parcerias.algoritmo.ResultadoBusca;
import br.com.parcerias.algoritmo.ResultadoPercurso;
import br.com.parcerias.algoritmo.ResultadoSimilaridade;
import br.com.parcerias.algoritmo.RecomendadorParcerias;
import br.com.parcerias.algoritmo.ResultadoPageRank;
import br.com.parcerias.algoritmo.SimilaridadeJaccard;
import br.com.parcerias.grafo.GrafoParcerias;
import br.com.parcerias.grafo.Relacionamento;
import br.com.parcerias.grafo.TipoRelacionamento;
import br.com.parcerias.grafo.Vertice;
import br.com.parcerias.gerador.GeradorDadosSinteticos;
import br.com.parcerias.modelo.AreaConhecimento;
import br.com.parcerias.modelo.Competencia;
import br.com.parcerias.modelo.DemandaTecnologica;
import br.com.parcerias.modelo.Empresa;
import br.com.parcerias.modelo.Entidade;
import br.com.parcerias.modelo.Laboratorio;
import br.com.parcerias.modelo.Pesquisador;
import br.com.parcerias.modelo.Tecnologia;
import br.com.parcerias.repositorio.BaseDados;
import br.com.parcerias.repositorio.PersistenciaCsv;
import br.com.parcerias.visualizacao.VisualizadorGrafo;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/** Menu interativo com buscas, operações dinâmicas, persistência, similaridade e análise do grafo. */
public class Main {
    private static final Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
    /** Grafo atualmente manipulado pelo menu; usado pela ação PageRank sem parâmetros. */
    private static GrafoParcerias grafoAtual;

    public static void main(String[] args) {
        // Padroniza a entrada e a saída do programa em UTF-8 para aceitar acentos.
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));

        GrafoParcerias grafo = criarGrafoExemplo();
        executarMenu(grafo);
    }

    /** Cria o cenário de exemplo; os algoritmos trabalham sobre esse mesmo grafo. */
    private static GrafoParcerias criarGrafoExemplo() {
        Empresa empresa = new Empresa("Empresa Tech", "Inspeção industrial", "Médio porte");
        DemandaTecnologica demanda = new DemandaTecnologica(
                "Sistema de Inspeção Industrial",
                "Desenvolvimento de sistema de inspeção utilizando visão computacional");
        demanda.adicionarPalavraChave("visão computacional");
        demanda.adicionarPalavraChave("inteligência artificial");
        demanda.adicionarPalavraChave("processamento de imagens");
        empresa.cadastrarDemanda(demanda);

        AreaConhecimento area = new AreaConhecimento("AC001", "Ciência da Computação");
        Competencia competencia = new Competencia("Visão Computacional", "Avançado");
        competencia.setAreaConhecimento(area);

        Pesquisador pesquisador = new Pesquisador(
                "João Silva", "UFRB", "Visão computacional e inteligência artificial");
        pesquisador.adicionarCompetencia("Visão computacional");
        pesquisador.adicionarCompetencia("Processamento de imagens");

        Laboratorio laboratorio = new Laboratorio("Laboratório de IA", "UFRB");
        laboratorio.adicionarInfraestrutura("Computadores para processamento de imagens");
        laboratorio.adicionarInfraestrutura("Câmeras para inspeção industrial");

        Pesquisador maria = new Pesquisador(
                "Maria Santos", "UFBA", "Processamento de imagens e visão computacional");
        maria.adicionarCompetencia("Visão computacional");
        maria.adicionarCompetencia("Processamento de imagens");

        Laboratorio laboratorioRobótica = new Laboratorio("Laboratório de Robótica", "UFBA");
        laboratorioRobótica.adicionarInfraestrutura("Visão computacional");
        laboratorioRobótica.adicionarInfraestrutura("Robôs industriais");

        GrafoParcerias grafo = new GrafoParcerias();
        grafo.adicionarRelacionamento(empresa, demanda, TipoRelacionamento.APRESENTA_DEMANDA, 1.00);
        grafo.adicionarRelacionamento(demanda, competencia, TipoRelacionamento.EXIGE_COMPETENCIA, 0.95);
        grafo.adicionarRelacionamento(competencia, pesquisador, TipoRelacionamento.RELACIONADA_A, 0.95);
        grafo.adicionarRelacionamento(competencia, maria, TipoRelacionamento.RELACIONADA_A, 0.92);
        grafo.adicionarRelacionamento(empresa, competencia, TipoRelacionamento.UTILIZA_TECNOLOGIA, 0.90);
        grafo.adicionarRelacionamento(competencia, area, TipoRelacionamento.ASSOCIADA_A_AREA, 0.90);
        grafo.adicionarRelacionamento(pesquisador, laboratorio, TipoRelacionamento.COLABORA_COM, 0.90);
        grafo.adicionarRelacionamento(maria, laboratorioRobótica, TipoRelacionamento.COLABORA_COM, 0.88);
        grafo.adicionarRelacionamento(laboratorio, competencia, TipoRelacionamento.POSSUI_INFRAESTRUTURA, 0.85);
        grafo.adicionarRelacionamento(laboratorioRobótica, competencia, TipoRelacionamento.POSSUI_INFRAESTRUTURA, 0.87);
        return grafo;
    }

    private static void executarMenu(GrafoParcerias grafo) {
        boolean executando = true;
        while (executando) {
            grafoAtual = grafo;
            exibirMenu();
            System.out.print("Escolha uma opção: ");
            String opcao = scanner.nextLine().trim();
            System.out.println();

            switch (opcao) {
                case "1" -> executarBfs(grafo);
                case "2" -> executarDfs(grafo);
                case "3" -> executarAmbas(grafo);
                case "4" -> executarBuscaPalavraChave(grafo);
                case "5" -> exibirGrafo(grafo);
                case "6" -> executarBfsPonderada(grafo);
                case "7" -> executarDfsPonderada(grafo);

                // Operações do grafo dinâmico
                case "8" -> adicionarVertice(grafo);
                case "9" -> removerVertice(grafo);
                case "10" -> adicionarRelacionamento(grafo);
                case "11" -> removerRelacionamento(grafo);
                case "12" -> atualizarPesoRelacionamento(grafo);

                // Geração, persistência e caminhos entre entidades
                case "13" -> grafo = gerarDadosSinteticos(grafo);
                case "14" -> salvarCadastros(grafo);
                case "15" -> grafo = carregarCadastros(grafo);
                case "16" -> executarBuscaCaminhos(grafo);
                case "17" -> executarSimilaridadeDetalhada(grafo);
                case "18" -> executarRankingSimilaridade(grafo);
                case "19" -> exportarVisualizacaoHtml(grafo);
                case "20" -> executarDeteccaoComunidades(grafo);
                case "21" -> executarRecomendacaoPageRank();
                case "22" -> br.com.parcerias.algoritmo.AvaliacaoPageRank.executar();
                case "0" -> {
                    executando = false;
                    System.out.println("Programa encerrado.");
                }
                default -> System.out.println("Opção inválida. Escolha uma das opções exibidas no menu.");
            }
            if (executando) {
                System.out.println("\nPressione ENTER para voltar ao menu...");
                scanner.nextLine();
            }
        }
    }

    private static void exibirMenu() {
        System.out.println("============================================");
        System.out.println("       SISTEMA DE BUSCA DE PARCERIAS");
        System.out.println("============================================");
        System.out.println("1 - Executar BFS (Busca em Largura)");
        System.out.println("2 - Executar DFS (Busca em Profundidade)");
        System.out.println("3 - Executar BFS e DFS juntos");
        System.out.println("4 - Buscar por palavra-chave");
        System.out.println("5 - Visualizar estrutura do grafo");
        System.out.println("6 - Executar BFS ponderada (maior peso primeiro por nível)");
        System.out.println("7 - Executar DFS ponderada (maior peso primeiro)");
        System.out.println("--------------------------------------------");
        System.out.println("       OPERAÇÕES DO GRAFO DINÂMICO");
        System.out.println("--------------------------------------------");
        System.out.println("8 - Adicionar vértice");
        System.out.println("9 - Remover vértice");
        System.out.println("10 - Adicionar relacionamento");
        System.out.println("11 - Remover relacionamento");
        System.out.println("12 - Atualizar peso de relacionamento");
        System.out.println("--------------------------------------------");
        System.out.println("       GERAÇÃO, PERSISTÊNCIA E CAMINHOS");
        System.out.println("--------------------------------------------");
        System.out.println("13 - Gerar dados sintéticos");
        System.out.println("14 - Salvar cadastros");
        System.out.println("15 - Carregar cadastros");
        System.out.println("16 - Buscar caminhos entre entidades");
        System.out.println("--------------------------------------------");
        System.out.println("       SIMILARIDADE E VISUALIZAÇÃO");
        System.out.println("--------------------------------------------");
        System.out.println("17 - Calcular similaridade de Jaccard entre dois vértices");
        System.out.println("18 - Buscar vértices mais similares (ranking de Jaccard)");
        System.out.println("19 - Exportar visualização interativa do grafo em HTML");
        System.out.println("20 - Detectar comunidades e oportunidades de parceria");
        System.out.println("--------------------------------------------");
        System.out.println("       RECOMENDAÇÃO E AVALIAÇÃO PAGERANK");
        System.out.println("--------------------------------------------");
        System.out.println("21 - Recomendar parceiros por PageRank personalizado");
        System.out.println("22 - Executar avaliação do PageRank personalizado");
        System.out.println("0 - Encerrar programa");
        System.out.println("============================================");
    }


    // ---------------------------------------------------------------------
    // Opções 8 a 16: cadastro dinâmico, persistência e caminhos entre vértices
    // ---------------------------------------------------------------------

    private static void adicionarVertice(GrafoParcerias grafo) {
        Entidade entidade = criarEntidade();
        if (entidade == null) return;

        if (grafo.obterVertice(entidade) != null) {
            System.out.println("Essa entidade já está cadastrada no grafo.");
            return;
        }
        grafo.adicionarVertice(entidade);
        System.out.println("Vértice adicionado: " + entidade.getNome()
                + " (" + entidade.getClass().getSimpleName() + ").");
    }

    private static Entidade criarEntidade() {
        System.out.println("Tipo de entidade:");
        System.out.println("1 - Área de conhecimento");
        System.out.println("2 - Tecnologia");
        System.out.println("3 - Competência");
        System.out.println("4 - Pesquisador");
        System.out.println("5 - Empresa");
        System.out.println("6 - Laboratório");
        System.out.println("7 - Demanda tecnológica");
        System.out.print("Escolha o tipo: ");

        String tipo = scanner.nextLine().trim();
        try {
            return switch (tipo) {
                case "1" -> new AreaConhecimento(
                        lerObrigatorio("Código da área: "),
                        lerObrigatorio("Nome da área: "));
                case "2" -> new Tecnologia(
                        lerObrigatorio("Nome da tecnologia: "),
                        lerObrigatorio("Categoria: "));
                case "3" -> new Competencia(
                        lerObrigatorio("Nome da competência: "),
                        lerObrigatorio("Nível de domínio: "));
                case "4" -> {
                    Pesquisador pesquisador = new Pesquisador(
                            lerObrigatorio("Nome: "),
                            lerObrigatorio("Instituição: "),
                            lerOpcional("Linha de pesquisa (opcional): "));
                    for (String competencia : lerLista(
                            "Competências do pesquisador (separadas por vírgula, opcional): ")) {
                        pesquisador.adicionarCompetencia(competencia);
                    }
                    yield pesquisador;
                }
                case "5" -> new Empresa(
                        lerObrigatorio("Nome: "),
                        lerObrigatorio("Setor de atuação: "),
                        lerObrigatorio("Porte: "));
                case "6" -> {
                    Laboratorio laboratorio = new Laboratorio(
                            lerObrigatorio("Nome: "),
                            lerObrigatorio("Instituição: "));
                    for (String recurso : lerLista(
                            "Infraestrutura (separada por vírgula, opcional): ")) {
                        laboratorio.adicionarInfraestrutura(recurso);
                    }
                    yield laboratorio;
                }
                case "7" -> {
                    DemandaTecnologica demanda = new DemandaTecnologica(
                            lerObrigatorio("Título da demanda: "),
                            lerObrigatorio("Descrição: "));
                    for (String palavra : lerLista(
                            "Palavras-chave (separadas por vírgula, opcional): ")) {
                        demanda.adicionarPalavraChave(palavra);
                    }
                    yield demanda;
                }
                default -> {
                    System.out.println("Tipo de entidade inválido.");
                    yield null;
                }
            };
        } catch (RuntimeException e) {
            System.out.println("Não foi possível cadastrar a entidade: " + e.getMessage());
            return null;
        }
    }

    private static String lerObrigatorio(String rotulo) {
        System.out.print(rotulo);
        String valor = scanner.nextLine().trim();
        if (valor.isBlank()) {
            throw new IllegalArgumentException("O campo não pode ficar vazio.");
        }
        return valor;
    }

    private static String lerOpcional(String rotulo) {
        System.out.print(rotulo);
        return scanner.nextLine().trim();
    }

    private static List<String> lerLista(String rotulo) {
        System.out.print(rotulo);
        String entrada = scanner.nextLine().trim();
        if (entrada.isBlank()) return List.of();
        return java.util.Arrays.stream(entrada.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .distinct()
                .toList();
    }

    private static void removerVertice(GrafoParcerias grafo) {
        Vertice vertice = escolherVerticePorNumero(grafo, "remover");
        if (vertice == null) return;

        String nome = vertice.getEntidade().getNome();
        int relacionamentos = grafo.obterRelacionamentosConectados(vertice).size();
        if (grafo.removerVertice(vertice)) {
            System.out.printf("Vértice '%s' removido com %d relacionamento(s) incidente(s).%n",
                    nome, relacionamentos);
        } else {
            System.out.println("Não foi possível remover o vértice selecionado.");
        }
    }

    private static void adicionarRelacionamento(GrafoParcerias grafo) {
        System.out.println("===== ADICIONAR RELACIONAMENTO =====");
        Vertice origem = escolherVerticePorNumero(grafo, "ser a origem");
        if (origem == null) return;
        Vertice destino = escolherVerticePorNumero(grafo, "ser o destino");
        if (destino == null) return;

        TipoRelacionamento tipo = escolherTipoRelacionamento();
        if (tipo == null) return;
        Double peso = lerPeso();
        if (peso == null) return;

        boolean duplicado = grafo.obterRelacionamentosEntre(origem, destino).stream()
                .anyMatch(r -> r.getTipo() == tipo);
        if (duplicado) {
            System.out.println("Já existe um relacionamento desse tipo entre esses vértices.");
            return;
        }

        try {
            grafo.adicionarRelacionamento(
                    origem.getEntidade(), destino.getEntidade(), tipo, peso);
            System.out.println("Relacionamento adicionado com sucesso.");
        } catch (IllegalArgumentException e) {
            System.out.println("Não foi possível adicionar o relacionamento: " + e.getMessage());
        }
    }

    private static TipoRelacionamento escolherTipoRelacionamento() {
        TipoRelacionamento[] tipos = TipoRelacionamento.values();
        System.out.println("Tipos de relacionamento disponíveis:");
        for (int i = 0; i < tipos.length; i++) {
            System.out.printf("%d - %s%n", i + 1, tipos[i]);
        }
        System.out.print("Escolha o tipo: ");
        try {
            int indice = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (indice >= 0 && indice < tipos.length) return tipos[indice];
        } catch (NumberFormatException ignored) {
            // Entrada inválida tratada abaixo.
        }
        System.out.println("Tipo de relacionamento inválido.");
        return null;
    }

    private static Double lerPeso() {
        System.out.print("Informe o peso (número finito >= 0): ");
        try {
            double peso = Double.parseDouble(scanner.nextLine().trim().replace(',', '.'));
            if (Double.isFinite(peso) && peso >= 0) return peso;
        } catch (NumberFormatException ignored) {
            // Entrada inválida tratada abaixo.
        }
        System.out.println("Peso inválido. Informe um número finito não negativo.");
        return null;
    }

    private static Relacionamento escolherRelacionamento(GrafoParcerias grafo) {
        List<Relacionamento> relacionamentos = grafo.obterArestas();
        if (relacionamentos.isEmpty()) {
            System.out.println("O grafo não possui relacionamentos.");
            return null;
        }

        System.out.println("Relacionamentos disponíveis:");
        for (int i = 0; i < relacionamentos.size(); i++) {
            System.out.printf("%d - %s%n", i + 1, relacionamentos.get(i));
        }
        System.out.print("Escolha o relacionamento: ");
        try {
            int indice = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (indice >= 0 && indice < relacionamentos.size()) {
                return relacionamentos.get(indice);
            }
        } catch (NumberFormatException ignored) {
            // Entrada inválida tratada abaixo.
        }
        System.out.println("Seleção inválida.");
        return null;
    }

    private static void removerRelacionamento(GrafoParcerias grafo) {
        Relacionamento relacionamento = escolherRelacionamento(grafo);
        if (relacionamento == null) return;
        if (grafo.removerRelacionamento(relacionamento)) {
            System.out.println("Relacionamento removido com sucesso.");
        } else {
            System.out.println("Não foi possível remover o relacionamento selecionado.");
        }
    }

    private static void atualizarPesoRelacionamento(GrafoParcerias grafo) {
        Relacionamento relacionamento = escolherRelacionamento(grafo);
        if (relacionamento == null) return;

        Double novoPeso = lerPeso();
        if (novoPeso == null) return;
        try {
            grafo.atualizarPeso(relacionamento, novoPeso);
            System.out.println("Peso do relacionamento atualizado com sucesso.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Não foi possível atualizar o peso: " + e.getMessage());
        }
    }

    private static GrafoParcerias gerarDadosSinteticos(GrafoParcerias atual) {
        System.out.println("===== GERAR DADOS SINTÉTICOS =====");
        int pesquisadores = lerInteiroOuPadrao("Quantidade de pesquisadores [30]: ", 30);
        int empresas = lerInteiroOuPadrao("Quantidade de empresas [12]: ", 12);
        int laboratorios = lerInteiroOuPadrao(
                "Quantidade de laboratórios [10; mínimo 5]: ", 10);
        System.out.print("Semente aleatória [42]: ");
        String entradaSemente = scanner.nextLine().trim();
        long semente = 42L;
        if (!entradaSemente.isBlank()) {
            try {
                semente = Long.parseLong(entradaSemente);
            } catch (NumberFormatException e) {
                System.out.println("Semente inválida. O grafo atual foi mantido.");
                return atual;
            }
        }

        try {
            BaseDados baseSintetica = new BaseDados();
            new GeradorDadosSinteticos(baseSintetica, semente)
                    .popular(pesquisadores, empresas, laboratorios);
            GrafoParcerias novo = baseSintetica.montarGrafo();
            System.out.printf("Dados sintéticos gerados: %d vértices e %d relacionamentos.%n",
                    novo.quantidadeVertices(), novo.quantidadeArestas());
            return novo;
        } catch (RuntimeException e) {
            System.out.println("Erro ao gerar dados sintéticos. O grafo atual foi mantido: "
                    + e.getMessage());
            return atual;
        }
    }

    private static int lerInteiroOuPadrao(String rotulo, int padrao) {
        System.out.print(rotulo);
        String entrada = scanner.nextLine().trim();
        if (entrada.isBlank()) return padrao;
        try {
            int valor = Integer.parseInt(entrada);
            if (valor > 0) return valor;
        } catch (NumberFormatException ignored) {
            // Entrada inválida tratada abaixo.
        }
        System.out.println("Valor inválido; será usado o padrão " + padrao + ".");
        return padrao;
    }

    private static void salvarCadastros(GrafoParcerias grafo) {
        System.out.println("===== SALVAR CADASTROS =====");
        System.out.print("Pasta de destino [dados]: ");
        String entrada = scanner.nextLine().trim();
        Path pasta;
        try {
            pasta = Path.of(entrada.isBlank() ? "dados" : entrada);
            BaseDados base = converterParaBase(grafo);
            PersistenciaCsv.salvar(base, pasta);
            System.out.println("Cadastros salvos em: " + pasta.toAbsolutePath().normalize());
        } catch (IOException | RuntimeException e) {
            System.out.println("Erro ao salvar os cadastros: " + e.getMessage());
        }
    }

    private static GrafoParcerias carregarCadastros(GrafoParcerias atual) {
        System.out.println("===== CARREGAR CADASTROS =====");
        System.out.print("Pasta de origem [dados]: ");
        String entrada = scanner.nextLine().trim();
        try {
            Path pasta = Path.of(entrada.isBlank() ? "dados" : entrada);
            BaseDados base = PersistenciaCsv.carregar(pasta);
            GrafoParcerias carregado = base.montarGrafo();
            System.out.printf("Cadastros carregados: %d vértices e %d relacionamentos.%n",
                    carregado.quantidadeVertices(), carregado.quantidadeArestas());
            return carregado;
        } catch (IOException | RuntimeException e) {
            System.out.println("Erro ao carregar os cadastros; o grafo atual foi mantido: "
                    + e.getMessage());
            return atual;
        }
    }

    private static BaseDados converterParaBase(GrafoParcerias grafo) {
        BaseDados base = new BaseDados();

        // Primeiro cadastra todos os vértices, para depois registrar as ligações.
        for (Vertice vertice : grafo.obterVertices()) {
            Entidade entidade = vertice.getEntidade();
            if (entidade instanceof AreaConhecimento area) base.cadastrar(area);
            else if (entidade instanceof Tecnologia tecnologia) base.cadastrar(tecnologia);
            else if (entidade instanceof Competencia competencia) base.cadastrar(competencia);
            else if (entidade instanceof Pesquisador pesquisador) base.cadastrar(pesquisador);
            else if (entidade instanceof Empresa empresa) base.cadastrar(empresa);
            else if (entidade instanceof Laboratorio laboratorio) base.cadastrar(laboratorio);
            else if (entidade instanceof DemandaTecnologica demanda) {
                base.getDemandas().salvar(demanda);
            } else {
                throw new IllegalArgumentException("Tipo de entidade não suportado na persistência: "
                        + entidade.getClass().getName());
            }
        }

        for (Relacionamento relacionamento : grafo.obterArestas()) {
            Entidade origem = relacionamento.getOrigem().getEntidade();
            Entidade destino = relacionamento.getDestino().getEntidade();
            boolean novaLigacao = base.ligar(
                    origem, destino, relacionamento.getTipo(), relacionamento.getPeso());
            if (!novaLigacao) {
                throw new IllegalStateException("Relacionamento duplicado encontrado ao salvar: "
                        + relacionamento);
            }
        }
        return base;
    }

    private static void executarBuscaCaminhos(GrafoParcerias grafo) {
        System.out.println("===== CAMINHOS ENTRE ENTIDADES =====");
        Vertice origem = escolherVerticePorNumero(grafo, "ser a origem do caminho");
        if (origem == null) return;
        Vertice destino = escolherVerticePorNumero(grafo, "ser o destino do caminho");
        if (destino == null) return;

        int maxPassos = lerInteiroOuPadrao(
                "Número máximo de relacionamentos [5]: ", 5);
        System.out.print("Ignorar a direção das setas? (S/N) [S]: ");
        String direcao = scanner.nextLine().trim();
        boolean ignorarDirecao = !direcao.equalsIgnoreCase("N");
        int limite = lerInteiroOuPadrao("Limite de caminhos [20]: ", 20);

        try {
            List<Caminho> caminhos = new CaminhosEntreEntidades(grafo).encontrarCaminhos(
                    origem, destino, maxPassos, ignorarDirecao, null, limite);
            if (caminhos.isEmpty()) {
                System.out.println("Nenhum caminho foi encontrado com os parâmetros informados.");
                return;
            }
            System.out.println("Caminhos encontrados: " + caminhos.size());
            for (int i = 0; i < caminhos.size(); i++) {
                Caminho caminho = caminhos.get(i);
                System.out.printf("%n%d) %s%n   Custo: %.4f | Passos: %d%n",
                        i + 1, caminho.descricaoLegivel(), caminho.getCusto(), caminho.tamanho());
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Não foi possível buscar os caminhos: " + e.getMessage());
        }
    }

    private static void executarDeteccaoComunidades(GrafoParcerias grafo) {
        DeteccaoComunidades.Resultado resultado = new DeteccaoComunidades().analisar(grafo);
        System.out.print(resultado.gerarRelatorio());
    }

    private static void executarSimilaridadeDetalhada(GrafoParcerias grafo) {
        System.out.println("===== SIMILARIDADE DE JACCARD =====");
        Vertice primeiro = escolherVerticePorNumero(grafo, "comparar (primeiro vértice)");
        if (primeiro == null) return;
        Vertice segundo = escolherVerticePorNumero(grafo, "comparar (segundo vértice)");
        if (segundo == null) return;

        ResultadoSimilaridade resultado;
        try {
            resultado = new SimilaridadeJaccard().calcular(grafo, primeiro, segundo);
        } catch (IllegalArgumentException e) {
            System.out.println("Não foi possível calcular a similaridade: " + e.getMessage());
            return;
        }

        System.out.println("Vértice A: " + primeiro.getEntidade().getNome()
                + " (" + primeiro.getTipo() + ")");
        System.out.println("Vizinhos de A: " + descreverVertices(resultado.getVizinhosReferencia()));
        System.out.println("Vértice B: " + segundo.getEntidade().getNome()
                + " (" + segundo.getTipo() + ")");
        System.out.println("Vizinhos de B: " + descreverVertices(resultado.getVizinhosComparado()));
        System.out.println("Vizinhos em comum: " + descreverVertices(resultado.getVizinhosComuns()));
        System.out.println("União dos vizinhos: " + descreverVertices(resultado.getUniaoVizinhos()));
        System.out.printf("Jaccard = |A ∩ B| / |A ∪ B| = %d / %d = %.4f (%.2f%%)%n",
                resultado.getVizinhosComuns().size(), resultado.getUniaoVizinhos().size(),
                resultado.getSimilaridade(), resultado.getSimilaridade() * 100);
    }

    private static void executarRankingSimilaridade(GrafoParcerias grafo) {
        System.out.println("===== RANKING DE SIMILARIDADE DE JACCARD =====");
        Vertice referencia = escolherVerticePorNumero(grafo, "usar como referência");
        if (referencia == null) return;

        List<String> tipos = grafo.obterVertices().stream()
                .map(Vertice::getTipo)
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
        System.out.println("Filtro por tipo (ENTER para todos):");
        for (int i = 0; i < tipos.size(); i++) {
            System.out.printf("%d - %s%n", i + 1, tipos.get(i));
        }
        System.out.print("Tipo [todos]: ");
        String entradaTipo = scanner.nextLine().trim();
        String tipoSelecionado = null;
        if (!entradaTipo.isBlank()) {
            try {
                int indice = Integer.parseInt(entradaTipo) - 1;
                if (indice < 0 || indice >= tipos.size()) {
                    System.out.println("Filtro por tipo inválido. A busca foi cancelada.");
                    return;
                }
                tipoSelecionado = tipos.get(indice);
            } catch (NumberFormatException e) {
                System.out.println("Informe o número de um tipo listado ou pressione ENTER.");
                return;
            }
        }

        System.out.print("Limite de resultados (ENTER para todos): ");
        String entradaLimite = scanner.nextLine().trim();
        Integer limite = null;
        if (!entradaLimite.isBlank()) {
            try {
                limite = Integer.valueOf(entradaLimite);
                if (limite < 1) {
                    System.out.println("O limite deve ser pelo menos 1.");
                    return;
                }
            } catch (NumberFormatException e) {
                System.out.println("Limite inválido. Informe um número inteiro positivo.");
                return;
            }
        }

        List<ResultadoSimilaridade> resultados;
        try {
            resultados = new SimilaridadeJaccard()
                    .buscarMaisSimilares(grafo, referencia, tipoSelecionado, limite);
        } catch (IllegalArgumentException e) {
            System.out.println("Não foi possível calcular o ranking: " + e.getMessage());
            return;
        }

        System.out.println("\nReferência: " + referencia.getEntidade().getNome()
                + " (" + referencia.getTipo() + ")");
        System.out.println("Filtro: "
                + (tipoSelecionado == null ? "todos os tipos" : tipoSelecionado));
        if (resultados.isEmpty()) {
            System.out.println("Nenhum outro vértice corresponde aos critérios informados.");
            return;
        }
        for (int i = 0; i < resultados.size(); i++) {
            ResultadoSimilaridade resultado = resultados.get(i);
            Vertice candidato = resultado.getVerticeComparado();
            System.out.printf("%d. %s (%s) — Jaccard: %.4f (%.2f%%), vizinhos em comum: %d%n",
                    i + 1, candidato.getEntidade().getNome(), candidato.getTipo(),
                    resultado.getSimilaridade(), resultado.getSimilaridade() * 100,
                    resultado.getVizinhosComuns().size());
        }
    }

    private static void exportarVisualizacaoHtml(GrafoParcerias grafo) {
        System.out.println("===== EXPORTAR VISUALIZAÇÃO HTML =====");
        System.out.print("Arquivo HTML [grafo_parcerias.html]: ");
        String entradaArquivo = scanner.nextLine().trim();
        Path arquivo;
        try {
            arquivo = Path.of(entradaArquivo.isBlank()
                    ? "grafo_parcerias.html" : entradaArquivo);
        } catch (RuntimeException e) {
            System.out.println("Caminho de arquivo inválido: " + e.getMessage());
            return;
        }

        VisualizadorGrafo visualizador = new VisualizadorGrafo();
        try {
            visualizador.exportarHtml(grafo, arquivo);
            System.out.println("Visualização exportada para: "
                    + arquivo.toAbsolutePath().normalize());
        } catch (IOException | RuntimeException e) {
            System.out.println("Erro ao exportar a visualização: " + e.getMessage());
            return;
        }

        System.out.print("Abrir no navegador? (S/N) [N]: ");
        if (scanner.nextLine().trim().equalsIgnoreCase("S")) {
            try {
                visualizador.abrirNoNavegador(arquivo);
                System.out.println("Visualização aberta no navegador padrão.");
            } catch (IOException | RuntimeException e) {
                System.out.println("Não foi possível abrir o navegador: " + e.getMessage());
            }
        }
    }

    private static Vertice escolherVerticePorNumero(GrafoParcerias grafo, String finalidade) {
        List<Vertice> vertices = grafo.obterVertices();
        if (vertices.isEmpty()) {
            System.out.println("O grafo não possui vértices.");
            return null;
        }
        System.out.println("Vértices disponíveis:");
        for (int i = 0; i < vertices.size(); i++) {
            Vertice vertice = vertices.get(i);
            System.out.printf("%d - %s (%s)%n", i + 1,
                    vertice.getEntidade().getNome(), vertice.getTipo());
        }
        System.out.print("Escolha o vértice para " + finalidade + ": ");
        try {
            int indice = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (indice >= 0 && indice < vertices.size()) {
                return vertices.get(indice);
            }
        } catch (NumberFormatException ignored) {
            // Entrada inválida é tratada abaixo.
        }
        System.out.println("Opção inválida.");
        return null;
    }

    private static String descreverVertices(List<Vertice> vertices) {
        if (vertices.isEmpty()) return "(nenhum)";
        return vertices.stream()
                .map(vertice -> vertice.getEntidade().getNome()
                        + " (" + vertice.getTipo() + ")")
                .reduce((a, b) -> a + ", " + b)
                .orElse("(nenhum)");
    }


    /**
     * Opção 21: recomenda pesquisadores e laboratórios para uma demanda
     * escolhida no grafo que está aberto no menu.
     */
    private static void executarRecomendacaoPageRank() {
        if (grafoAtual == null) {
            System.out.println("Não há um grafo carregado para calcular as recomendações.");
            return;
        }

        System.out.println("===== RECOMENDAÇÃO DE PARCEIROS POR PAGERANK =====");
        Vertice demanda = escolherDemandaPageRank(grafoAtual);
        if (demanda == null) return;

        try {
            List<ResultadoPageRank> ranking =
                    new RecomendadorParcerias().recomendar(grafoAtual, demanda);

            System.out.println("\nDemanda: " + demanda.getEntidade().getNome());
            System.out.println("Parceiros recomendados (pesquisadores e laboratórios):");

            if (ranking.isEmpty()) {
                System.out.println("Nenhum pesquisador ou laboratório alcançável "
                        + "com relacionamentos de peso positivo foi encontrado.");
                return;
            }

            for (int i = 0; i < ranking.size(); i++) {
                ResultadoPageRank resultado = ranking.get(i);
                System.out.printf("%2d. %-35s (%s) | pontuação: %.8f%n",
                        i + 1,
                        resultado.getEntidade().getNome(),
                        resultado.getEntidade().getClass().getSimpleName(),
                        resultado.getPontuacao());
            }

            System.out.println("\nO ranking considera os pesos dos relacionamentos "
                    + "e prioriza entidades mais relevantes para a demanda selecionada.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Não foi possível calcular o PageRank: " + e.getMessage());
        }
    }

    /** Lista somente demandas para impedir que uma entidade de outro tipo seja escolhida. */
    private static Vertice escolherDemandaPageRank(GrafoParcerias grafo) {
        List<Vertice> demandas = grafo.obterVertices().stream()
                .filter(v -> v.getEntidade() instanceof DemandaTecnologica)
                .toList();

        if (demandas.isEmpty()) {
            System.out.println("O grafo não possui demandas tecnológicas cadastradas.");
            return null;
        }

        System.out.println("Demandas disponíveis:");
        for (int i = 0; i < demandas.size(); i++) {
            System.out.printf("%d - %s%n",
                    i + 1, demandas.get(i).getEntidade().getNome());
        }

        System.out.print("Escolha a demanda para recomendar parceiros: ");
        try {
            int indice = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (indice >= 0 && indice < demandas.size()) {
                return demandas.get(indice);
            }
        } catch (NumberFormatException ignored) {
            // A mensagem de opção inválida é exibida abaixo.
        }

        System.out.println("Opção inválida.");
        return null;
    }

    private static void executarBfs(GrafoParcerias grafo) {
        Entidade inicio = escolherEntidade(grafo);
        if (inicio == null) return;
        System.out.println("===== BFS - BUSCA EM LARGURA =====");
        List<ResultadoPercurso> percurso = new BuscaLargura().executarDetalhado(grafo, inicio);
        imprimirPercurso(percurso);
    }

    private static void executarDfs(GrafoParcerias grafo) {
        Entidade inicio = escolherEntidade(grafo);
        if (inicio == null) return;
        System.out.println("===== DFS - BUSCA EM PROFUNDIDADE =====");
        List<ResultadoPercurso> percurso = new BuscaProfundidade().executarDetalhado(grafo, inicio);
        imprimirPercurso(percurso);
    }

    private static void executarBfsPonderada(GrafoParcerias grafo) {
        Entidade inicio = escolherEntidade(grafo);
        if (inicio == null) return;
        System.out.println("===== BFS PONDERADA - MAIOR PESO PRIMEIRO EM CADA NÍVEL =====");
        imprimirPercurso(new BuscaLarguraPonderada().executarDetalhado(grafo, inicio));
    }

    private static void executarDfsPonderada(GrafoParcerias grafo) {
        Entidade inicio = escolherEntidade(grafo);
        if (inicio == null) return;
        System.out.println("===== DFS PONDERADA - MAIOR PESO PRIMEIRO =====");
        imprimirPercurso(new BuscaProfundidadePonderada().executarDetalhado(grafo, inicio));
    }

    private static void executarAmbas(GrafoParcerias grafo) {
        Entidade inicio = escolherEntidade(grafo);
        if (inicio == null) return;
        System.out.println("===== BFS - BUSCA EM LARGURA =====");
        imprimirPercurso(new BuscaLargura().executarDetalhado(grafo, inicio));
        System.out.println("\n===== DFS - BUSCA EM PROFUNDIDADE =====");
        imprimirPercurso(new BuscaProfundidade().executarDetalhado(grafo, inicio));
    }

    private static void imprimirPercurso(List<ResultadoPercurso> percurso) {
        if (percurso.isEmpty()) {
            System.out.println("Nenhuma entidade foi encontrada a partir desse vértice.");
            return;
        }

        System.out.println("Entidades encontradas: " + percurso.size());
        for (int i = 0; i < percurso.size(); i++) {
            ResultadoPercurso passo = percurso.get(i);
            Entidade entidade = passo.getEntidade();

            System.out.println("\n--------------------------------------------");
            System.out.println("Ordem de visitação: " + (i + 1));
            System.out.println("Vértice: " + entidade.getNome());
            System.out.println("Tipo: " + entidade.getClass().getSimpleName());
            System.out.println("Profundidade: " + passo.getProfundidade());

            if (passo.getAnterior() == null) {
                System.out.println("Origem: este é o vértice inicial da busca.");
            } else {
                System.out.println("Vértice anterior: " + passo.getAnterior().getNome());
                Relacionamento relacionamento = passo.getRelacionamento();
                System.out.printf("Relacionamento: %s -[%s, peso %.2f]-> %s%n",
                        relacionamento.getOrigem().getEntidade().getNome(),
                        relacionamento.getTipo(), relacionamento.getPeso(),
                        relacionamento.getDestino().getEntidade().getNome());
                if (passo.isSentidoInverso()) {
                    System.out.println("Exploração: conexão percorrida no sentido inverso da seta.");
                } else {
                    System.out.println("Exploração: conexão percorrida no sentido da seta.");
                }
            }

            System.out.print("Caminho desde a origem: ");
            List<Entidade> caminho = passo.getCaminho();
            for (int j = 0; j < caminho.size(); j++) {
                if (j > 0) System.out.print(" -> ");
                System.out.print(caminho.get(j).getNome());
            }
            System.out.println();
        }
        System.out.println("\n--------------------------------------------");
        System.out.println("Busca concluída.");
    }

    private static void executarBuscaPalavraChave(GrafoParcerias grafo) {
        System.out.print("Digite a palavra-chave que deseja procurar: ");
        String palavra = scanner.nextLine().trim();
        if (palavra.isBlank()) {
            System.out.println("A palavra-chave não pode ficar vazia.");
            return;
        }

        System.out.println("Tipo de busca:");
        System.out.println("1 - BFS tradicional");
        System.out.println("2 - BFS ponderada (maior peso primeiro em cada nível)");
        System.out.print("Escolha uma opção: ");
        String modo = scanner.nextLine().trim();
        if (!modo.equals("1") && !modo.equals("2")) {
            System.out.println("Opção inválida. A busca não foi executada.");
            return;
        }
        boolean ponderada = modo.equals("2");
        List<ResultadoBusca> resultados = new BuscaPalavraChave()
                .buscarPorPalavraChave(palavra, grafo, ponderada);
        System.out.println("===== RESULTADOS PARA: " + palavra + " =====");
        if (resultados.isEmpty()) {
            System.out.println("Nenhum pesquisador ou laboratório relacionado foi encontrado.");
            return;
        }

        for (ResultadoBusca resultado : resultados) {
            System.out.println("\nParceiro: " + resultado.getEntidade().getNome());
            System.out.println("Tipo: " + resultado.getEntidade().getClass().getSimpleName());
            System.out.println("Justificativa: " + resultado.getExplicacao());
            if (resultado.getCaminho().isEmpty()) {
                System.out.println("O parceiro corresponde diretamente à palavra-chave.");
            } else {
                System.out.println("Caminho encontrado:");
                for (int i = 0; i < resultado.getCaminho().size(); i++) {
                    Relacionamento trecho = resultado.getCaminho().get(i);
                    boolean inverso = resultado.isSentidoInverso(i);
                    String origemTrecho = (inverso ? trecho.getDestino() : trecho.getOrigem())
                            .getEntidade().getNome();
                    String destinoTrecho = (inverso ? trecho.getOrigem() : trecho.getDestino())
                            .getEntidade().getNome();
                    String seta = inverso ? "<-[" : "-[";
                    String fechamento = inverso ? "]-" : "]->";
                    System.out.printf("  %s %s%s, peso %.2f%s %s%n",
                            origemTrecho, seta, trecho.getTipo(), trecho.getPeso(),
                            fechamento, destinoTrecho);
                }
            }
        }
    }

    private static Entidade escolherEntidade(GrafoParcerias grafo) {
        List<Vertice> vertices = grafo.obterVertices();
        System.out.println("Escolha a entidade inicial:");
        for (int i = 0; i < vertices.size(); i++) {
            Entidade entidade = vertices.get(i).getEntidade();
            System.out.printf("%d - %s (%s)%n", i + 1,
                    entidade.getNome(), entidade.getClass().getSimpleName());
        }
        System.out.print("Digite o número ou o nome da entidade: ");
        String entrada = scanner.nextLine().trim();

        try {
            int indice = Integer.parseInt(entrada) - 1;
            if (indice >= 0 && indice < vertices.size()) {
                return vertices.get(indice).getEntidade();
            }
        } catch (NumberFormatException ignored) {
            // Se não for número, tenta localizar pelo nome abaixo.
        }

        String procurado = BuscaPalavraChave.normalizar(entrada);
        for (Vertice vertice : vertices) {
            Entidade entidade = vertice.getEntidade();
            if (BuscaPalavraChave.normalizar(entidade.getNome()).equals(procurado)) {
                return entidade;
            }
        }
        System.out.println("Entidade não encontrada. Digite um dos nomes exibidos ou seu número.");
        return null;
    }

    private static void exibirGrafo(GrafoParcerias grafo) {
        System.out.println("===== ESTRUTURA DO GRAFO =====");
        System.out.println("Vértices: " + grafo.quantidadeVertices());
        System.out.println("Relacionamentos: " + grafo.quantidadeArestas());
        System.out.println("\n--- VÉRTICES ---");
        for (Vertice vertice : grafo.obterVertices()) {
            Entidade entidade = vertice.getEntidade();
            System.out.printf("%s (%s)%n", entidade.getNome(), entidade.getClass().getSimpleName());
        }
        System.out.println("\n--- RELACIONAMENTOS DIRECIONADOS ---");
        for (Relacionamento relacionamento : grafo.obterArestas()) {
            System.out.printf("%s -[%s, peso %.2f]-> %s%n",
                    relacionamento.getOrigem().getEntidade().getNome(),
                    relacionamento.getTipo(), relacionamento.getPeso(),
                    relacionamento.getDestino().getEntidade().getNome());
        }
    }
}
