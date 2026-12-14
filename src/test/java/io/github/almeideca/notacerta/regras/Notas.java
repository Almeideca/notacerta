package io.github.almeideca.notacerta.regras;

import io.github.almeideca.notacerta.dominio.NotaFiscal;
import io.github.almeideca.notacerta.dominio.NotaFiscal.Ipi;
import io.github.almeideca.notacerta.dominio.NotaFiscal.Item;
import io.github.almeideca.notacerta.dominio.NotaFiscal.Participante;
import io.github.almeideca.notacerta.dominio.NotaFiscal.TipoNota;
import io.github.almeideca.notacerta.dominio.NotaFiscal.Totais;

import java.math.BigDecimal;
import java.util.List;

/** Monta notas de teste sem precisar de XML. */
final class Notas {

    static final String CNPJ_SP = "11222333000181";
    static final String CNPJ_RJ = "11444777000161";
    static final String CPF = "52998224725";
    static final String CHAVE = "35261211222333000181550010000012341123456784";

    private Notas() {
    }

    static Item item(int n, String cfop, String cst, String vProd, String vBC, String pICMS, String vICMS) {
        return new Item(n, "00" + n, "Produto " + n, cfop, cst, cst != null && cst.length() == 3,
                d(vProd), d(vBC), d(pICMS), d(vICMS), null);
    }

    /** Item de R$ 100,00 com o IPI informado. */
    static Item comIpi(int n, Ipi ipi) {
        return new Item(n, "00" + n, "Produto " + n, "5102", "00", false,
                d("100.00"), d("100.00"), d("18.00"), d("18.00"), ipi);
    }

    static Ipi ipiAliquota(String cst, String vBC, String pIPI, String vIPI) {
        return new Ipi(cst, true, "999", d(vBC), d(pIPI), null, null, d(vIPI));
    }

    static Ipi ipiPorUnidade(String qUnid, String vUnid, String vIPI) {
        return new Ipi("50", true, "999", null, null, d(qUnid), d(vUnid), d(vIPI));
    }

    static Ipi ipiNaoTributado(String cst) {
        return new Ipi(cst, false, "999", null, null, null, null, null);
    }

    static Item item(int n, String cfop) {
        return item(n, cfop, "00", "100.00", "100.00", "18.00", "18.00");
    }

    static NotaFiscal nota(String ufDest, String idDest, List<Item> itens) {
        return new NotaFiscal(CHAVE, "35", TipoNota.SAIDA, idDest,
                new Participante(CNPJ_SP, "Emitente", "SP"),
                new Participante(CPF, "Destinatário", ufDest),
                itens, new Totais(d("100.00"), d("18.00"), null, d("100.00")));
    }

    static NotaFiscal comChave(String chave) {
        return new NotaFiscal(chave, "35", TipoNota.SAIDA, "1",
                new Participante(CNPJ_SP, "Emitente", "SP"), null, List.of(), null);
    }

    static NotaFiscal comDocumentos(String emit, String dest) {
        return new NotaFiscal(CHAVE, "35", TipoNota.SAIDA, "1",
                new Participante(emit, "Emitente", "SP"), new Participante(dest, "Destinatário", "SP"),
                List.of(), null);
    }

    static NotaFiscal comTotais(List<Item> itens, String vProd, String vIcms) {
        return comTotais(itens, vProd, vIcms, null);
    }

    static NotaFiscal comTotais(List<Item> itens, String vProd, String vIcms, String vIpi) {
        return new NotaFiscal(CHAVE, "35", TipoNota.SAIDA, "1",
                new Participante(CNPJ_SP, "Emitente", "SP"), new Participante(CPF, "Dest", "SP"),
                itens, new Totais(d(vProd), d(vIcms), d(vIpi), d(vProd)));
    }

    static NotaFiscal entrada(List<Item> itens) {
        return new NotaFiscal(CHAVE, "35", TipoNota.ENTRADA, "1",
                new Participante(CNPJ_SP, "Emitente", "SP"), new Participante(CPF, "Dest", "SP"),
                itens, null);
    }

    private static BigDecimal d(String v) {
        return v == null ? null : new BigDecimal(v);
    }
}
