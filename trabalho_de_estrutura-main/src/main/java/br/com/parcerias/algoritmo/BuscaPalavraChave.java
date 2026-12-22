package br.com.parcerias.algoritmo;

import br.com.parcerias.grafo.GrafoParcerias;
import br.com.parcerias.grafo.Relacionamento;
import br.com.parcerias.grafo.Vertice;
import br.com.parcerias.modelo.DemandaTecnologica;
import br.com.parcerias.modelo.Entidade;
import br.com.parcerias.modelo.Laboratorio;
import br.com.parcerias.modelo.Pesquisador;
import java.text.Normalizer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/** Busca pesquisadores e laboratórios por palavra-chave usando BFS tradicional ou ponderada. */
public class BuscaPalavraChave {

    /** Busca tradicional por demanda (mantida como comportamento padrão). */
    public List<ResultadoBusca> buscarPorDemanda(DemandaTecnologica demanda, GrafoParcerias grafo) {
        return buscarPorDemanda(demanda, grafo, false);
    }

    /** Permite escolher BFS tradicional (false) ou BFS ponderada (true). */
    public List<ResultadoBusca> buscarPorDemanda(DemandaTecnologica demanda, GrafoParcerias grafo,
                                                  boolean buscaPonderada) {
        if (demanda == null || grafo == null) {
            throw new IllegalArgumentException("Demanda e grafo são obrigatórios.");
        }
        List<ResultadoBusca> resultados = new ArrayList<>();
        for (String palavra : demanda.getPalavrasChave()) {
            for (ResultadoBusca resultado : buscarPorPalavraChave(palavra, grafo, buscaPonderada)) {
                if (resultados.stream().noneMatch(r -> r.getEntidade().equals(resultado.getEntidade()))) {
                    resultados.add(resultado);
                }
            }
        }
        resultados.sort(Comparator.comparingInt(ResultadoBusca::getProfundidade));
        return resultados;
    }

    /** Busca por palavra-chave usando BFS tradicional como padrão. */
    public List<ResultadoBusca> buscarPorPalavraChave(String palavra, GrafoParcerias grafo) {
        return buscarPorPalavraChave(palavra, grafo, false);
    }

    /**
     * @param buscaPonderada false para BFS tradicional; true para BFS ponderada
     * @param considerarEntradaESaida true para explorar arestas nos dois sentidos
     */
    public List<ResultadoBusca> buscarPorPalavraChave(String palavra, GrafoParcerias grafo,
                                                       boolean buscaPonderada,
                                                       boolean considerarEntradaESaida) {
        if (palavra == null || palavra.isBlank() || grafo == null) {
            throw new IllegalArgumentException("Palavra-chave e grafo são obrigatórios.");
        }

        String termo = normalizar(palavra);
        List<Vertice> origens = new ArrayList<>();
        List<Vertice> correspondenciasDiretasDeParceiros = new ArrayList<>();
        for (Vertice vertice : grafo.obterVertices()) {
            Entidade entidade = vertice.getEntidade();
            if (!entidade.correspondePalavraChave(termo)) continue;
            if (ehParceiro(entidade)) correspondenciasDiretasDeParceiros.add(vertice);
            else origens.add(vertice);
        }
        if (origens.isEmpty()) origens.addAll(correspondenciasDiretasDeParceiros);

        Map<Entidade, ResultadoBusca> melhoresResultados = new LinkedHashMap<>();
        for (Vertice origem : origens) {
            executarBuscaEmLargura(origem, palavra, grafo, melhoresResultados,
                    buscaPonderada, considerarEntradaESaida);
        }
        List<ResultadoBusca> resultados = new ArrayList<>(melhoresResultados.values());
        resultados.sort(Comparator.comparingInt(ResultadoBusca::getProfundidade));
        return resultados;
    }

    /** Sobrecarga simples para selecionar somente o modo tradicional ou ponderado. */
    public List<ResultadoBusca> buscarPorPalavraChave(String palavra, GrafoParcerias grafo,
                                                       boolean buscaPonderada) {
        return buscarPorPalavraChave(palavra, grafo, buscaPonderada, true);
    }

