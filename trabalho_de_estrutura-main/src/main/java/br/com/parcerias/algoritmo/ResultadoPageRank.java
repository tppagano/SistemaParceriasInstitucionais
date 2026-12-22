package br.com.parcerias.algoritmo;

import br.com.parcerias.modelo.Entidade;

/**
 * Resultado da pontuação de uma entidade pelo PageRank personalizado.
 */
public class ResultadoPageRank {

    private final Entidade entidade;
    private final double pontuacao;

    public ResultadoPageRank(Entidade entidade, double pontuacao) {
        if (entidade == null) {
            throw new IllegalArgumentException("A entidade não pode ser nula.");
        }

        if (!Double.isFinite(pontuacao) || pontuacao < 0) {
            throw new IllegalArgumentException("A pontuação deve ser finita e não negativa.");
        }

        this.entidade = entidade;
        this.pontuacao = pontuacao;
    }

    public Entidade getEntidade() {
        return entidade;
    }

    public double getPontuacao() {
        return pontuacao;
    }

    @Override
    public String toString() {
        return entidade.getNome() + " - Pontuação: " + pontuacao;
    }
}
