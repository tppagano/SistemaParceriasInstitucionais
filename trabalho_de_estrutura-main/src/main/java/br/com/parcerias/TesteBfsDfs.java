package br.com.parcerias;

import br.com.parcerias.algoritmo.BuscaLargura;
import br.com.parcerias.algoritmo.BuscaLarguraPonderada;
import br.com.parcerias.algoritmo.BuscaPalavraChave;
import br.com.parcerias.algoritmo.BuscaProfundidade;
import br.com.parcerias.algoritmo.BuscaProfundidadePonderada;
import br.com.parcerias.algoritmo.ResultadoBusca;
import br.com.parcerias.grafo.GrafoParcerias;
import br.com.parcerias.grafo.TipoRelacionamento;
import br.com.parcerias.modelo.AreaConhecimento;
import br.com.parcerias.modelo.Competencia;
import br.com.parcerias.modelo.DemandaTecnologica;
import br.com.parcerias.modelo.Empresa;
import br.com.parcerias.modelo.Laboratorio;
import br.com.parcerias.modelo.Pesquisador;

/** Classe simples para testar BFS, DFS e busca por palavra-chave. */
public class TesteBfsDfs {
    private static void imprimirOrdem(java.util.List<br.com.parcerias.algoritmo.ResultadoPercurso> percurso) {
        for (int i = 0; i < percurso.size(); i++) {
            var passo = percurso.get(i);
            String peso = passo.getRelacionamento() == null ? "origem" :
                    String.format("peso %.2f", passo.getRelacionamento().getPeso());
            System.out.printf("%d. %s (profundidade %d, %s)%n", i + 1,
                    passo.getEntidade().getNome(), passo.getProfundidade(), peso);
        }
    }

    public static void main(String[] args) {
        // 1. Criar as entidades do cenário de teste.
        Empresa empresa = new Empresa("Empresa Tech", "Indústria", "Médio porte");

        DemandaTecnologica demanda = new DemandaTecnologica(
                "Inspeção industrial",
                "Sistema de visão computacional para inspeção industrial");
        demanda.adicionarPalavraChave("visão computacional");
        demanda.adicionarPalavraChave("processamento de imagens");
        empresa.cadastrarDemanda(demanda);

        AreaConhecimento area = new AreaConhecimento("0101", "Ciência da Computação");
        Competencia competencia = new Competencia("Visão computacional", "Avançado");
        competencia.setAreaConhecimento(area);

        Pesquisador pesquisador = new Pesquisador(
                "João Silva", "UFRB", "Inteligência Artificial");
        pesquisador.adicionarCompetencia("Visão computacional");

        Laboratorio laboratorio = new Laboratorio("Laboratório de IA", "UFRB");
        laboratorio.adicionarInfraestrutura("Câmeras industriais");
        laboratorio.adicionarInfraestrutura("Computadores para processamento de imagens");

        // 2. Montar o grafo. As relações são direcionadas: origem -> destino.
        GrafoParcerias grafo = new GrafoParcerias();
        grafo.adicionarRelacionamento(empresa, demanda,
                TipoRelacionamento.APRESENTA_DEMANDA, 1.0);
        grafo.adicionarRelacionamento(demanda, competencia,
                TipoRelacionamento.EXIGE_COMPETENCIA, 1.0);
        // A ordem de inserção ajuda a visualizar a diferença entre BFS e DFS.
        grafo.adicionarRelacionamento(competencia, pesquisador,
                TipoRelacionamento.DOMINA, 0.65);
        grafo.adicionarRelacionamento(competencia, area,
                TipoRelacionamento.CLASSIFICA, 0.95);
        grafo.adicionarRelacionamento(pesquisador, laboratorio,
                TipoRelacionamento.COLABORA_COM, 0.90);

        // 3. Executar BFS e DFS a partir da empresa.
        System.out.println("========== BFS ==========");
        new BuscaLargura().imprimir(grafo, empresa);

        System.out.println("\n========== DFS ==========");
        new BuscaProfundidade().imprimir(grafo, empresa);

        System.out.println("\n========== BFS PONDERADA ==========");
        imprimirOrdem(new BuscaLarguraPonderada().executarDetalhado(grafo, empresa));

        System.out.println("\n========== DFS PONDERADA ==========");
        imprimirOrdem(new BuscaProfundidadePonderada().executarDetalhado(grafo, empresa));

        // 4. Buscar pesquisadores e laboratórios relacionados à demanda.
        System.out.println("\n===== BUSCA POR PALAVRA-CHAVE =====");
        BuscaPalavraChave busca = new BuscaPalavraChave();
        for (ResultadoBusca resultado : busca.buscarPorDemanda(demanda, grafo)) {
            System.out.println("\nCandidato: " + resultado.getEntidade().getNome());
            System.out.println("Justificativa: " + resultado.getExplicacao());
            System.out.println("Caminho encontrado:");
            resultado.getCaminho().forEach(relacionamento ->
                    System.out.println("  " + relacionamento));
        }

        System.out.println("\n===== BUSCA POR PALAVRA-CHAVE (BFS PONDERADA) =====");
        for (ResultadoBusca resultado : busca.buscarPorDemanda(demanda, grafo, true)) {
            System.out.println("\nCandidato: " + resultado.getEntidade().getNome());
            System.out.println("Justificativa: " + resultado.getExplicacao());
            for (int i = 0; i < resultado.getCaminho().size(); i++) {
                var relacionamento = resultado.getCaminho().get(i);
                boolean inverso = resultado.isSentidoInverso(i);
                String origem = (inverso ? relacionamento.getDestino() : relacionamento.getOrigem())
                        .getEntidade().getNome();
                String destino = (inverso ? relacionamento.getOrigem() : relacionamento.getDestino())
                        .getEntidade().getNome();
                System.out.printf("  %s -> %s (peso %.2f)%n", origem, destino,
                        relacionamento.getPeso());
            }
        }

        System.out.println("\n===== RESUMO DO GRAFO =====");
        System.out.println("Vértices: " + grafo.quantidadeVertices());
        System.out.println("Arestas: " + grafo.quantidadeArestas());
    }
}
