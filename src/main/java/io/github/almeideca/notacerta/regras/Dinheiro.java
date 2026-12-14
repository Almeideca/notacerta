package io.github.almeideca.notacerta.regras;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

/** Formata valores como 1.234,56 para as mensagens. */
final class Dinheiro {

    private Dinheiro() {
    }

    static String br(BigDecimal v) {
        NumberFormat f = NumberFormat.getNumberInstance(Locale.of("pt", "BR"));
        f.setMinimumFractionDigits(2);
        f.setMaximumFractionDigits(2);
        return f.format(v.setScale(2, RoundingMode.HALF_UP));
    }
}
