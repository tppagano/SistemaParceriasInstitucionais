package br.com.parcerias.algoritmo;

import br.com.parcerias.grafo.Relacionamento;
import br.com.parcerias.modelo.Entidade;
import java.util.List;

/** Resultado de uma busca por palavra-chave e o caminho que levou ao parceiro. */
public class ResultadoBusca {
    private final Entidade entidade;
    private final List<Relacionamento> caminho;
    private final List<Boolean> sentidosInversos;
    private final int profundidade;
    private final String explicacao;

    /** Construtor compatível com chamadas anteriores. */
    public ResultadoBusca(Entidade entidade, List<Relacionamento> caminho, String explicacao) {
        this(entidade, caminho, java.util.Collections.nCopies(caminho.size(), false), explicacao);
    }

    public ResultadoBusca(Entidade entidade, List<Relacionamento> caminho,
                          List<Boolean> sentidosInversos, String explicacao) {
        this.entidade = entidade;
        this.caminho = List.copyOf(caminho);
        this.sentidosInversos = List.copyOf(sentidosInversos);
        this.profundidade = caminho.size();
        this.explicacao = explicacao;
    }

    public Entidade getEntidade() { return entidade; }
    public List<Relacionamento> getCaminho() { return caminho; }
    public List<Boolean> getSentidosInversos() { return sentidosInversos; }
    public boolean isSentidoInverso(int indice) { return sentidosInversos.get(indice); }
    public int getProfundidade() { return profundidade; }
    public String getExplicacao() { return explicacao; }

    @Override public String toString() {
        return entidade.getNome() + " (" + entidade.getClass().getSimpleName() + ") - " + explicacao;
    }
}
