package br.com.parcerias.algoritmo;

import br.com.parcerias.grafo.GrafoParcerias;
import br.com.parcerias.grafo.Relacionamento;
import br.com.parcerias.modelo.Empresa;
import br.com.parcerias.modelo.Laboratorio;
import br.com.parcerias.modelo.Pesquisador;
import br.com.parcerias.grafo.Vertice;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

/** Detecta comunidades e sugere parcerias apoiadas por vizinhos em comum. */
public class DeteccaoComunidades {
    private static final double TOLERANCIA = 1.0e-10;
    private static final int LIMITE_OPORTUNIDADES_PADRAO = 10;

    public Resultado analisar(GrafoParcerias grafo) {
        return analisar(grafo, LIMITE_OPORTUNIDADES_PADRAO);
    }

    public Resultado analisar(GrafoParcerias grafo, int limiteOportunidades) {
        Objects.requireNonNull(grafo, "O grafo não pode ser nulo.");
        if (limiteOportunidades < 0) {
            throw new IllegalArgumentException("O limite de oportunidades não pode ser negativo.");
        }

        List<Vertice> vertices = grafo.obterVertices();
        Map<String, Vertice> verticesPorId = new LinkedHashMap<>();
        Map<String, Map<String, Double>> adjacencias = new LinkedHashMap<>();
        for (Vertice vertice : vertices) {
            verticesPorId.put(vertice.getId(), vertice);
            adjacencias.put(vertice.getId(), new LinkedHashMap<>());
        }

        for (Relacionamento relacionamento : grafo.obterArestas()) {
            String origem = relacionamento.getOrigem().getId();
            String destino = relacionamento.getDestino().getId();
            double peso = relacionamento.getPeso();
            if (!Double.isFinite(peso) || peso < 0.0) {
                throw new IllegalArgumentException("Os pesos devem ser finitos e não negativos.");
            }
            if (origem.equals(destino) || peso == 0.0) continue;
            adicionarPeso(adjacencias, origem, destino, peso);
            adicionarPeso(adjacencias, destino, origem, peso);
        }

        Map<String, String> comunidadePorVertice = detectarComunidades(vertices, adjacencias);
        List<Comunidade> comunidades = agruparComunidades(vertices, comunidadePorVertice);
        List<OportunidadeParceria> oportunidades = identificarOportunidades(
            vertices, verticesPorId, adjacencias, comunidadePorVertice, limiteOportunidades);
        return new Resultado(comunidades, oportunidades);
    }

    private Map<String, String> detectarComunidades(
            List<Vertice> vertices, Map<String, Map<String, Double>> adjacencias) {
        Map<String, Map<String, Double>> grafoAtual = copiarGrafo(adjacencias);
        Map<String, Set<String>> membrosOriginaisPorNo = new LinkedHashMap<>();
        for (Vertice vertice : vertices) {
            membrosOriginaisPorNo.put(vertice.getId(), new LinkedHashSet<>(List.of(vertice.getId())));
        }

        while (!grafoAtual.isEmpty()) {
            Map<String, String> comunidadePorNo = moverAteConvergir(grafoAtual);
            Map<String, Map<String, Double>> grafoAgregado = agregarGrafo(grafoAtual, comunidadePorNo);
            if (grafoAgregado.size() == grafoAtual.size()) {
                Map<String, String> resultado = new LinkedHashMap<>();
                for (Map.Entry<String, Set<String>> entrada : membrosOriginaisPorNo.entrySet()) {
                    String comunidade = comunidadePorNo.get(entrada.getKey());
                    for (String idOriginal : entrada.getValue()) {
                        resultado.put(idOriginal, comunidade);
                    }
                }
                return resultado;
            }
            membrosOriginaisPorNo = agregarMembros(membrosOriginaisPorNo, comunidadePorNo);
            grafoAtual = grafoAgregado;
        }
        return Map.of();
    }

