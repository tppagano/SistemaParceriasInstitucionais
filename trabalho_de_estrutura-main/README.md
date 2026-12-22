# Apoio BFS/DFS — Sistema de Parcerias

Implementação em Java puro, sem JGraphT, baseada na ideia do diagrama: grafo heterogêneo, vértices com arestas de entrada/saída, arestas direcionadas com tipo e peso e listas de adjacência tipadas.

## Pacotes
- `modelo`: Entidade, Empresa, Pesquisador, Laboratorio, DemandaTecnologica, Competencia, AreaConhecimento e Tecnologia.
- `grafo`: GrafoParcerias, Vertice, Relacionamento e TipoRelacionamento.
- `algoritmo`: BFS, DFS, buscas ponderadas, busca por palavra-chave, caminhos entre entidades, similaridade de Jaccard e detecção de comunidades.
- `gerador`: geração de dados sintéticos reproduzíveis por semente.
- `repositorio`: cadastros tipados e persistência CSV.
- `visualizacao`: exportação do grafo interativo para HTML.

## Compilar
A partir da pasta que contém `src`:

```bash
javac -encoding UTF-8 -d out $(find src/main/java -name "*.java")
```

No Windows PowerShell, uma alternativa é abrir o projeto na IDE e compilar os arquivos do pacote `br.com.parcerias`.

## Exemplo mínimo de montagem do grafo

```java
Empresa empresa = new Empresa("Empresa Tech", "Indústria", "Médio porte");
DemandaTecnologica demanda = new DemandaTecnologica(
    "Inspeção industrial", "Sistema de visão computacional para inspeção industrial");
demanda.adicionarPalavraChave("visão computacional");
demanda.adicionarPalavraChave("processamento de imagens");
empresa.cadastrarDemanda(demanda);

Pesquisador pesquisador = new Pesquisador("João Silva", "UFRB", "Inteligência Artificial");
pesquisador.adicionarCompetencia("Visão computacional");
Laboratorio laboratorio = new Laboratorio("Laboratório de IA", "UFRB");
laboratorio.adicionarInfraestrutura("Câmeras industriais");

GrafoParcerias grafo = new GrafoParcerias();
grafo.adicionarRelacionamento(empresa, demanda, TipoRelacionamento.APRESENTA_DEMANDA, 1.0);
// As arestas abaixo representam a navegação a partir da demanda até os candidatos.
grafo.adicionarRelacionamento(demanda, pesquisador, TipoRelacionamento.RELACIONADA_A, 1.0);
grafo.adicionarRelacionamento(pesquisador, laboratorio, TipoRelacionamento.COLABORA_COM, 1.0);

BuscaLargura bfs = new BuscaLargura();
System.out.println("BFS: " + bfs.executar(grafo, empresa));

BuscaProfundidade dfs = new BuscaProfundidade();
System.out.println("DFS: " + dfs.executar(grafo, empresa));

BuscaLarguraPonderada bfsPonderada = new BuscaLarguraPonderada();
System.out.println("BFS ponderada: " + bfsPonderada.executar(grafo, empresa));

BuscaProfundidadePonderada dfsPonderada = new BuscaProfundidadePonderada();
System.out.println("DFS ponderada: " + dfsPonderada.executar(grafo, empresa));

BuscaPalavraChave busca = new BuscaPalavraChave();
for (ResultadoBusca resultado : busca.buscarPorDemanda(demanda, grafo)) {
    System.out.println(resultado);
    resultado.getCaminho().forEach(System.out::println);
}
```

## Observações importantes
1. As arestas são direcionadas (`origem -> destino`). As quatro modalidades de percurso consideram, por padrão, arestas de entrada e saída. Quando uma aresta é percorrida no sentido inverso ao cadastro, o resultado registra esse sentido sem alterar a direção original da aresta. Também é possível chamar os métodos com `considerarEntradaESaida = false` para percorrer somente arestas de saída.
2. BFS e DFS tradicionais não usam o peso para decidir a ordem de visitação. `BuscaLarguraPonderada` ordena os vizinhos conectados pelo maior peso antes de enfileirá-los, mantendo a exploração por níveis. `BuscaProfundidadePonderada` ordena os vizinhos pelo maior peso antes da chamada recursiva, aprofundando primeiro o ramo de maior peso imediato. Essas versões não calculam o melhor caminho global nem somam pesos ao longo do caminho.
3. A busca por palavra-chave começa no vértice da demanda, percorre arestas de saída usando BFS e retorna pesquisadores/laboratórios alcançáveis que também tenham correspondência textual nas competências, linha de pesquisa ou infraestrutura.
4. `Vertice` e `Relacionamento` correspondem conceitualmente a `Vertice` e `Aresta` do diagrama; `GrafoParcerias` é o nome adotado no código para o componente `GrafoHeterogeneo`.
5. `Competencia`, `AreaConhecimento` e `Tecnologia` foram incluídas como vértices de apoio porque aparecem no diagrama e são úteis para formar caminhos temáticos. Classes como `Projeto`, `RepositorioDados` e o motor completo de recomendação permanecem fora desta implementação e não fazem parte desta etapa.

