package br.com.parcerias.gerador;

import br.com.parcerias.grafo.TipoRelacionamento;
import br.com.parcerias.modelo.AreaConhecimento;
import br.com.parcerias.modelo.Competencia;
import br.com.parcerias.modelo.DemandaTecnologica;
import br.com.parcerias.modelo.Empresa;
import br.com.parcerias.modelo.Laboratorio;
import br.com.parcerias.modelo.Pesquisador;
import br.com.parcerias.modelo.Tecnologia;
import br.com.parcerias.repositorio.BaseDados;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Gera dados sintéticos coerentes para testar os algoritmos: áreas com suas competências e
 * tecnologias, laboratórios, pesquisadores, empresas e demandas, já ligados entre si.
 * Com a mesma semente (seed) os dados gerados são sempre os mesmos.
 *
 * Direção das ligações geradas:
 *   Empresa -APRESENTA_DEMANDA-> Demanda        Empresa -ASSOCIADA_A_AREA-> Area
 *   Demanda -EXIGE_COMPETENCIA-> Competencia    Demanda -UTILIZA_TECNOLOGIA-> Tecnologia
 *   Pesquisador -DOMINA-> Competencia           Pesquisador -COLABORA_COM-> Laboratorio / Pesquisador
 *   Competencia -ASSOCIADA_A_AREA-> Area        Competencia -RELACIONADA_A-> Tecnologia
 *   Laboratorio -UTILIZA_TECNOLOGIA-> Tecnologia
 */
public class GeradorDadosSinteticos {

    private record ModeloArea(String codigo, String nome, List<String> competencias,
                              List<String> tecnologias, List<String> infraestrutura,
                              List<String> demandas) { }

    private static final List<ModeloArea> CATALOGO = List.of(
        new ModeloArea("INF", "Computação e Dados",
            List.of("Aprendizado de máquina", "Mineração de dados", "Visão computacional",
                    "Processamento de linguagem natural", "Engenharia de software",
                    "Banco de dados", "Cibersegurança"),
            List.of("Python", "TensorFlow", "Apache Spark", "Docker", "PostgreSQL"),
            List.of("Cluster de GPUs", "Servidor de alto desempenho", "Laboratório de redes"),
            List.of("Previsão de demanda com aprendizado de máquina",
                    "Detecção de fraudes em transações",
                    "Plataforma de análise de dados em nuvem")),
        new ModeloArea("AGR", "Agronegócio e Meio Ambiente",
            List.of("Fitotecnia", "Melhoramento genético", "Manejo do solo", "Sensoriamento remoto",
                    "Agricultura de precisão", "Controle biológico de pragas"),
            List.of("Drones agrícolas", "Sensores de umidade do solo", "Imagens de satélite",
                    "Biofertilizantes"),
            List.of("Casa de vegetação", "Laboratório de solos", "Câmara de crescimento"),
            List.of("Monitoramento de lavouras com drones",
                    "Redução do uso de defensivos agrícolas",
                    "Mapeamento da fertilidade do solo")),
        new ModeloArea("SAU", "Saúde e Biotecnologia",
            List.of("Bioinformática", "Genômica", "Microbiologia", "Farmacologia",
                    "Engenharia biomédica", "Epidemiologia"),
            List.of("Sequenciamento de DNA", "PCR em tempo real", "Biossensores",
                    "Prontuário eletrônico"),
            List.of("Laboratório NB-2", "Sequenciador de DNA", "Cultura de células"),
            List.of("Diagnóstico rápido de doenças tropicais",
                    "Análise genômica de cultivares",
                    "Triagem de compostos bioativos")),
        new ModeloArea("ENE", "Energia e Sustentabilidade",
            List.of("Energia solar fotovoltaica", "Biocombustíveis", "Eficiência energética",
                    "Armazenamento de energia", "Gestão de resíduos", "Economia circular"),
            List.of("Painéis fotovoltaicos", "Baterias de lítio", "Biodigestores",
                    "Medidores inteligentes"),
            List.of("Usina solar experimental", "Bancada de baterias", "Reator de biomassa"),
            List.of("Aproveitamento de resíduos agroindustriais",
                    "Redução do consumo de energia em fábricas",
                    "Sistema de armazenamento para microrredes")),
        new ModeloArea("MAT", "Engenharia e Materiais",
            List.of("Ciência de materiais", "Nanotecnologia", "Automação industrial",
                    "Manufatura aditiva", "Robótica", "Controle de qualidade"),
            List.of("Impressão 3D", "Controladores lógicos programáveis", "Nanocompósitos",
                    "Sensores IoT"),
            List.of("Microscópio eletrônico", "Impressoras 3D industriais",
                    "Laboratório de ensaios mecânicos"),
            List.of("Embalagens biodegradáveis de alto desempenho",
                    "Automação de linha de produção",
                    "Peças sob demanda por manufatura aditiva")));