    private Map<String, String> moverAteConvergir(Map<String, Map<String, Double>> adjacencias) {
        Map<String, Double> graus = new LinkedHashMap<>();
        double somaGraus = 0.0;
        for (Map.Entry<String, Map<String, Double>> entrada : adjacencias.entrySet()) {
            double grau = entrada.getValue().values().stream().mapToDouble(Double::doubleValue).sum();
            if (!Double.isFinite(grau)) {
                throw new IllegalArgumentException("A soma dos pesos do grafo excede o limite numérico.");
            }
            graus.put(entrada.getKey(), grau);
            somaGraus += grau;
        }
        double pesoTotal = somaGraus / 2.0;

        Map<String, String> comunidade = new LinkedHashMap<>();
        Map<String, Double> pesoComunidade = new HashMap<>();
        for (String id : adjacencias.keySet()) {
            comunidade.put(id, id);
            pesoComunidade.put(id, graus.get(id));
        }
        if (pesoTotal == 0.0) return comunidade;

        List<String> ordem = new ArrayList<>(adjacencias.keySet());
        Random aleatorio = new Random(42);
        boolean houveMovimento;
        do {
            houveMovimento = false;
            Collections.shuffle(ordem, aleatorio);
            for (String id : ordem) {
                double grau = graus.get(id);
                String comunidadeAtual = comunidade.get(id);
                pesoComunidade.merge(comunidadeAtual, -grau, Double::sum);

                Map<String, Double> pesoPorComunidadeVizinha = new HashMap<>();
                for (Map.Entry<String, Double> vizinho : adjacencias.get(id).entrySet()) {
                    if (vizinho.getKey().equals(id)) continue;
                    String comunidadeVizinha = comunidade.get(vizinho.getKey());
                    pesoPorComunidadeVizinha.merge(comunidadeVizinha, vizinho.getValue(), Double::sum);
                }

                String melhorComunidade = comunidadeAtual;
                double melhorGanho = ganhoModularidade(
                        pesoPorComunidadeVizinha.getOrDefault(comunidadeAtual, 0.0),
                        grau, pesoComunidade.getOrDefault(comunidadeAtual, 0.0), pesoTotal);
                List<String> candidatas = new ArrayList<>(pesoPorComunidadeVizinha.keySet());
                Collections.sort(candidatas);
                for (String candidata : candidatas) {
                    double ganho = ganhoModularidade(
                            pesoPorComunidadeVizinha.get(candidata), grau,
                            pesoComunidade.getOrDefault(candidata, 0.0), pesoTotal);
                    if (ganho > melhorGanho + TOLERANCIA) {
                        melhorGanho = ganho;
                        melhorComunidade = candidata;
                    }
                }

                comunidade.put(id, melhorComunidade);
                pesoComunidade.merge(melhorComunidade, grau, Double::sum);
                houveMovimento |= !melhorComunidade.equals(comunidadeAtual);
            }
        } while (houveMovimento);
        return comunidade;
    }

    private Map<String, Map<String, Double>> agregarGrafo(
            Map<String, Map<String, Double>> adjacencias, Map<String, String> comunidadePorNo) {
        Map<String, Map<String, Double>> agregado = new LinkedHashMap<>();
        for (String comunidade : new LinkedHashSet<>(comunidadePorNo.values())) {
            agregado.put(comunidade, new LinkedHashMap<>());
        }
        for (Map.Entry<String, Map<String, Double>> origem : adjacencias.entrySet()) {
            String comunidadeOrigem = comunidadePorNo.get(origem.getKey());
            for (Map.Entry<String, Double> destino : origem.getValue().entrySet()) {
                String comunidadeDestino = comunidadePorNo.get(destino.getKey());
                adicionarPeso(agregado, comunidadeOrigem, comunidadeDestino, destino.getValue());
            }
        }
        return agregado;
    }

    private Map<String, Set<String>> agregarMembros(
            Map<String, Set<String>> membrosOriginaisPorNo,
            Map<String, String> comunidadePorNo) {
        Map<String, Set<String>> agregados = new LinkedHashMap<>();
        for (Map.Entry<String, Set<String>> entrada : membrosOriginaisPorNo.entrySet()) {
            String comunidade = comunidadePorNo.get(entrada.getKey());
            agregados.computeIfAbsent(comunidade, ignorada -> new LinkedHashSet<>())
                    .addAll(entrada.getValue());
        }
        return agregados;
    }

