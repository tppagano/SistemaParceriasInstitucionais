package br.com.parcerias.modelo;

import java.util.UUID;

/** Tecnologia associada a demandas, projetos e competências no grafo. */
public class Tecnologia extends Entidade {
    private String categoria;

    public Tecnologia(String nome, String categoria) {
        super(nome);
        this.categoria = categoria;
    }

    public Tecnologia(UUID id, String nome, String categoria) {
        super(id, nome);
        this.categoria = categoria;
    }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    @Override
    public boolean correspondePalavraChave(String palavra) {
        return super.correspondePalavraChave(palavra)
                || (categoria != null && normalizar(categoria).contains(normalizar(palavra)));
    }
}
