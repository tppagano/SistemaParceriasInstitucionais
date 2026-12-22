package br.com.parcerias.repositorio;

import br.com.parcerias.grafo.GrafoParcerias;
import br.com.parcerias.grafo.TipoRelacionamento;
import br.com.parcerias.modelo.AreaConhecimento;
import br.com.parcerias.modelo.Competencia;
import br.com.parcerias.modelo.DemandaTecnologica;
import br.com.parcerias.modelo.Empresa;
import br.com.parcerias.modelo.Entidade;
import br.com.parcerias.modelo.Laboratorio;
import br.com.parcerias.modelo.Pesquisador;
import br.com.parcerias.modelo.Tecnologia;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Cadastros do sistema: um Repositorio por tipo de entidade mais a lista de ligações
 * entre elas. É a fonte de dados que a persistência grava/lê e que monta o grafo.
 */
public class BaseDados {
    private final Repositorio<AreaConhecimento> areas = new Repositorio<>();
    private final Repositorio<Tecnologia> tecnologias = new Repositorio<>();
    private final Repositorio<Competencia> competencias = new Repositorio<>();
    private final Repositorio<Pesquisador> pesquisadores = new Repositorio<>();
    private final Repositorio<Empresa> empresas = new Repositorio<>();
    private final Repositorio<Laboratorio> laboratorios = new Repositorio<>();
    private final Repositorio<DemandaTecnologica> demandas = new Repositorio<>();
    private final List<Repositorio<? extends Entidade>> todosRepositorios = List.of(
            areas, tecnologias, competencias, pesquisadores, empresas, laboratorios, demandas);

    private final List<Ligacao> ligacoes = new ArrayList<>();
    private final Set<String> chavesLigacoes = new HashSet<>();

    public Repositorio<AreaConhecimento> getAreas() { return areas; }
    public Repositorio<Tecnologia> getTecnologias() { return tecnologias; }
    public Repositorio<Competencia> getCompetencias() { return competencias; }
    public Repositorio<Pesquisador> getPesquisadores() { return pesquisadores; }
    public Repositorio<Empresa> getEmpresas() { return empresas; }
    public Repositorio<Laboratorio> getLaboratorios() { return laboratorios; }
    public Repositorio<DemandaTecnologica> getDemandas() { return demandas; }
    public List<Ligacao> getLigacoes() { return Collections.unmodifiableList(ligacoes); }

    public AreaConhecimento cadastrar(AreaConhecimento e) { return areas.salvar(e); }
    public Tecnologia cadastrar(Tecnologia e) { return tecnologias.salvar(e); }
    public Competencia cadastrar(Competencia e) { return competencias.salvar(e); }
    public Pesquisador cadastrar(Pesquisador e) { return pesquisadores.salvar(e); }
    public Empresa cadastrar(Empresa e) { return empresas.salvar(e); }
    public Laboratorio cadastrar(Laboratorio e) { return laboratorios.salvar(e); }

    /** Cadastra a demanda, associa à empresa e cria a ligação APRESENTA_DEMANDA. */
    public DemandaTecnologica cadastrarDemanda(Empresa empresa, DemandaTecnologica demanda) {
        Objects.requireNonNull(empresa, "A empresa não pode ser nula.");
        Objects.requireNonNull(demanda, "A demanda não pode ser nula.");
        if (empresas.buscarPorId(empresa.getId().toString()).isEmpty()) {
            throw new IllegalArgumentException("Cadastre a empresa antes de cadastrar suas demandas.");
        }
        demandas.salvar(demanda);
        ligar(empresa, demanda, TipoRelacionamento.APRESENTA_DEMANDA, 1.0);
        return demanda;
    }

    /**
     * Registra uma ligação origem -> destino. As duas entidades já precisam estar cadastradas.
     * Mantém coerentes os dados do modelo: APRESENTA_DEMANDA atualiza a lista de demandas da
     * empresa e DOMINA atualiza as competências do pesquisador.
     *
     * @return true se a ligação era nova; false se já existia (mesmos ids e tipo).
     */
    public boolean ligar(Entidade origem, Entidade destino, TipoRelacionamento tipo, double peso) {
        Objects.requireNonNull(origem, "A origem não pode ser nula.");
        Objects.requireNonNull(destino, "O destino não pode ser nulo.");
        Objects.requireNonNull(tipo, "O tipo não pode ser nulo.");
        if (!Double.isFinite(peso) || peso < 0) {
            throw new IllegalArgumentException("O peso deve ser finito e não negativo.");
        }
        String idOrigem = origem.getId().toString();
        String idDestino = destino.getId().toString();
        if (buscarEntidade(idOrigem).isEmpty() || buscarEntidade(idDestino).isEmpty()) {
            throw new IllegalArgumentException("Cadastre as duas entidades antes de ligá-las.");
        }
        if (!chavesLigacoes.add(idOrigem + "|" + idDestino + "|" + tipo.name())) return false;
        ligacoes.add(new Ligacao(idOrigem, idDestino, tipo, peso));

        if (tipo == TipoRelacionamento.APRESENTA_DEMANDA
                && origem instanceof Empresa e && destino instanceof DemandaTecnologica d) {
            e.cadastrarDemanda(d);
        }
        if (tipo == TipoRelacionamento.DOMINA
                && origem instanceof Pesquisador p && destino instanceof Competencia c) {
            p.adicionarCompetencia(c.getNome());
        }
        if (tipo == TipoRelacionamento.ASSOCIADA_A_AREA
                && origem instanceof Competencia c && destino instanceof AreaConhecimento a) {
            c.setAreaConhecimento(a);
        }
        return true;
    }

    public Optional<Entidade> buscarEntidade(String id) {
        for (Repositorio<? extends Entidade> repositorio : todosRepositorios) {
            Optional<? extends Entidade> achada = repositorio.buscarPorId(id);
            if (achada.isPresent()) return Optional.<Entidade>of(achada.get());
        }
        return Optional.empty();
    }

    public List<Entidade> todasEntidades() {
        List<Entidade> todas = new ArrayList<>();
        for (Repositorio<? extends Entidade> repositorio : todosRepositorios) {
            todas.addAll(repositorio.listarTodos());
        }
        return todas;
    }

    /** Remove a entidade e todas as ligações em que ela aparece. */
    public boolean remover(String id) {
        boolean removida = false;
        for (Repositorio<? extends Entidade> repositorio : todosRepositorios) {
            removida |= repositorio.remover(id);
        }
        if (removida) {
            ligacoes.removeIf(l -> l.origemId().equals(id) || l.destinoId().equals(id));
            chavesLigacoes.removeIf(k -> k.startsWith(id + "|") || k.contains("|" + id + "|"));
        }
        return removida;
    }

    /** Constrói o grafo com todas as entidades (vértices) e ligações (arestas dirigidas). */
    public GrafoParcerias montarGrafo() {
        GrafoParcerias grafo = new GrafoParcerias();
        for (Entidade entidade : todasEntidades()) grafo.adicionarVertice(entidade);
        for (Ligacao l : ligacoes) {
            Entidade origem = buscarEntidade(l.origemId()).orElseThrow();
            Entidade destino = buscarEntidade(l.destinoId()).orElseThrow();
            grafo.adicionarRelacionamento(origem, destino, l.tipo(), l.peso());
        }
        return grafo;
    }
}