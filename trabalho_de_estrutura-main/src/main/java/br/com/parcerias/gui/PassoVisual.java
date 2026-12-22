package br.com.parcerias.gui;

import br.com.parcerias.grafo.Vertice;

/**
 * Um passo da animação: o vértice que deve ser pintado na tela
 * e a frase que aparece na faixa de texto embaixo da janela.
 * É o formato comum do BFS, do DFS e dos Caminhos.
 */
public record PassoVisual(Vertice vertice, String texto) {
}
