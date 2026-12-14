package io.github.almeideca.notacerta.regras;

import io.github.almeideca.notacerta.dominio.NotaFiscal;
import io.github.almeideca.notacerta.dominio.Problema;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Confere a chave de acesso: 44 dígitos, dígito verificador, e se a UF e o CNPJ
 * dentro da chave batem com os da nota.
 * Formato: cUF(2) AAMM(4) CNPJ(14) modelo(2) série(3) número(9) tpEmis(1) código(8) DV(1).
 */
@Component
@Order(1)
public class ChaveAcessoRegra implements Regra {

    private static final String CAMPO = "infNFe/@Id";

    @Override
    public List<Problema> validar(NotaFiscal nota) {
        List<Problema> p = new ArrayList<>();
        String chave = nota.chave();
        if (chave == null || !chave.matches("\\d{44}")) {
            p.add(Problema.erro("CHAVE_FORMATO", CAMPO,
                    "A chave de acesso deve ter 44 números (depois do prefixo \"NFe\"), mas veio \""
                            + (chave == null ? "" : chave) + "\"."));
            return p;
        }

        int esperado = DigitoVerificador.chaveAcesso(chave.substring(0, 43));
        int informado = chave.charAt(43) - '0';
        if (esperado != informado) {
            p.add(Problema.erro("CHAVE_DV", CAMPO,
                    "O dígito verificador da chave de acesso está errado: é " + informado
                            + ", mas pelo cálculo (módulo 11) deveria ser " + esperado + "."));
        }

        String ufChave = chave.substring(0, 2);
        if (nota.codigoUf() != null && !ufChave.equals(nota.codigoUf())) {
            p.add(Problema.erro("CHAVE_UF", CAMPO,
                    "A chave começa com a UF " + ufChave + ", mas o campo ide/cUF da nota é " + nota.codigoUf() + "."));
        }

        if (!"55".equals(chave.substring(20, 22))) {
            p.add(Problema.aviso("CHAVE_MODELO", CAMPO,
                    "O modelo dentro da chave é " + chave.substring(20, 22) + ". Esta API foi feita para NF-e modelo 55."));
        }

        var emit = nota.emitente();
        String cnpjChave = chave.substring(6, 20);
        if (emit != null && emit.isCnpj() && !cnpjChave.equals(emit.documento())) {
            p.add(Problema.erro("CHAVE_CNPJ", CAMPO,
                    "O CNPJ dentro da chave (" + cnpjChave + ") é diferente do CNPJ do emitente ("
                            + emit.documento() + ")."));
        }
        return p;
    }
}
