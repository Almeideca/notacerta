package io.github.almeideca.notacerta.dominio;

import java.util.List;

/** Resposta da API: a nota é válida quando não há nenhum problema de severidade ERRO. */
public record ResultadoValidacao(boolean valida, String chave, int erros, int avisos, List<Problema> problemas) {

    public static ResultadoValidacao de(String chave, List<Problema> problemas) {
        int erros = (int) problemas.stream().filter(p -> p.severidade() == Problema.Severidade.ERRO).count();
        return new ResultadoValidacao(erros == 0, chave, erros, problemas.size() - erros, List.copyOf(problemas));
    }
}
