package io.github.almeideca.notacerta.regras;

import io.github.almeideca.notacerta.dominio.NotaFiscal;
import io.github.almeideca.notacerta.dominio.NotaFiscal.Item;
import io.github.almeideca.notacerta.dominio.Problema;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Confere se o CST (regime normal) ou o CSOSN (Simples Nacional) do ICMS existe. */
@Component
@Order(4)
public class CstRegra implements Regra {

    static final Set<String> CST = Set.of("00", "02", "10", "15", "20", "30", "40", "41", "50", "51", "53", "60", "61", "70", "90");
    static final Set<String> CSOSN = Set.of("101", "102", "103", "201", "202", "203", "300", "400", "500", "900");

    @Override
    public List<Problema> validar(NotaFiscal nota) {
        List<Problema> p = new ArrayList<>();
        for (Item item : nota.itens()) {
            String campo = "det[" + item.numero() + "]/imposto/ICMS";
            if (item.cst() == null) {
                p.add(Problema.erro("CST_AUSENTE", campo,
                        "Item " + item.numero() + ": não encontrei o CST nem o CSOSN do ICMS."));
            } else if (item.simplesNacional() && !CSOSN.contains(item.cst())) {
                p.add(Problema.erro("CSOSN_INVALIDO", campo + "/CSOSN", "Item " + item.numero() + ": o CSOSN "
                        + item.cst() + " não existe. Os válidos são " + String.join(", ", CSOSN.stream().sorted().toList()) + "."));
            } else if (!item.simplesNacional() && !CST.contains(item.cst())) {
                p.add(Problema.erro("CST_INVALIDO", campo + "/CST", "Item " + item.numero() + ": o CST "
                        + item.cst() + " não existe. Os válidos são " + String.join(", ", CST.stream().sorted().toList()) + "."));
            }
        }
        return p;
    }
}