    private static final String[] PRIMEIROS_NOMES = {"Ana", "Bruno", "Carla", "Daniel", "Eduarda",
        "Felipe", "Gabriela", "Heitor", "Isabela", "João", "Karina", "Lucas", "Mariana", "Nelson",
        "Olívia", "Paulo", "Rafaela", "Sérgio", "Tatiana", "Vitor", "Wanessa", "Yara"};
    private static final String[] SOBRENOMES = {"Almeida", "Barros", "Cardoso", "Dias", "Esteves",
        "Ferreira", "Gomes", "Lima", "Macedo", "Nascimento", "Oliveira", "Pereira", "Queiroz",
        "Ribeiro", "Santos", "Teixeira", "Vasconcelos"};
    private static final String[] PREFIXOS_EMPRESA = {"Agro", "Bio", "Eco", "Nova", "Terra",
        "Tecno", "Verde", "Sol"};
    private static final String[] SUFIXOS_EMPRESA = {"Soluções", "Sistemas", "Indústria",
        "Inovação", "Campo", "Labs", "Energia"};
    private static final String[] PORTES = {"Micro", "Pequena", "Média", "Grande"};
    private static final String[] NIVEIS = {"Básico", "Intermediário", "Avançado"};
    private static final String[] INSTITUICOES = {"UFRB", "UFBA", "UNEB", "UEFS", "IFBA",
        "SENAI CIMATEC", "Embrapa Mandioca e Fruticultura"};

    private final BaseDados base;
    private final Random random;

    private final List<AreaConhecimento> areas = new ArrayList<>();
    private final Map<String, ModeloArea> modeloPorArea = new LinkedHashMap<>();
    private final Map<String, List<Competencia>> competenciasPorArea = new LinkedHashMap<>();
    private final Map<String, List<Tecnologia>> tecnologiasPorArea = new LinkedHashMap<>();
    private final Map<String, List<Laboratorio>> laboratoriosPorArea = new LinkedHashMap<>();
    private final Map<String, List<Pesquisador>> pesquisadoresPorArea = new LinkedHashMap<>();
    private final Set<String> nomesUsados = new HashSet<>();

    public GeradorDadosSinteticos(BaseDados base, long semente) {
        this.base = java.util.Objects.requireNonNull(base, "A base de dados não pode ser nula.");
        this.random = new Random(semente);
    }

    /** Atalho: base nova com 30 pesquisadores, 12 empresas e 10 laboratórios. */
    public static BaseDados gerarPadrao(long semente) {
        BaseDados base = new BaseDados();
        new GeradorDadosSinteticos(base, semente).popular(30, 12, 10);
        return base;
    }

    /**
     * Preenche a base. Só pode ser chamado uma vez por gerador.
     * qtdLaboratorios deve ser >= número de áreas (5) para que toda área tenha laboratório.
     */
    public void popular(int qtdPesquisadores, int qtdEmpresas, int qtdLaboratorios) {
        if (!areas.isEmpty()) throw new IllegalStateException("Este gerador já foi usado.");
        if (qtdPesquisadores < 1 || qtdEmpresas < 1) {
            throw new IllegalArgumentException("Informe ao menos 1 pesquisador e 1 empresa.");
        }
        if (qtdLaboratorios < CATALOGO.size()) {
            throw new IllegalArgumentException("Informe ao menos " + CATALOGO.size() + " laboratórios.");
        }
        criarCatalogo();
        gerarLaboratorios(qtdLaboratorios);
        gerarPesquisadores(qtdPesquisadores);
        gerarEmpresas(qtdEmpresas);
        gerarColaboracoes();
    }

