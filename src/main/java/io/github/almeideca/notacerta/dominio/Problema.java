package io.github.almeideca.notacerta.dominio;

/**
 * Um problema encontrado na nota.
 *
 * @param codigo     identificador estável, bom para tratar em código (ex.: CFOP_DESTINO)
 * @param severidade ERRO a SEFAZ rejeitaria ou o cálculo está errado; AVISO vale conferir
 * @param campo      onde está o problema (ex.: det[2]/prod/CFOP)
 * @param mensagem   explicação em português claro, com a correção sugerida quando possível
 */
public record Problema(String codigo, Severidade severidade, String campo, String mensagem) {

    public enum Severidade { ERRO, AVISO }

    public static Problema erro(String codigo, String campo, String mensagem) {
        return new Problema(codigo, Severidade.ERRO, campo, mensagem);
    }

    public static Problema aviso(String codigo, String campo, String mensagem) {
        return new Problema(codigo, Severidade.AVISO, campo, mensagem);
    }
}
