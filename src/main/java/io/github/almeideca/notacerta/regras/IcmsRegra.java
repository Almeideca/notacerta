package io.github.almeideca.notacerta.regras;

import io.github.almeideca.notacerta.dominio.NotaFiscal;
import io.github.almeideca.notacerta.dominio.NotaFiscal.Item;
import io.github.almeideca.notacerta.dominio.Problema;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/** Confere, em cada item que traz base, alíquota e valor, se vICMS = vBC × pICMS / 100. */
@Component
@Order(5)
public class IcmsRegra implements Regra {

    /** Diferença aceita por arredondamento: 1 centavo. */
    static final BigDecimal TOLERANCIA = new BigDecimal("0.01");

    @Override
    public List<Problema> validar(NotaFiscal nota) {
        List<Problema> p = new ArrayList<>();
        for (Item item : nota.itens()) {
            if (item.baseIcms() == null || item.aliquotaIcms() == null || item.valorIcms() == null) continue;
            BigDecimal esperado = item.baseIcms().multiply(item.aliquotaIcms())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            if (esperado.subtract(item.valorIcms()).abs().compareTo(TOLERANCIA) > 0) {
                p.add(Problema.erro("ICMS_CALCULO", "det[" + item.numero() + "]/imposto/ICMS/vICMS",
                        "Item " + item.numero() + ": o ICMS informado é R$ " + Dinheiro.br(item.valorIcms())
                                + ", mas base R$ " + Dinheiro.br(item.baseIcms()) + " × alíquota "
                                + item.aliquotaIcms().stripTrailingZeros().toPlainString() + "% dá R$ "
                                + Dinheiro.br(esperado) + "."));
            }
        }
        return p;
    }
}
