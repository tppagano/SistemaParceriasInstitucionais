package br.com.parcerias.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/** Pesquisador e seus temas/competências de pesquisa. */
public class Pesquisador extends Entidade {
    private String instituicao;
    private String linhaPesquisa;
    private final List<String> competencias = new ArrayList<>();

    public Pesquisador(String nome, String instituicao, String linhaPesquisa) {
        super(nome);
        this.instituicao = instituicao;
        this.linhaPesquisa = linhaPesquisa;
    }

    public Pesquisador(UUID id, String nome, String instituicao, String linhaPesquisa) {
        super(id, nome);
        this.instituicao = instituicao;
        this.linhaPesquisa = linhaPesquisa;
    }

    public String getInstituicao() { return instituicao; }
    public void setInstituicao(String instituicao) { this.instituicao = instituicao; }
    public String getLinhaPesquisa() { return linhaPesquisa; }
    public void setLinhaPesquisa(String linhaPesquisa) { this.linhaPesquisa = linhaPesquisa; }

    public void adicionarCompetencia(String competencia) {
        if (competencia != null && !competencia.isBlank() && !competencias.contains(competencia.trim())) {
            competencias.add(competencia.trim());
        }
    }

    public List<String> getCompetencias() { return Collections.unmodifiableList(competencias); }

    @Override
    public boolean correspondePalavraChave(String palavra) {
        String termo = normalizar(palavra);
        return super.correspondePalavraChave(palavra)
                || (linhaPesquisa != null && normalizar(linhaPesquisa).contains(termo))
                || competencias.stream().anyMatch(c -> normalizar(c).contains(termo));
    }
}
