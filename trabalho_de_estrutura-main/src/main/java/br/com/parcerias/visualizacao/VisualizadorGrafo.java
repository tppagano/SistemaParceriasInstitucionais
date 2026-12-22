package br.com.parcerias.visualizacao;

import br.com.parcerias.grafo.GrafoParcerias;
import br.com.parcerias.grafo.Relacionamento;
import br.com.parcerias.grafo.Vertice;
import java.awt.Desktop;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Exporta o grafo para uma página HTML interativa e autocontida. */
public final class VisualizadorGrafo {

    public void exportarHtml(GrafoParcerias grafo, Path arquivo) throws IOException {
        Objects.requireNonNull(grafo, "O grafo não pode ser nulo.");
        Objects.requireNonNull(arquivo, "O caminho do arquivo não pode ser nulo.");

        Path destino = arquivo.toAbsolutePath().normalize();
        Path pasta = destino.getParent();
        if (pasta != null) Files.createDirectories(pasta);
        Files.writeString(destino, gerarHtml(grafo), StandardCharsets.UTF_8);
    }

    public void abrirNoNavegador(Path arquivo) throws IOException {
        Objects.requireNonNull(arquivo, "O caminho do arquivo não pode ser nulo.");
        if (!Desktop.isDesktopSupported()
                || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            throw new IOException("Este ambiente não oferece suporte para abrir o navegador.");
        }
        Desktop.getDesktop().browse(arquivo.toAbsolutePath().normalize().toUri());
    }

