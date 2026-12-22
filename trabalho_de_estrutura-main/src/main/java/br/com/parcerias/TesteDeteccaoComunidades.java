package br.com.parcerias;

import br.com.parcerias.algoritmo.DeteccaoComunidades;
import br.com.parcerias.grafo.GrafoParcerias;
import br.com.parcerias.grafo.TipoRelacionamento;
import br.com.parcerias.modelo.Empresa;

/** Testes executaveis para deteccao de comunidades e pesos de arestas. */
public class TesteDeteccaoComunidades {
    public static void main(String[] args) {
        testarDuasComunidadesEoportunidade();
        testarArestaComPesoZero();
        testarPesosInvalidos();
        System.out.println("Testes de deteccao de comunidades passaram.");
    }

    private static void testarDuasComunidadesEoportunidade() {
        Empresa a = empresa("A");
        Empresa b = empresa("B");
        Empresa c = empresa("C");
        Empresa d = empresa("D");
        Empresa e = empresa("E");
        Empresa f = empresa("F");

        GrafoParcerias grafo = new GrafoParcerias();
        ligar(grafo, a, b, 1.0);
        ligar(grafo, a, c, 1.0);
        ligar(grafo, b, c, 1.0);
        ligar(grafo, d, e, 1.0);
        ligar(grafo, d, f, 1.0);
        ligar(grafo, e, f, 1.0);
        ligar(grafo, c, d, 0.05);

        DeteccaoComunidades.Resultado resultado = new DeteccaoComunidades().analisar(grafo);
        exigir(resultado.comunidades().size() == 2, "Esperava duas comunidades.");
        exigir(mesmaComunidade(resultado, a, b) && mesmaComunidade(resultado, b, c),
                "A primeira triade deveria permanecer unida.");
        exigir(mesmaComunidade(resultado, d, e) && mesmaComunidade(resultado, e, f),
                "A segunda triade deveria permanecer unida.");
        exigir(!mesmaComunidade(resultado, a, d), "As duas triades deveriam ficar separadas.");
        exigir(resultado.oportunidades().stream().anyMatch(o ->
                        (o.origem().getEntidade().equals(b) && o.destino().getEntidade().equals(d))
                                || (o.origem().getEntidade().equals(d) && o.destino().getEntidade().equals(b))),
                "Esperava a oportunidade B-D, apoiada pelo vizinho C.");
        exigir(resultado.oportunidades().stream().allMatch(o ->
                        o.origem().getEntidade() instanceof Empresa
                                && o.destino().getEntidade() instanceof Empresa),
                "Oportunidades devem envolver apenas entidades elegíveis para parceria.");
        exigir(resultado.gerarRelatorio().contains("Total de comunidades: 2"),
                "O relatorio deveria informar o total de comunidades.");
        exigir(resultado.gerarRelatorio().contains("(Comunidade "),
                "O relatorio deveria informar a comunidade de cada ponta da oportunidade.");
    }

    private static void testarArestaComPesoZero() {
        GrafoParcerias grafo = new GrafoParcerias();
        ligar(grafo, empresa("Isolada A"), empresa("Isolada B"), 0.0);

        DeteccaoComunidades.Resultado resultado = new DeteccaoComunidades().analisar(grafo);
        exigir(resultado.comunidades().size() == 2, "Aresta de peso zero nao deve unir comunidades.");
        exigir(resultado.oportunidades().isEmpty(), "Nao deveria haver oportunidades sem arestas uteis.");
    }

    private static void testarPesosInvalidos() {
        verificarPesoInvalido(-1.0);
        verificarPesoInvalido(Double.NaN);
        verificarPesoInvalido(Double.POSITIVE_INFINITY);
    }

    private static void verificarPesoInvalido(double peso) {
        GrafoParcerias grafo = new GrafoParcerias();
        boolean rejeitado = false;
        try {
            ligar(grafo, empresa("Origem"), empresa("Destino"), peso);
        } catch (IllegalArgumentException esperado) {
            rejeitado = true;
        }
        exigir(rejeitado, "O grafo deve rejeitar peso negativo ou nao finito.");
    }

    private static boolean mesmaComunidade(
            DeteccaoComunidades.Resultado resultado, Empresa primeira, Empresa segunda) {
        return resultado.comunidades().stream().anyMatch(comunidade ->
                comunidade.membros().stream().anyMatch(v -> v.getEntidade().equals(primeira))
                        && comunidade.membros().stream().anyMatch(v -> v.getEntidade().equals(segunda)));
    }

    private static Empresa empresa(String nome) {
        return new Empresa(nome, "Teste", "Pequeno");
    }

    private static void ligar(GrafoParcerias grafo, Empresa origem, Empresa destino, double peso) {
        grafo.adicionarRelacionamento(origem, destino, TipoRelacionamento.COLABORA_COM, peso);
    }

    private static void exigir(boolean condicao, String mensagem) {
        if (!condicao) throw new AssertionError(mensagem);
    }
}