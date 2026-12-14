package io.github.almeideca.notacerta.regras;

import io.github.almeideca.notacerta.dominio.NotaFiscal;
import io.github.almeideca.notacerta.dominio.NotaFiscal.Item;
import io.github.almeideca.notacerta.dominio.NotaFiscal.TipoNota;
import io.github.almeideca.notacerta.dominio.Problema;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * O primeiro dígito do CFOP diz o tipo e o destino da operação:
 * entradas 1 (estado), 2 (outro estado), 3 (exterior);
 * saídas 5 (estado), 6 (outro estado), 7 (exterior).
 * A regra compara isso com o tipo da nota e com as UFs do emitente e do destinatário.
 */
@Component
@Order(3)
public class CfopRegra implements Regra {

    @Override
    public List<Problema> validar(NotaFiscal nota) {
        List<Problema> p = new ArrayList<>();
        Destino destino = destino(nota);
        conferirIdDest(nota, destino, p);

        for (Item item : nota.itens()) {
            String campo = "det[" + item.numero() + "]/prod/CFOP";
            String cfop = item.cfop();
            if (cfop == null || !cfop.matches("[123567]\\d{3}")) {
                p.add(Problema.erro("CFOP_FORMATO", campo,
                        "Item " + item.numero() + ": o CFOP \"" + (cfop == null ? "" : cfop)
                                + "\" não é válido. Ele deve ter 4 números e começar com 1, 2, 3, 5, 6 ou 7."));
                continue;
            }
            char d = cfop.charAt(0);
            boolean saida = d >= '5';

            if (nota.tipo() == TipoNota.SAIDA && !saida) {
                p.add(Problema.erro("CFOP_TIPO", campo, "Item " + item.numero() + ": a nota é de saída, mas o CFOP "
                        + cfop + " é de entrada. Use um CFOP começando com 5, 6 ou 7."));
                continue;
            }
            if (nota.tipo() == TipoNota.ENTRADA && saida) {
                p.add(Problema.erro("CFOP_TIPO", campo, "Item " + item.numero() + ": a nota é de entrada, mas o CFOP "
                        + cfop + " é de saída. Use um CFOP começando com 1, 2 ou 3."));
                continue;
            }

            if (destino == Destino.DESCONHECIDO) continue;
            int esperado = (saida ? 5 : 1) + destino.ordinal();
            if (d - '0' != esperado) {
                String sugestao = esperado + cfop.substring(1);
                p.add(Problema.erro("CFOP_DESTINO", campo, "Item " + item.numero() + ": o CFOP " + cfop
                        + " é de operação " + Destino.deDigito(d).descricao + ", mas " + destino.explicacao(nota)
                        + ". Use um CFOP " + esperado + "xxx, como " + sugestao + "."));
            }
        }
        return p;
    }

    private void conferirIdDest(NotaFiscal nota, Destino destino, List<Problema> p) {
        if (nota.idDestino() == null || destino == Destino.DESCONHECIDO) return;
        String esperado = String.valueOf(destino.ordinal() + 1);
        if (!esperado.equals(nota.idDestino())) {
            p.add(Problema.erro("ID_DEST", "ide/idDest", "O campo idDest é " + nota.idDestino() + ", mas "
                    + destino.explicacao(nota) + ", então deveria ser " + esperado + " (" + destino.descricao + ")."));
        }
    }

    private static Destino destino(NotaFiscal nota) {
        if (nota.emitente() == null || nota.destinatario() == null) return Destino.DESCONHECIDO;
        String ufEmit = nota.emitente().uf(), ufDest = nota.destinatario().uf();
        if (ufEmit == null || ufDest == null) return Destino.DESCONHECIDO;
        if ("EX".equals(ufDest)) return Destino.EXTERIOR;
        return ufEmit.equals(ufDest) ? Destino.INTERNA : Destino.INTERESTADUAL;
    }

    private enum Destino {
        INTERNA("dentro do estado"),
        INTERESTADUAL("para outro estado"),
        EXTERIOR("com o exterior"),
        DESCONHECIDO("desconhecida");

        final String descricao;

        Destino(String descricao) {
            this.descricao = descricao;
        }

        static Destino deDigito(char d) {
            return switch (d) {
                case '1', '5' -> INTERNA;
                case '2', '6' -> INTERESTADUAL;
                case '3', '7' -> EXTERIOR;
                default -> DESCONHECIDO;
            };
        }

        String explicacao(NotaFiscal n) {
            String emit = n.emitente().uf(), dest = n.destinatario().uf();
            return switch (this) {
                case INTERNA -> "emitente e destinatário são do mesmo estado (" + emit + ")";
                case INTERESTADUAL -> "o emitente é de " + emit + " e o destinatário é de " + dest;
                case EXTERIOR -> "o destinatário é do exterior";
                case DESCONHECIDO -> "o destino é desconhecido";
            };
        }
    }
}
