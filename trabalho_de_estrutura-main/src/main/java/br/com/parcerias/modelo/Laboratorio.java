package br.com.parcerias.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/** Laboratório e sua infraestrutura disponível. */
public class Laboratorio extends Entidade {
    private String instituicao;
    private final List<String> infraestrutura = new ArrayList<>();

    public Laboratorio(String nome, String instituicao) {
        super(nome);
        this.instituicao = instituicao;
    }

    public Laboratorio(UUID id, String nome, String instituicao) {
        super(id, nome);
        this.instituicao = instituicao;
    }

    public String getInstituicao() { return instituicao; }
    public void setInstituicao(String instituicao) { this.instituicao = instituicao; }

    public void adicionarInfraestrutura(String recurso) {
        if (recurso != null && !recurso.isBlank() && !infraestrutura.contains(recurso.trim())) {
            infraestrutura.add(recurso.trim());
        }
    }

    public List<String> getInfraestrutura() { return Collections.unmodifiableList(infraestrutura); }

    public boolean possuiInfraestruturaCompativel(String requisito) {
        String termo = normalizar(requisito);
        return infraestrutura.stream().anyMatch(item -> normalizar(item).contains(termo));
    }

    @Override
    public boolean correspondePalavraChave(String palavra) {
        String termo = normalizar(palavra);
        return super.correspondePalavraChave(palavra)
                || infraestrutura.stream().anyMatch(item -> normalizar(item).contains(termo));
    }
}
