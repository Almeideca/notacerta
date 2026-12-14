package io.github.almeideca.notacerta.regras;

import io.github.almeideca.notacerta.dominio.NotaFiscal;
import io.github.almeideca.notacerta.dominio.NotaFiscal.Ipi;
import io.github.almeideca.notacerta.dominio.NotaFiscal.Item;
import io.github.almeideca.notacerta.dominio.NotaFiscal.TipoNota;
import io.github.almeideca.notacerta.dominio.Problema;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Confere o IPI de cada item:
 * <ul>
 *   <li>CST no grupo certo: IPITrib usa 00, 49, 50, 99; IPINT usa 01 a 05 e 51 a 55;</li>
 *   <li>CST coerente com a nota: até 49 é de entrada, de 50 em diante é de saída;</li>
 *   <li>código de enquadramento (cEnq) com 3 dígitos;</li>
 *   <li>cálculo: vIPI = vBC × pIPI / 100 (alíquota) ou qUnid × vUnid (por unidade).</li>
 * </ul>
 */
@Component
@Order(6)
public class IpiRegra implements Regra {

    static final Map<String, String> CST_TRIBUTADO = Map.of(
            "00", "entrada com recuperação de crédito",
            "49", "outras entradas",
            "50", "saída tributada",
            "99", "outras saídas");
    static final Set<String> CST_NAO_TRIBUTADO = Set.of("01", "02", "03", "04", "05", "51", "52", "53", "54", "55");

    @Override
    public List<Problema> validar(NotaFiscal nota) {
        List<Problema> p = new ArrayList<>();
        for (Item item : nota.itens()) {
            Ipi ipi = item.ipi();
            if (ipi == null) continue;
            String campo = "det[" + item.numero() + "]/imposto/IPI";
            String rotulo = "Item " + item.numero() + ": ";

            if (ipi.enquadramento() == null || !ipi.enquadramento().matches("\\d{3}")) {
                p.add(Problema.erro("IPI_ENQUADRAMENTO", campo + "/cEnq", rotulo
                        + "o código de enquadramento do IPI (cEnq) deve ter 3 números, mas veio \""
                        + (ipi.enquadramento() == null ? "" : ipi.enquadramento())
                        + "\". Sem enquadramento específico, use 999."));
            }

            if (!cstValido(ipi, campo, rotulo, p)) continue;
            conferirTipo(nota.tipo(), ipi.cst(), campo, rotulo, p);
            if (ipi.tributado()) conferirCalculo(ipi, campo, rotulo, p);
        }
        return p;
    }

    private boolean cstValido(Ipi ipi, String campo, String rotulo, List<Problema> p) {
        String cst = ipi.cst();
        String grupo = ipi.tributado() ? "IPITrib" : "IPINT";
        if (cst == null) {
            p.add(Problema.erro("IPI_CST_AUSENTE", campo + "/" + grupo, rotulo + "o grupo do IPI não tem CST."));
            return false;
        }
        boolean noTrib = CST_TRIBUTADO.containsKey(cst), noNt = CST_NAO_TRIBUTADO.contains(cst);
        if (!noTrib && !noNt) {
            p.add(Problema.erro("IPI_CST_INVALIDO", campo + "/" + grupo + "/CST", rotulo + "o CST de IPI " + cst
                    + " não existe. Tributado: 00, 49, 50, 99. Não tributado: 01 a 05 e 51 a 55."));
            return false;
        }
        if (ipi.tributado() && noNt) {
            p.add(Problema.erro("IPI_CST_GRUPO", campo + "/IPITrib/CST", rotulo + "o CST " + cst
                    + " é de IPI não tributado, então deve ir no grupo <IPINT>, não no <IPITrib>."));
            return false;
        }
        if (!ipi.tributado() && noTrib) {
            p.add(Problema.erro("IPI_CST_GRUPO", campo + "/IPINT/CST", rotulo + "o CST " + cst
                    + " é de IPI tributado, então deve ir no grupo <IPITrib> com base, alíquota e valor."));
            return false;
        }
        return true;
    }

    private void conferirTipo(TipoNota tipo, String cst, String campo, String rotulo, List<Problema> p) {
        boolean deSaida = Integer.parseInt(cst) >= 50;
        if (tipo == TipoNota.SAIDA && !deSaida) {
            p.add(Problema.erro("IPI_CST_TIPO", campo, rotulo + "a nota é de saída, mas o CST de IPI " + cst
                    + " é de entrada. Use um CST de saída (50, 99 ou 51 a 55)."));
        } else if (tipo == TipoNota.ENTRADA && deSaida) {
            p.add(Problema.erro("IPI_CST_TIPO", campo, rotulo + "a nota é de entrada, mas o CST de IPI " + cst
                    + " é de saída. Use um CST de entrada (00, 49 ou 01 a 05)."));
        }
    }

    private void conferirCalculo(Ipi ipi, String campo, String rotulo, List<Problema> p) {
        if (ipi.valor() == null) {
            p.add(Problema.erro("IPI_VALOR_AUSENTE", campo + "/IPITrib/vIPI", rotulo + "o IPI tributado não tem vIPI."));
            return;
        }
        BigDecimal esperado;
        String conta;
        if (ipi.base() != null && ipi.aliquota() != null) {
            esperado = ipi.base().multiply(ipi.aliquota()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            conta = "base R$ " + Dinheiro.br(ipi.base()) + " × alíquota "
                    + ipi.aliquota().stripTrailingZeros().toPlainString() + "%";
        } else if (ipi.quantidade() != null && ipi.valorUnidade() != null) {
            esperado = ipi.quantidade().multiply(ipi.valorUnidade()).setScale(2, RoundingMode.HALF_UP);
            conta = ipi.quantidade().stripTrailingZeros().toPlainString() + " unidades × R$ "
                    + Dinheiro.br(ipi.valorUnidade());
        } else {
            p.add(Problema.erro("IPI_CALCULO", campo + "/IPITrib", rotulo
                    + "o IPI tributado precisa de vBC e pIPI (alíquota) ou de qUnid e vUnid (valor por unidade)."));
            return;
        }
        if (esperado.subtract(ipi.valor()).abs().compareTo(IcmsRegra.TOLERANCIA) > 0) {
            p.add(Problema.erro("IPI_CALCULO", campo + "/IPITrib/vIPI", rotulo + "o IPI informado é R$ "
                    + Dinheiro.br(ipi.valor()) + ", mas " + conta + " dá R$ " + Dinheiro.br(esperado) + "."));
        }
    }
}
