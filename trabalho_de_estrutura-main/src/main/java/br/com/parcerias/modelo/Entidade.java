package br.com.parcerias.modelo;

import java.util.Objects;
import java.util.UUID;

/** Classe base das entidades que podem ser representadas como vértices do grafo. */
public abstract class Entidade {
    private final UUID id;
    private String nome;

    protected Entidade(String nome) {
        this(UUID.randomUUID(), nome);
    }

    protected Entidade(UUID id, String nome) {
        this.id = Objects.requireNonNull(id, "O id não pode ser nulo.");
        setNome(nome);
    }

    public UUID getId() { return id; }
    public String getNome() { return nome; }

    public final void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome não pode ser vazio.");
        }
        this.nome = nome.trim();
    }

    /** Texto que descreve os conhecimentos/termos associados à entidade. */
    public boolean correspondePalavraChave(String palavra) {
        return normalizar(nome).contains(normalizar(palavra));
    }

    protected static String normalizar(String texto) {
        if (texto == null) return "";
        String semAcentos = java.text.Normalizer.normalize(texto, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return semAcentos.toLowerCase(java.util.Locale.ROOT).trim();
    }

    @Override
    public final boolean equals(Object objeto) {
        if (this == objeto) return true;
        if (!(objeto instanceof Entidade outra)) return false;
        return id.equals(outra.id);
    }

    @Override
    public final int hashCode() { return id.hashCode(); }

    @Override
    public String toString() { return getClass().getSimpleName() + "{" + nome + "}"; }
}