## Executar o teste pronto

Foi incluída a classe `br.com.parcerias.TesteBfsDfs`, que monta um cenário sintético com empresa, demanda, competência, área de conhecimento, pesquisador e laboratório. Ela executa BFS, DFS, BFS ponderada, DFS ponderada e busca por palavra-chave.

### Usando terminal (Windows PowerShell)
Na raiz da pasta extraída, execute:

```powershell
New-Item -ItemType Directory -Force out
$arquivos = Get-ChildItem -Path src\main\java -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $arquivos
java -cp out br.com.parcerias.TesteBfsDfs
```

### Usando o projeto Maven existente
Copie as pastas `modelo`, `grafo` e `algoritmo`, além de `TesteBfsDfs.java`, para os pacotes correspondentes em `src/main/java`. Na raiz do projeto Maven:

```powershell
mvn clean compile
mvn org.codehaus.mojo:exec-maven-plugin:3.5.0:java "-Dexec.mainClass=br.com.parcerias.TesteBfsDfs"
```

Se o projeto já tiver uma classe `Main`, não é necessário substituí-la: o teste é uma classe separada.

### Resultado esperado
- BFS visita primeiro os vértices por níveis.
- DFS aprofunda um caminho antes de voltar.
- BFS ponderada mantém os níveis, priorizando o maior peso entre vizinhos do mesmo vértice.
- DFS ponderada aprofunda primeiro o vizinho de maior peso.
- As versões padrão percorrem arestas de entrada e saída; empates de peso mantêm a ordem de adjacência fornecida pelo grafo.
- A busca por palavra-chave deve encontrar João Silva e Laboratório de IA, mostrando os relacionamentos do caminho.
- O resumo deve informar 6 vértices e 5 arestas.

## Busca por palavra-chave: modo tradicional ou ponderado

A opção 4 do menu solicita a palavra-chave e permite escolher:

1. **BFS tradicional**: mantém a ordem original dos relacionamentos e prioriza menor distância.
2. **BFS ponderada**: mantém a fila FIFO e ordena os relacionamentos incidentes pelo maior peso antes de enfileirar os vizinhos de cada vértice.

As duas modalidades consideram relacionamentos de entrada e saída. Quando uma aresta é percorrida no sentido inverso ao cadastro, o resultado informa a orientação efetivamente percorrida, sem alterar a direção original armazenada no grafo.

A busca ponderada continua sendo BFS: o peso altera a ordem entre vizinhos do mesmo nível, mas não faz um vértice mais distante ultrapassar um vértice de nível anterior. A ordenação final dos parceiros continua priorizando a menor profundidade; entre parceiros de mesma profundidade, prevalece a ordem de descoberta.

## Similaridade de Jaccard e visualização HTML

O menu principal também oferece:

- **17 - Similaridade detalhada:** escolhe dois vértices e exibe seus vizinhos, a interseção, a união e o índice de Jaccard. Relacionamentos de entrada e saída contam como adjacências; vizinhos repetidos são contados uma única vez.
- **18 - Ranking de similaridade:** escolhe um vértice de referência, permite filtrar candidatos por tipo e definir um limite de resultados. ENTER mantém todos os tipos ou todos os resultados. A referência não aparece entre os candidatos.
- **19 - Exportar visualização HTML:** gera `grafo_parcerias.html` por padrão, ou o caminho informado. O arquivo é autocontido, mostra vértices e relacionamentos direcionados e permite selecionar e arrastar vértices, mover o grafo e aplicar zoom. A abertura no navegador padrão é opcional.

Para executar, compile o projeto e inicie `br.com.parcerias.Main`, depois selecione a opção desejada. O cálculo define similaridade como `|vizinhos(A) ∩ vizinhos(B)| / |vizinhos(A) ∪ vizinhos(B)|`; quando a união está vazia, retorna `0`.


## Opções do menu

O menu principal oferece as opções 1 a 20:
- **1–7:** BFS, DFS, ambas as buscas, busca por palavra-chave, exibição do grafo e buscas ponderadas.
- **8–12:** adicionar/remover vértices e relacionamentos e atualizar o peso de um relacionamento.
- **13–16:** gerar dados sintéticos, salvar/carregar cadastros em CSV e encontrar caminhos entre entidades.
- **17–18:** similaridade de Jaccard detalhada e ranking de vértices similares.
- **19:** exportar a visualização interativa do grafo para HTML.
- **20:** detectar comunidades e oportunidades de parceria.

A opção 13 substitui o grafo atualmente carregado. Salve os cadastros antes de gerar novos dados caso precise preservar o cenário atual. A persistência utiliza os arquivos `entidades.csv` e `ligacoes.csv` dentro da pasta informada no menu.