    private Map<String, Map<String, Double>> copiarGrafo(Map<String, Map<String, Double>> adjacencias) {
        Map<String, Map<String, Double>> copia = new LinkedHashMap<>();
        adjacencias.forEach((id, vizinhos) -> copia.put(id, new LinkedHashMap<>(vizinhos)));
        return copia;
    }

    private void adicionarPeso(Map<String, Map<String, Double>> adjacencias,
                               String origem, String destino, double peso) {
        double soma = adjacencias.get(origem).getOrDefault(destino, 0.0) + peso;
        if (!Double.isFinite(soma)) {
            throw new IllegalArgumentException("A soma dos pesos das arestas excede o limite numérico.");
        }
        adjacencias.get(origem).put(destino, soma);
    }

    private double ganhoModularidade(double pesoInterno, double grauVertice,
                                      double pesoComunidade, double pesoTotal) {
        return pesoInterno - grauVertice * pesoComunidade / (2.0 * pesoTotal);
    }

    private List<Comunidade> agruparComunidades(List<Vertice> vertices, Map<String, String> comunidadePorVertice) {
        Map<String, List<Vertice>> grupos = new LinkedHashMap<>();
        for (Vertice vertice : vertices) {
            grupos.computeIfAbsent(comunidadePorVertice.get(vertice.getId()), chave -> new ArrayList<>())
                    .add(vertice);
        }
        List<List<Vertice>> ordenados = new ArrayList<>(grupos.values());
        ordenados.forEach(grupo -> grupo.sort(Comparator.comparing(v -> v.getEntidade().getNome(),
                String.CASE_INSENSITIVE_ORDER)));
        ordenados.sort(Comparator.comparing((List<Vertice> grupo) -> grupo.get(0).getEntidade().getNome(),
                String.CASE_INSENSITIVE_ORDER).thenComparing(grupo -> grupo.get(0).getId()));

        List<Comunidade> resultado = new ArrayList<>();
        for (int i = 0; i < ordenados.size(); i++) {
            resultado.add(new Comunidade(i + 1, ordenados.get(i)));
        }
        return resultado;
    }

    private List<OportunidadeParceria> identificarOportunidades(
            List<Vertice> vertices,
            Map<String, Vertice> verticesPorId,
            Map<String, Map<String, Double>> adjacencias,
            Map<String, String> comunidadePorVertice,
            int limite) {
        Map<String, AcumuladorOportunidade> acumuladas = new HashMap<>();
        for (Vertice intermediario : vertices) {
            List<String> vizinhos = new ArrayList<>(adjacencias.get(intermediario.getId()).keySet());
            for (int i = 0; i < vizinhos.size(); i++) {
                String primeiro = vizinhos.get(i);
                for (int j = i + 1; j < vizinhos.size(); j++) {
                    String segundo = vizinhos.get(j);
                    Vertice primeiroVertice = verticesPorId.get(primeiro);
                    Vertice segundoVertice = verticesPorId.get(segundo);
                    if (!eEntidadeDeParceria(primeiroVertice) || !eEntidadeDeParceria(segundoVertice)) continue;
                    if (comunidadePorVertice.get(primeiro).equals(comunidadePorVertice.get(segundo))) continue;
                    if (adjacencias.get(primeiro).containsKey(segundo)) continue;

                    String idMenor = primeiro.compareTo(segundo) < 0 ? primeiro : segundo;
                    String idMaior = primeiro.compareTo(segundo) < 0 ? segundo : primeiro;
                    String chave = idMenor + "|" + idMaior;
                    double suporte = Math.min(adjacencias.get(primeiro).get(intermediario.getId()),
                            adjacencias.get(segundo).get(intermediario.getId()));
                        acumuladas.computeIfAbsent(chave,
                                ignorada -> new AcumuladorOportunidade(
                                    verticesPorId.get(idMenor), verticesPorId.get(idMaior)))
                            .adicionar(intermediario, suporte);
                }
            }
        }

        List<OportunidadeParceria> resultado = new ArrayList<>();
        for (AcumuladorOportunidade acumulada : acumuladas.values()) {
            resultado.add(new OportunidadeParceria(acumulada.origem, acumulada.destino,
                    new ArrayList<>(acumulada.intermediarios), acumulada.forca));
        }
        resultado.sort(Comparator.comparingDouble(OportunidadeParceria::forca).reversed()
                .thenComparing(o -> o.origem().getEntidade().getNome(), String.CASE_INSENSITIVE_ORDER)
                .thenComparing(o -> o.destino().getEntidade().getNome(), String.CASE_INSENSITIVE_ORDER));
        if (resultado.size() > limite) return List.copyOf(resultado.subList(0, limite));
        return List.copyOf(resultado);
    }

