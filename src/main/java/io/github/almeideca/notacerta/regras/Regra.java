package io.github.almeideca.notacerta.regras;

import io.github.almeideca.notacerta.dominio.NotaFiscal;
import io.github.almeideca.notacerta.dominio.Problema;

import java.util.List;

/**
 * Uma regra de validação. Para criar uma nova, basta implementar esta interface
 * e anotar com {@code @Component}: o {@link Validador} encontra sozinho.
 */
public interface Regra {
    List<Problema> validar(NotaFiscal nota);
}