    private void criarCatalogo() {
        for (ModeloArea modelo : CATALOGO) {
            AreaConhecimento area = base.cadastrar(new AreaConhecimento(modelo.codigo(), modelo.nome()));
            String id = idDe(area);
            areas.add(area);
            modeloPorArea.put(id, modelo);

            List<Tecnologia> tecnologias = new ArrayList<>();
            for (String nome : modelo.tecnologias()) {
                tecnologias.add(base.cadastrar(new Tecnologia(nome, area.getNome())));
            }
            tecnologiasPorArea.put(id, tecnologias);

            List<Competencia> competencias = new ArrayList<>();
            for (String nome : modelo.competencias()) {
                Competencia comp = new Competencia(nome, NIVEIS[random.nextInt(NIVEIS.length)]);
                comp.setAreaConhecimento(area);
                base.cadastrar(comp);
                base.ligar(comp, area, TipoRelacionamento.ASSOCIADA_A_AREA, 1.0);
                for (Tecnologia t : sortear(tecnologias, 1 + random.nextInt(2))) {
                    base.ligar(comp, t, TipoRelacionamento.RELACIONADA_A, peso(0.5, 1.0));
                }
                competencias.add(comp);
            }
            competenciasPorArea.put(id, competencias);
            laboratoriosPorArea.put(id, new ArrayList<>());
            pesquisadoresPorArea.put(id, new ArrayList<>());
        }
    }

    private void gerarLaboratorios(int quantidade) {
        Set<String> nomes = new HashSet<>();
        for (int i = 0; i < quantidade; i++) {
            AreaConhecimento area = areas.get(i % areas.size());
            String id = idDe(area);
            ModeloArea modelo = modeloPorArea.get(id);

            String nome = "Laboratório de " + sortear(modelo.competencias(), 1).get(0);
            for (int n = 2; !nomes.add(nome); n++) {
                nome = "Laboratório de " + sortear(modelo.competencias(), 1).get(0) + " " + n;
            }
            Laboratorio lab = new Laboratorio(nome, INSTITUICOES[random.nextInt(INSTITUICOES.length)]);
            for (String recurso : sortear(modelo.infraestrutura(), 2 + random.nextInt(2))) {
                lab.adicionarInfraestrutura(recurso);
            }
            base.cadastrar(lab);
            for (Tecnologia t : sortear(tecnologiasPorArea.get(id), 2)) {
                base.ligar(lab, t, TipoRelacionamento.UTILIZA_TECNOLOGIA, peso(0.5, 1.0));
            }
            laboratoriosPorArea.get(id).add(lab);
        }
    }

    private void gerarPesquisadores(int quantidade) {
        for (int i = 0; i < quantidade; i++) {
            AreaConhecimento area = areas.get(i % areas.size());
            String id = idDe(area);
            Laboratorio lab = sortear(laboratoriosPorArea.get(id), 1).get(0);

            Pesquisador pesquisador = base.cadastrar(
                    new Pesquisador(nomePessoa(), lab.getInstituicao(), null));

            List<Competencia> escolhidas = new ArrayList<>(
                    sortear(competenciasPorArea.get(id), 3 + random.nextInt(2)));
            if (random.nextInt(100) < 30) { // competência de outra área cria "pontes" no grafo
                AreaConhecimento outra = areas.get((i + 1 + random.nextInt(areas.size() - 1)) % areas.size());
                escolhidas.add(sortear(competenciasPorArea.get(idDe(outra)), 1).get(0));
            }
            for (Competencia c : escolhidas) {
                base.ligar(pesquisador, c, TipoRelacionamento.DOMINA, peso(0.4, 1.0));
            }
            pesquisador.setLinhaPesquisa(escolhidas.get(0).getNome() + " em " + area.getNome());
            base.ligar(pesquisador, lab, TipoRelacionamento.COLABORA_COM, peso(0.6, 1.0));
            pesquisadoresPorArea.get(id).add(pesquisador);
        }
    }

