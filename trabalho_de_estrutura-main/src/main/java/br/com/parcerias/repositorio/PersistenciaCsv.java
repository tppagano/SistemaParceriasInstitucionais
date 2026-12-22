package br.com.parcerias.repositorio;

import br.com.parcerias.grafo.TipoRelacionamento;
import br.com.parcerias.modelo.AreaConhecimento;
import br.com.parcerias.modelo.Competencia;
import br.com.parcerias.modelo.DemandaTecnologica;
import br.com.parcerias.modelo.Empresa;
import br.com.parcerias.modelo.Laboratorio;
import br.com.parcerias.modelo.Pesquisador;
import br.com.parcerias.modelo.Tecnologia;
import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Grava e lê a BaseDados em dois arquivos de texto dentro de uma pasta:
 *   entidades.csv  -> TIPO;id;campos...
 *   ligacoes.csv   -> origemId;destinoId;TIPO;peso
 * Cada campo de texto é codificado (URL-encoding) para que ';' e '|' nunca quebrem a linha;
 * "~" representa null e "|" separa itens de listas.
 */
public final class PersistenciaCsv {
    public static final String ARQUIVO_ENTIDADES = "entidades.csv";
    public static final String ARQUIVO_LIGACOES = "ligacoes.csv";

    private static final String SEP = ";";
    private static final String SEP_LISTA = "|";
    private static final String NULO = "~";

    private PersistenciaCsv() { }

    public static void salvar(BaseDados base, Path pasta) throws IOException {
        Files.createDirectories(pasta);
        List<String> linhas = new ArrayList<>();
        // A ordem importa: áreas antes das competências, que apontam para elas.
        for (AreaConhecimento a : base.getAreas().listarTodos()) {
            linhas.add(juntar("AREA", a.getId(), c(a.getNome()), c(a.getCodigo())));
        }
        for (Tecnologia t : base.getTecnologias().listarTodos()) {
            linhas.add(juntar("TECNOLOGIA", t.getId(), c(t.getNome()), c(t.getCategoria())));
        }
        for (Competencia comp : base.getCompetencias().listarTodos()) {
            String areaId = comp.getAreaConhecimento() == null
                    ? NULO : comp.getAreaConhecimento().getId().toString();
            linhas.add(juntar("COMPETENCIA", comp.getId(), c(comp.getNome()),
                    c(comp.getNivelDominio()), areaId));
        }
        for (Pesquisador p : base.getPesquisadores().listarTodos()) {
            linhas.add(juntar("PESQUISADOR", p.getId(), c(p.getNome()), c(p.getInstituicao()),
                    c(p.getLinhaPesquisa()), lista(p.getCompetencias())));
        }
        for (Empresa e : base.getEmpresas().listarTodos()) {
            linhas.add(juntar("EMPRESA", e.getId(), c(e.getNome()), c(e.getSetorAtuacao()),
                    c(e.getPorte())));
        }
        for (Laboratorio l : base.getLaboratorios().listarTodos()) {
            linhas.add(juntar("LABORATORIO", l.getId(), c(l.getNome()), c(l.getInstituicao()),
                    lista(l.getInfraestrutura())));
        }
        for (DemandaTecnologica d : base.getDemandas().listarTodos()) {
            linhas.add(juntar("DEMANDA", d.getId(), c(d.getNome()), c(d.getDescricao()),
                    d.getDataCriacao().toString(), lista(d.getPalavrasChave())));
        }
        Files.write(pasta.resolve(ARQUIVO_ENTIDADES), linhas, StandardCharsets.UTF_8);

        List<String> ligacoes = new ArrayList<>();
        for (Ligacao l : base.getLigacoes()) {
            ligacoes.add(juntar(l.origemId(), l.destinoId(), l.tipo().name(),
                    Double.toString(l.peso())));
        }
        Files.write(pasta.resolve(ARQUIVO_LIGACOES), ligacoes, StandardCharsets.UTF_8);
    }

