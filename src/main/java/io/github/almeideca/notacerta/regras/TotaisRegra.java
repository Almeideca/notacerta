package io.github.almeideca.notacerta.regras;

import io.github.almeideca.notacerta.dominio.NotaFiscal;
import io.github.almeideca.notacerta.dominio.NotaFiscal.Item;
import io.github.almeideca.notacerta.dominio.Problema;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/** Confere se a soma dos itens bate com os totais do grupo ICMSTot. */
@Component
@Order(7)
public class TotaisRegra implements Regra {

    @Override
    public List<Problema> validar(NotaFiscal nota) {
        List<Problema> p = new ArrayList<>();
        if (nota.itens().isEmpty()) {
            p.add(Problema.erro("SEM_ITENS", "det", "A nota não tem nenhum item (<det>)."));
            return p;
        }
        if (nota.totais() == null) {
            p.add(Problema.erro("TOTAIS_AUSENTES", "total/ICMSTot", "A nota não tem o grupo de totais (<ICMSTot>)."));
            return p;
        }
        comparar(nota, Item::valorProdutos, nota.totais().valorProdutos(), "TOTAL_PRODUTOS", "vProd", "valor dos produtos", p);
        comparar(nota, Item::valorIcms, nota.totais().valorIcms(), "TOTAL_ICMS", "vICMS", "valor do ICMS", p);
        comparar(nota, i -> i.ipi() == null ? null : i.ipi().valor(), nota.totais().valorIpi(),
                "TOTAL_IPI", "vIPI", "valor do IPI", p);
        return p;
    }

    private void comparar(NotaFiscal nota, Function<Item, BigDecimal> campo, BigDecimal total,
                          String codigo, String tag, String nome, List<Problema> p) {
        if (total == null) return;
        BigDecimal soma = nota.itens().stream().map(campo).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (soma.compareTo(total) != 0) {
            p.add(Problema.erro(codigo, "total/ICMSTot/" + tag, "O total do " + nome + " na nota é R$ "
                    + Dinheiro.br(total) + ", mas a soma dos itens dá R$ " + Dinheiro.br(soma)
                    + " (diferença de R$ " + Dinheiro.br(total.subtract(soma).abs()) + ")."));
        }
    }
}
