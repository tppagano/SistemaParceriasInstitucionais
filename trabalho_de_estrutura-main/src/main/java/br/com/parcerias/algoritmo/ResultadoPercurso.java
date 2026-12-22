package br.com.parcerias.algoritmo;

import br.com.parcerias.grafo.Relacionamento;
import br.com.parcerias.modelo.Entidade;
import java.util.List;

/** Guarda os dados de descoberta de um vértice durante BFS ou DFS. */
public class ResultadoPercurso {
    private final Entidade entidade;
    private final int profundidade;
    private final Entidade anterior;
    private final Relacionamento relacionamento;
    private final boolean sentidoInverso;
    private final List<Entidade> caminho;

    public ResultadoPercurso(Entidade entidade, int profundidade, Entidade anterior,
                             Relacionamento relacionamento, boolean sentidoInverso,
                             List<Entidade> caminho) {
        this.entidade = entidade;
        this.profundidade = profundidade;
        this.anterior = anterior;
        this.relacionamento = relacionamento;
        this.sentidoInverso = sentidoInverso;
        this.caminho = List.copyOf(caminho);
    }

    public Entidade getEntidade() { return entidade; }
    public int getProfundidade() { return profundidade; }
    public Entidade getAnterior() { return anterior; }
    public Relacionamento getRelacionamento() { return relacionamento; }
    public boolean isSentidoInverso() { return sentidoInverso; }
    public List<Entidade> getCaminho() { return caminho; }
}
