package br.com.parcerias.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/** Empresa que apresenta demandas tecnológicas. */
public class Empresa extends Entidade {
    private String setorAtuacao;
    private String porte;
    private final List<DemandaTecnologica> demandas = new ArrayList<>();

    public Empresa(String nome, String setorAtuacao, String porte) {
        super(nome);
        this.setorAtuacao = setorAtuacao;
        this.porte = porte;
    }

    public Empresa(UUID id, String nome, String setorAtuacao, String porte) {
        super(id, nome);
        this.setorAtuacao = setorAtuacao;
        this.porte = porte;
    }

    public String getSetorAtuacao() { return setorAtuacao; }
    public void setSetorAtuacao(String setorAtuacao) { this.setorAtuacao = setorAtuacao; }
    public String getPorte() { return porte; }
    public void setPorte(String porte) { this.porte = porte; }

    public void cadastrarDemanda(DemandaTecnologica demanda) {
        if (demanda == null) throw new IllegalArgumentException("A demanda não pode ser nula.");
        if (!demandas.contains(demanda)) demandas.add(demanda);
    }

    public List<DemandaTecnologica> listarDemandas() {
        return Collections.unmodifiableList(demandas);
    }

    @Override
    public boolean correspondePalavraChave(String palavra) {
        return super.correspondePalavraChave(palavra)
                || contem(setorAtuacao, palavra) || contem(porte, palavra);
    }

    private boolean contem(String texto, String palavra) {
        return texto != null && normalizar(texto).contains(normalizar(palavra));
    }
}
