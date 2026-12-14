package io.github.almeideca.notacerta.dominio;

import java.math.BigDecimal;
import java.util.List;

/**
 * Os dados da NF-e que as regras de validação usam.
 *
 * @param chave       chave de acesso (44 dígitos), tirada do atributo Id de infNFe
 * @param codigoUf    código IBGE da UF do emitente (ide/cUF)
 * @param tipo        tipo da nota (ide/tpNF): ENTRADA ou SAIDA
 * @param idDestino   destino da operação (ide/idDest): 1 interna, 2 interestadual, 3 exterior
 */
public record NotaFiscal(
        String chave,
        String codigoUf,
        TipoNota tipo,
        String idDestino,
        Participante emitente,
        Participante destinatario,
        List<Item> itens,
        Totais totais) {

    public enum TipoNota { ENTRADA, SAIDA, DESCONHECIDO }

    /** Emitente ou destinatário. O documento é CNPJ (14 dígitos) ou CPF (11 dígitos). */
    public record Participante(String documento, String nome, String uf) {
        public boolean isCnpj() {
            return documento != null && documento.length() == 14;
        }
    }

    /**
     * Um item (det). {@code cst} guarda o CST ou o CSOSN, conforme o regime;
     * {@code simplesNacional} diz qual dos dois veio no XML.
     */
    public record Item(
            int numero,
            String codigo,
            String descricao,
            String cfop,
            String cst,
            boolean simplesNacional,
            BigDecimal valorProdutos,
            BigDecimal baseIcms,
            BigDecimal aliquotaIcms,
            BigDecimal valorIcms,
            Ipi ipi) {
    }

    /**
     * IPI do item (det/imposto/IPI), ou {@code null} quando o item não tem o grupo.
     *
     * @param tributado     true no grupo IPITrib, false no IPINT (não tributado)
     * @param enquadramento código de enquadramento legal (cEnq), 3 dígitos
     * @param quantidade    qUnid, no cálculo por unidade (alíquota específica)
     * @param valorUnidade  vUnid, no cálculo por unidade
     */
    public record Ipi(
            String cst,
            boolean tributado,
            String enquadramento,
            BigDecimal base,
            BigDecimal aliquota,
            BigDecimal quantidade,
            BigDecimal valorUnidade,
            BigDecimal valor) {
    }

    /** Totais do grupo total/ICMSTot. */
    public record Totais(BigDecimal valorProdutos, BigDecimal valorIcms, BigDecimal valorIpi, BigDecimal valorNota) {
    }
}