    private static String gerarHtml(GrafoParcerias grafo) {
        List<Vertice> vertices = grafo.obterVertices();
        Map<Vertice, Integer> indices = new HashMap<>();
        for (int i = 0; i < vertices.size(); i++) indices.put(vertices.get(i), i);

        StringBuilder dados = new StringBuilder("{\"nodes\":[");
        for (int i = 0; i < vertices.size(); i++) {
            if (i > 0) dados.append(',');
            Vertice vertice = vertices.get(i);
            dados.append("{\"id\":").append(i)
                    .append(",\"name\":").append(json(vertice.getEntidade().getNome()))
                    .append(",\"type\":").append(json(vertice.getTipo()))
                    .append(",\"degree\":").append(vertice.getGrau()).append('}');
        }
        dados.append("],\"edges\":[");
        List<Relacionamento> arestas = grafo.obterArestas();
        for (int i = 0; i < arestas.size(); i++) {
            if (i > 0) dados.append(',');
            Relacionamento aresta = arestas.get(i);
            dados.append("{\"from\":").append(indices.get(aresta.getOrigem()))
                    .append(",\"to\":").append(indices.get(aresta.getDestino()))
                    .append(",\"type\":").append(json(aresta.getTipo().toString()))
                    .append(",\"weight\":").append(aresta.getPeso()).append('}');
        }
        dados.append("]}");

        return """
                <!doctype html>
                <html lang="pt-BR">
                <head>
                  <meta charset="UTF-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <title>Visualização do grafo de parcerias</title>
                  <style>
                    * { box-sizing: border-box; }
                    body { margin: 0; background: #f3f6fb; color: #172033; font: 15px system-ui, sans-serif; }
                    header { padding: 18px 24px; background: #172554; color: white; }
                    h1 { margin: 0 0 5px; font-size: 21px; }
                    header p { margin: 0; opacity: .8; }
                    #info { min-height: 48px; padding: 12px 24px; background: white; border-bottom: 1px solid #dbe2ef; }
                    #canvas { display: block; width: 100vw; height: calc(100vh - 116px); min-height: 360px; cursor: grab; touch-action: none; }
                    #canvas.dragging { cursor: grabbing; }
                    .edge { stroke: #94a3b8; stroke-width: 1.8; marker-end: url(#arrow); }
                    .edge-label { fill: #475569; font-size: 11px; text-anchor: middle; paint-order: stroke; stroke: #f3f6fb; stroke-width: 4px; stroke-linejoin: round; pointer-events: none; }
                    .node circle { stroke: white; stroke-width: 3px; filter: drop-shadow(0 2px 3px #64748b66); }
                    .node text { text-anchor: middle; fill: #172033; font-size: 12px; font-weight: 600; pointer-events: none; }
                    .node { cursor: pointer; }
                    .node.selected circle { stroke: #f59e0b; stroke-width: 5px; }
                    .legend { padding: 10px 24px; color: #64748b; font-size: 12px; }
                  </style>
                </head>
                <body>
                  <header><h1>Grafo de parcerias</h1><p id="summary"></p></header>
                  <div id="info">Clique em um vértice para ver detalhes. Arraste vértices ou o fundo; use a roda do mouse para zoom.</div>
                  <svg id="canvas" viewBox="0 0 1200 760" role="img" aria-label="Grafo interativo de parcerias">
                    <defs><marker id="arrow" markerWidth="10" markerHeight="8" refX="8" refY="4" orient="auto"><path d="M0,0 L10,4 L0,8 z" fill="#94a3b8"></path></marker></defs>
                    <g id="edges"></g><g id="nodes"></g>
                  </svg>
                  <div class="legend">Relacionamentos direcionados; a espessura visual é constante e o peso aparece ao selecionar a ligação.</div>
                  <script>
                    const graph = __DATA__;
                    const svg = document.getElementById('canvas');
                    const edgeLayer = document.getElementById('edges');
                    const nodeLayer = document.getElementById('nodes');
                    const info = document.getElementById('info');
                    const ns = 'http://www.w3.org/2000/svg';
                    const width = 1200, height = 760;
                    const colors = ['#2563eb','#059669','#7c3aed','#ea580c','#0891b2','#be123c','#4f46e5'];
                    const positions = graph.nodes.map((node, i) => {
                      const angle = 2 * Math.PI * i / Math.max(graph.nodes.length, 1) - Math.PI / 2;
                      const radius = Math.min(290, 100 + graph.nodes.length * 13);
                      return {x: width / 2 + radius * Math.cos(angle), y: height / 2 + radius * Math.sin(angle)};
                    });
                    document.getElementById('summary').textContent =
                      graph.nodes.length + ' vértices · ' + graph.edges.length + ' relacionamentos';
                    const edgeElements = graph.edges.map((edge) => {
                      const line = document.createElementNS(ns, 'line');
                      line.setAttribute('class', 'edge');
                      edgeLayer.appendChild(line);
                      const label = document.createElementNS(ns, 'text');
                      label.setAttribute('class', 'edge-label');
                      label.textContent = edge.type + ' · ' + Number(edge.weight).toFixed(2);
                      edgeLayer.appendChild(label);
                      line.addEventListener('click', () => {
                        const a = graph.nodes[edge.from], b = graph.nodes[edge.to];
                        info.textContent = a.name + ' → ' + b.name + ' | ' + edge.type + ' | peso: ' + edge.weight;
                      });
                      return {line, label, edge};
                    });
                    const nodeElements = graph.nodes.map((node, i) => {
                      const group = document.createElementNS(ns, 'g');
                      group.setAttribute('class', 'node');
                      group.dataset.id = i;
                      const circle = document.createElementNS(ns, 'circle');
                      circle.setAttribute('r', String(Math.min(25, 16 + Math.sqrt(node.degree) * 2)));
                      circle.setAttribute('fill', colors[i % colors.length]);
                      const label = document.createElementNS(ns, 'text');
                      label.setAttribute('y', '42');
                      label.textContent = node.name.length > 24 ? node.name.slice(0, 22) + '…' : node.name;
                      const title = document.createElementNS(ns, 'title');
                      title.textContent = node.name + ' (' + node.type + ')';
                      group.append(circle, label, title);
                      nodeLayer.appendChild(group);
                      group.addEventListener('click', (event) => {
                        if (group.dataset.moved === 'true') return;
                        nodeLayer.querySelectorAll('.selected').forEach(el => el.classList.remove('selected'));
                        group.classList.add('selected');
                        info.textContent = node.name + ' | ' + node.type + ' | grau: ' + node.degree;
                        event.stopPropagation();
                      });
                      return group;
                    });
                    function render() {
                      nodeElements.forEach((element, i) => element.setAttribute('transform',
                        'translate(' + positions[i].x + ' ' + positions[i].y + ')'));
                      edgeElements.forEach(({line, label, edge}) => {
                        const a = positions[edge.from], b = positions[edge.to];
                        line.setAttribute('x1', a.x); line.setAttribute('y1', a.y);
                        line.setAttribute('x2', b.x); line.setAttribute('y2', b.y);
                        label.setAttribute('x', (a.x + b.x) / 2);
                        label.setAttribute('y', (a.y + b.y) / 2 - 5);
                      });
                    }
                    render();
                    let active = null, start = null, moved = false;
                    svg.addEventListener('pointerdown', event => {
                      const point = svg.createSVGPoint(); point.x = event.clientX; point.y = event.clientY;
                      const p = point.matrixTransform(svg.getScreenCTM().inverse());
                      const group = event.target.closest('.node');
                      active = group ? {kind: 'node', id: Number(group.dataset.id)} :
                        {kind: 'pan', box: svg.viewBox.baseVal, x: p.x, y: p.y, originalX: svg.viewBox.baseVal.x, originalY: svg.viewBox.baseVal.y};
                      start = {x: event.clientX, y: event.clientY}; moved = false;
                      if (group) group.dataset.moved = 'false';
                      svg.setPointerCapture(event.pointerId);
                      svg.classList.add('dragging');
                    });
                    svg.addEventListener('pointermove', event => {
                      if (!active) return;
                      if (Math.abs(event.clientX - start.x) + Math.abs(event.clientY - start.y) > 3) moved = true;
                      if (active.kind === 'node') {
                        const point = svg.createSVGPoint(); point.x = event.clientX; point.y = event.clientY;
                        const p = point.matrixTransform(svg.getScreenCTM().inverse());
                        positions[active.id] = {x: p.x, y: p.y};
                        nodeElements[active.id].dataset.moved = String(moved);
                        render();
                      } else if (moved) {
                        const box = active.box;
                        const scale = box.width / svg.clientWidth;
                        box.x = active.originalX - (event.clientX - start.x) * scale;
                        box.y = active.originalY - (event.clientY - start.y) * scale;
                      }
                    });
                    function finish(event) {
                      active = null; svg.classList.remove('dragging');
                      if (event.pointerId !== undefined && svg.hasPointerCapture(event.pointerId)) svg.releasePointerCapture(event.pointerId);
                    }
                    svg.addEventListener('pointerup', finish);
                    svg.addEventListener('pointercancel', finish);
                    svg.addEventListener('wheel', event => {
                      event.preventDefault();
                      const box = svg.viewBox.baseVal;
                      const factor = event.deltaY < 0 ? 0.9 : 1.1;
                      const cx = box.x + box.width / 2, cy = box.y + box.height / 2;
                      box.width *= factor; box.height *= factor;
                      box.x = cx - box.width / 2; box.y = cy - box.height / 2;
                    }, {passive: false});
                  </script>
                </body>
                </html>
                """.replace("__DATA__", dados.toString());
    }

    private static String json(String valor) {
        StringBuilder resultado = new StringBuilder("\"");
        for (int i = 0; i < valor.length(); i++) {
            char caractere = valor.charAt(i);
            switch (caractere) {
                case '"' -> resultado.append("\\\"");
                case '\\' -> resultado.append("\\\\");
                case '\b' -> resultado.append("\\b");
                case '\f' -> resultado.append("\\f");
                case '\n' -> resultado.append("\\n");
                case '\r' -> resultado.append("\\r");
                case '\t' -> resultado.append("\\t");
                case '<' -> resultado.append("\\u003c");
                case '>' -> resultado.append("\\u003e");
                case '&' -> resultado.append("\\u0026");
                case '\u2028' -> resultado.append("\\u2028");
                case '\u2029' -> resultado.append("\\u2029");
                default -> {
                    if (caractere < 0x20) {
                        resultado.append(String.format("\\u%04x", (int) caractere));
                    } else {
                        resultado.append(caractere);
                    }
                }
            }
        }
        return resultado.append('"').toString();
    }
}