    public static BaseDados carregar(Path pasta) throws IOException {
        BaseDados base = new BaseDados();
        List<String> entidades = Files.readAllLines(pasta.resolve(ARQUIVO_ENTIDADES), StandardCharsets.UTF_8);
        for (int i = 0; i < entidades.size(); i++) {
            String linha = entidades.get(i);
            if (linha.isBlank()) continue;
            try {
                lerEntidade(base, linha.split(SEP, -1));
            } catch (RuntimeException e) {
                throw new IllegalArgumentException(ARQUIVO_ENTIDADES + ", linha " + (i + 1)
                        + ": " + e.getMessage(), e);
            }
        }
        List<String> ligacoes = Files.readAllLines(pasta.resolve(ARQUIVO_LIGACOES), StandardCharsets.UTF_8);
        for (int i = 0; i < ligacoes.size(); i++) {
            String linha = ligacoes.get(i);
            if (linha.isBlank()) continue;
            try {
                String[] f = linha.split(SEP, -1);
                boolean adicionada = base.ligar(
                        base.buscarEntidade(f[0]).orElseThrow(
                                () -> new IllegalArgumentException("origem inexistente: " + f[0])),
                        base.buscarEntidade(f[1]).orElseThrow(
                                () -> new IllegalArgumentException("destino inexistente: " + f[1])),
                        TipoRelacionamento.valueOf(f[2]), Double.parseDouble(f[3]));
                if (!adicionada) {
                    throw new IllegalArgumentException(
                            "relacionamento duplicado (mesma origem, destino e tipo).");
                }
            } catch (RuntimeException e) {
                throw new IllegalArgumentException(ARQUIVO_LIGACOES + ", linha " + (i + 1)
                        + ": " + e.getMessage(), e);
            }
        }
        return base;
    }

    private static void lerEntidade(BaseDados base, String[] f) {
        UUID id = UUID.fromString(f[1]);
        switch (f[0]) {
            case "AREA" -> base.cadastrar(new AreaConhecimento(id, d(f[3]), d(f[2])));
            case "TECNOLOGIA" -> base.cadastrar(new Tecnologia(id, d(f[2]), d(f[3])));
            case "COMPETENCIA" -> {
                Competencia comp = new Competencia(id, d(f[2]), d(f[3]));
                if (!NULO.equals(f[4])) {
                    comp.setAreaConhecimento(base.getAreas().buscarPorId(f[4]).orElseThrow(
                            () -> new IllegalArgumentException("área inexistente: " + f[4])));
                }
                base.cadastrar(comp);
            }
            case "PESQUISADOR" -> {
                Pesquisador p = new Pesquisador(id, d(f[2]), d(f[3]), d(f[4]));
                listaDe(f[5]).forEach(p::adicionarCompetencia);
                base.cadastrar(p);
            }
            case "EMPRESA" -> base.cadastrar(new Empresa(id, d(f[2]), d(f[3]), d(f[4])));
            case "LABORATORIO" -> {
                Laboratorio l = new Laboratorio(id, d(f[2]), d(f[3]));
                listaDe(f[4]).forEach(l::adicionarInfraestrutura);
                base.cadastrar(l);
            }
            case "DEMANDA" -> {
                DemandaTecnologica dem = new DemandaTecnologica(id, d(f[2]), d(f[3]),
                        LocalDateTime.parse(f[4]));
                listaDe(f[5]).forEach(dem::adicionarPalavraChave);
                base.getDemandas().salvar(dem);
            }
            default -> throw new IllegalArgumentException("tipo desconhecido: " + f[0]);
        }
    }

    private static String juntar(Object... campos) {
        return java.util.Arrays.stream(campos).map(String::valueOf).collect(Collectors.joining(SEP));
    }

    private static String c(String texto) {
        return texto == null ? NULO : URLEncoder.encode(texto, StandardCharsets.UTF_8);
    }

    private static String d(String campo) {
        return NULO.equals(campo) ? null : URLDecoder.decode(campo, StandardCharsets.UTF_8);
    }

    private static String lista(List<String> itens) {
        return itens.stream().map(PersistenciaCsv::c).collect(Collectors.joining(SEP_LISTA));
    }

    private static List<String> listaDe(String campo) {
        List<String> itens = new ArrayList<>();
        if (campo.isEmpty()) return itens;
        for (String item : campo.split("\\" + SEP_LISTA, -1)) itens.add(d(item));
        return itens;
    }
}