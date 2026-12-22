package br.com.parcerias.grafo;

/** Tipos de aresta usados para manter as conexões do grafo heterogêneo tipadas. */
public enum TipoRelacionamento {
    APRESENTA_DEMANDA,
    POSSUI_DEMANDA,
    RELACIONADA_A,
    ASSOCIADA_A_AREA,
    EXIGE_COMPETENCIA,
    UTILIZA_TECNOLOGIA,
    POSSUI_COMPETENCIA,
    DOMINA,
    POSSUI_INFRAESTRUTURA,
    DESENVOLVE_PROJETO,
    POSSUI_AUTORIA,
    CLASSIFICA,
    COLABORA_COM,
    OUTRO
}