    private void executarBuscaEmLargura(Vertice origem, String palavra, GrafoParcerias grafo,
            Map<Entidade, ResultadoBusca> melhoresResultados, boolean buscaPonderada,
            boolean considerarEntradaESaida) {
        Queue<Vertice> fila = new ArrayDeque<>();
        Set<Vertice> visitados = new HashSet<>();
        Map<Vertice, PassoAnterior> predecessores = new HashMap<>();
        fila.add(origem);
        visitados.add(origem);

        while (!fila.isEmpty()) {
            Vertice atual = fila.poll();
            Entidade entidadeAtual = atual.getEntidade();
            if (ehParceiro(entidadeAtual)) {
                List<Relacionamento> caminho = reconstruirCaminho(origem, atual, predecessores);
                List<Boolean> sentidos = reconstruirSentidos(origem, atual, predecessores);
                String explicacao = "Termo '" + palavra + "' relacionado ao vértice '"
                        + origem.getEntidade().getNome() + "'; parceiro alcançado por "
                        + caminho.size() + " relacionamento(s) via BFS "
                        + (buscaPonderada ? "ponderada" : "tradicional") + ".";
                ResultadoBusca novo = new ResultadoBusca(entidadeAtual, caminho, sentidos, explicacao);
                ResultadoBusca anterior = melhoresResultados.get(entidadeAtual);
                if (anterior == null || novo.getProfundidade() < anterior.getProfundidade()) {
                    melhoresResultados.put(entidadeAtual, novo);
                }
            }

            List<Relacionamento> relacionamentos = new ArrayList<>(considerarEntradaESaida
                    ? grafo.obterRelacionamentosConectados(atual)
                    : grafo.obterRelacionamentosSaindo(atual));
            if (buscaPonderada) {
                relacionamentos.sort(Comparator.comparingDouble(Relacionamento::getPeso).reversed());
            }
            for (Relacionamento aresta : relacionamentos) {
                boolean inverso = aresta.getDestino() == atual;
                Vertice vizinho = inverso ? aresta.getOrigem() : aresta.getDestino();
                if (inverso && !considerarEntradaESaida) continue;
                if (visitados.add(vizinho)) {
                    predecessores.put(vizinho, new PassoAnterior(atual, aresta, inverso));
                    fila.add(vizinho);
                }
            }
        }
    }

    private boolean ehParceiro(Entidade entidade) {
        return entidade instanceof Pesquisador || entidade instanceof Laboratorio;
    }

    private List<Relacionamento> reconstruirCaminho(Vertice origem, Vertice destino,
                                                     Map<Vertice, PassoAnterior> predecessores) {
        List<Relacionamento> caminho = new ArrayList<>();
        Vertice atual = destino;
        while (!atual.equals(origem)) {
            PassoAnterior passo = predecessores.get(atual);
            if (passo == null) return Collections.emptyList();
            caminho.add(passo.relacionamento());
            atual = passo.anterior();
        }
        Collections.reverse(caminho);
        return caminho;
    }

    private List<Boolean> reconstruirSentidos(Vertice origem, Vertice destino,
                                               Map<Vertice, PassoAnterior> predecessores) {
        List<Boolean> sentidos = new ArrayList<>();
        Vertice atual = destino;
        while (!atual.equals(origem)) {
            PassoAnterior passo = predecessores.get(atual);
            if (passo == null) return Collections.emptyList();
            sentidos.add(passo.sentidoInverso());
            atual = passo.anterior();
        }
        Collections.reverse(sentidos);
        return sentidos;
    }

    private record PassoAnterior(Vertice anterior, Relacionamento relacionamento, boolean sentidoInverso) {}

    /** Normaliza maiúsculas/minúsculas e remove acentos para comparar termos. */
    public static String normalizar(String texto) {
        if (texto == null) return "";
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).trim();
    }
}
