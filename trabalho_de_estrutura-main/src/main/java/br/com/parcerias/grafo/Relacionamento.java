package br.com.parcerias.grafo;

import java.util.Objects;

/** Aresta direcionada: origem -> destino, com tipo e peso. */
public class Relacionamento {
    private final Vertice origem;
    private final Vertice destino;
    private final TipoRelacionamento tipo;
    private final double peso;

    public Relacionamento(Vertice origem, Vertice destino, TipoRelacionamento tipo, double peso) {
        this.origem = Objects.requireNonNull(origem, "A origem não pode ser nula.");
        this.destino = Objects.requireNonNull(destino, "O destino não pode ser nulo.");
        this.tipo = Objects.requireNonNull(tipo, "O tipo não pode ser nulo.");
        if (!Double.isFinite(peso) || peso < 0) throw new IllegalArgumentException("O peso deve ser finito e não negativo.");
        this.peso = peso;
    }

    public Vertice getOrigem() { return origem; }
    public Vertice getDestino() { return destino; }
    public TipoRelacionamento getTipo() { return tipo; }
    public double getPeso() { return peso; }

    @Override public String toString() {
        return origem.getEntidade().getNome() + " -[" + tipo + ", peso=" + peso + "]-> "
                + destino.getEntidade().getNome();
    }
}