    private void gerarEmpresas(int quantidade) {
        for (int i = 0; i < quantidade; i++) {
            AreaConhecimento area = areas.get(i % areas.size());
            String id = idDe(area);
            ModeloArea modelo = modeloPorArea.get(id);

            Empresa empresa = base.cadastrar(new Empresa(nomeEmpresa(), area.getNome(),
                    PORTES[random.nextInt(PORTES.length)]));
            base.ligar(empresa, area, TipoRelacionamento.ASSOCIADA_A_AREA, 1.0);

            int qtdDemandas = Math.min(1 + random.nextInt(3), modelo.demandas().size());
            for (String titulo : sortear(modelo.demandas(), qtdDemandas)) {
                DemandaTecnologica demanda = new DemandaTecnologica(titulo + " - " + empresa.getNome(),
                        "Projeto de P&D em " + area.getNome() + " apresentado por " + empresa.getNome() + ".");

                List<Competencia> exigidas = new ArrayList<>(
                        sortear(competenciasPorArea.get(id), 2 + random.nextInt(2)));
                if (random.nextInt(100) < 25) {
                    AreaConhecimento outra = areas.get((i + 1 + random.nextInt(areas.size() - 1)) % areas.size());
                    exigidas.add(sortear(competenciasPorArea.get(idDe(outra)), 1).get(0));
                }
                for (Competencia c : exigidas) demanda.adicionarPalavraChave(c.getNome());

                base.cadastrarDemanda(empresa, demanda);
                for (Competencia c : exigidas) {
                    base.ligar(demanda, c, TipoRelacionamento.EXIGE_COMPETENCIA, peso(0.6, 1.0));
                }
                for (Tecnologia t : sortear(tecnologiasPorArea.get(id), 1 + random.nextInt(2))) {
                    base.ligar(demanda, t, TipoRelacionamento.UTILIZA_TECNOLOGIA, peso(0.5, 1.0));
                }
            }
        }
    }

    /** Parcerias entre pesquisadores da mesma área. */
    private void gerarColaboracoes() {
        for (List<Pesquisador> grupo : pesquisadoresPorArea.values()) {
            if (grupo.size() < 2) continue;
            for (Pesquisador p : grupo) {
                if (random.nextBoolean()) {
                    Pesquisador outro = grupo.get(random.nextInt(grupo.size()));
                    if (outro != p) base.ligar(p, outro, TipoRelacionamento.COLABORA_COM, peso(0.4, 1.0));
                }
            }
        }
    }

    private String nomePessoa() {
        for (int tentativa = 0; tentativa < 200; tentativa++) {
            String nome = PRIMEIROS_NOMES[random.nextInt(PRIMEIROS_NOMES.length)] + " "
                    + SOBRENOMES[random.nextInt(SOBRENOMES.length)];
            if (nomesUsados.add(nome)) return nome;
        }
        String nome = "Pesquisador " + (nomesUsados.size() + 1);
        nomesUsados.add(nome);
        return nome;
    }

    private String nomeEmpresa() {
        for (int tentativa = 0; tentativa < 100; tentativa++) {
            String nome = PREFIXOS_EMPRESA[random.nextInt(PREFIXOS_EMPRESA.length)]
                    + SUFIXOS_EMPRESA[random.nextInt(SUFIXOS_EMPRESA.length)];
            if (nomesUsados.add(nome)) return nome;
        }
        String nome = "Empresa " + (nomesUsados.size() + 1);
        nomesUsados.add(nome);
        return nome;
    }

    private static String idDe(AreaConhecimento area) { return area.getId().toString(); }

    private double peso(double minimo, double maximo) {
        return Math.round((minimo + random.nextDouble() * (maximo - minimo)) * 100) / 100.0;
    }

    private <T> List<T> sortear(List<T> lista, int quantidade) {
        List<T> copia = new ArrayList<>(lista);
        Collections.shuffle(copia, random);
        return copia.subList(0, Math.min(quantidade, copia.size()));
    }
}
