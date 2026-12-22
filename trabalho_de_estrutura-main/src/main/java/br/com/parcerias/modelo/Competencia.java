package br.com.parcerias.modelo;

import java.util.UUID;

/** Competência/conhecimento que pode ligar demandas a pesquisadores. */
public class Competencia extends Entidade {
    private String nivelDominio;
    private AreaConhecimento areaConhecimento;

    public Competencia(String nome, String nivelDominio) {
        super(nome);
        this.nivelDominio = nivelDominio;
    }

    public Competencia(UUID id, String nome, String nivelDominio) {
        super(id, nome);
        this.nivelDominio = nivelDominio;
    }

    public String getNivelDominio() { return nivelDominio; }
    public void setNivelDominio(String nivelDominio) { this.nivelDominio = nivelDominio; }
    public AreaConhecimento getAreaConhecimento() { return areaConhecimento; }
    public void setAreaConhecimento(AreaConhecimento areaConhecimento) { this.areaConhecimento = areaConhecimento; }
}
