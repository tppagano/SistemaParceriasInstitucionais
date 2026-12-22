package br.com.parcerias.repositorio;

import br.com.parcerias.grafo.TipoRelacionamento;

/** Relação cadastrada entre duas entidades (guardada pelos ids), usada para montar o grafo. */
public record Ligacao(String origemId, String destinoId, TipoRelacionamento tipo, double peso) { }