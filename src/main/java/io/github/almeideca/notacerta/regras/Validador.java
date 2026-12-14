package io.github.almeideca.notacerta.regras;

import io.github.almeideca.notacerta.dominio.NotaFiscal;
import io.github.almeideca.notacerta.dominio.Problema;
import io.github.almeideca.notacerta.dominio.ResultadoValidacao;
import io.github.almeideca.notacerta.leitura.LeitorNfe;
import org.springframework.stereotype.Service;

import java.util.List;

/** Lê o XML e passa a nota por todas as regras registradas no Spring. */
@Service
public class Validador {

    private final LeitorNfe leitor;
    private final List<Regra> regras;

    public Validador(LeitorNfe leitor, List<Regra> regras) {
        this.leitor = leitor;
        this.regras = regras;
    }

    public ResultadoValidacao validar(String xml) {
        NotaFiscal nota = leitor.ler(xml);
        List<Problema> problemas = regras.stream()
                .flatMap(r -> r.validar(nota).stream())
                .toList();
        return ResultadoValidacao.de(nota.chave(), problemas);
    }
}
