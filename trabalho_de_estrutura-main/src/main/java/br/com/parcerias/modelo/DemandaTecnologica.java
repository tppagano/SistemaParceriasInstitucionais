package br.com.parcerias.modelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/** Demanda apresentada por uma empresa, com palavras-chave para orientar a busca. */
public class DemandaTecnologica extends Entidade {
    private String descricao;
    private final List<String> palavrasChave = new ArrayList<>();
    private final LocalDateTime dataCriacao;

    public DemandaTecnologica(String titulo, String descricao) {
        this(UUID.randomUUID(), titulo, descricao, LocalDateTime.now());
    }

    public DemandaTecnologica(UUID id, String titulo, String descricao, LocalDateTime dataCriacao) {
        super(id, titulo);
        this.descricao = descricao;
        this.dataCriacao = dataCriacao == null ? LocalDateTime.now() : dataCriacao;
    }

    public String getTitulo() { return getNome(); }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public LocalDateTime getDataCriacao() { return dataCriacao; }

    public void adicionarPalavraChave(String palavra) {
        if (palavra != null && !palavra.isBlank() && !palavrasChave.contains(palavra.trim())) {
            palavrasChave.add(palavra.trim());
        }
    }

    public List<String> getPalavrasChave() { return Collections.unmodifiableList(palavrasChave); }

    @Override
    public boolean correspondePalavraChave(String palavra) {
        String termo = normalizar(palavra);
        return super.correspondePalavraChave(palavra)
                || (descricao != null && normalizar(descricao).contains(termo))
                || palavrasChave.stream().anyMatch(p -> normalizar(p).contains(termo));
    }
}
