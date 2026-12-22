package br.com.parcerias.modelo;

import java.util.UUID;

/** Área que agrupa/classifica competências, conforme o diagrama. */
public class AreaConhecimento extends Entidade {
    private String codigo;

    public AreaConhecimento(String codigo, String nome) {
        super(nome);
        this.codigo = codigo;
    }

    public AreaConhecimento(UUID id, String codigo, String nome) {
        super(id, nome);
        this.codigo = codigo;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
}