    private boolean eEntidadeDeParceria(Vertice vertice) {
        return vertice.getEntidade() instanceof Empresa
                || vertice.getEntidade() instanceof Laboratorio
                || vertice.getEntidade() instanceof Pesquisador;
    }

    private final class AcumuladorOportunidade {
        private final Vertice origem;
        private final Vertice destino;
        private final Set<Vertice> intermediarios = new LinkedHashSet<>();
        private double forca;

        private AcumuladorOportunidade(Vertice origem, Vertice destino) {
            this.origem = origem;
            this.destino = destino;
        }

        private void adicionar(Vertice intermediario, double suporte) {
            intermediarios.add(intermediario);
            forca += suporte;
        }
    }

    public record Comunidade(int id, List<Vertice> membros) {
        public Comunidade {
            membros = List.copyOf(membros);
        }
    }

    public record OportunidadeParceria(Vertice origem, Vertice destino,
                                       List<Vertice> intermediarios, double forca) {
        public OportunidadeParceria {
            intermediarios = List.copyOf(intermediarios);
        }
    }

    public record Resultado(List<Comunidade> comunidades, List<OportunidadeParceria> oportunidades) {
        public Resultado {
            comunidades = List.copyOf(comunidades);
            oportunidades = List.copyOf(oportunidades);
        }

        private Comunidade comunidadeDaEntidade(Vertice vertice) {
            for (Comunidade comunidade : comunidades) {
                if (comunidade.membros().stream()
                        .anyMatch(membro -> membro.getId().equals(vertice.getId()))) {
                    return comunidade;
                }
            }
            throw new IllegalArgumentException("A entidade não pertence a nenhuma comunidade.");
        }

        public String gerarRelatorio() {
            StringBuilder relatorio = new StringBuilder("Relatório de comunidades\n");
            relatorio.append("Total de comunidades: ").append(comunidades.size()).append('\n');
            for (Comunidade comunidade : comunidades) {
                relatorio.append("\nComunidade ").append(comunidade.id())
                        .append(" ( ").append(comunidade.membros().size()).append(" entidades )\n");
                for (Vertice membro : comunidade.membros()) {
                    relatorio.append("- ").append(membro.getEntidade().getNome())
                            .append(" (").append(membro.getTipo()).append(")\n");
                }
            }
            relatorio.append("\nOportunidades de parceria: ").append(oportunidades.size()).append('\n');
            for (OportunidadeParceria oportunidade : oportunidades) {
                relatorio.append("- ").append(oportunidade.origem().getEntidade().getNome())
                        .append(" (Comunidade ").append(comunidadeDaEntidade(oportunidade.origem()).id()).append(")")
                        .append(" <-> ").append(oportunidade.destino().getEntidade().getNome())
                        .append(" (Comunidade ").append(comunidadeDaEntidade(oportunidade.destino()).id()).append(")")
                        .append(" | força: ").append(String.format(java.util.Locale.ROOT, "%.2f", oportunidade.forca()))
                        .append(" | intermediários: ");
                for (int i = 0; i < oportunidade.intermediarios().size(); i++) {
                    if (i > 0) relatorio.append(", ");
                    relatorio.append(oportunidade.intermediarios().get(i).getEntidade().getNome());
                }
                relatorio.append('\n');
            }
            return relatorio.toString();
        }
    }
}