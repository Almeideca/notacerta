package io.github.almeideca.notacerta.regras;

import io.github.almeideca.notacerta.dominio.Problema;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.github.almeideca.notacerta.regras.Notas.*;
import static org.assertj.core.api.Assertions.assertThat;

class RegrasTest {

    private static List<String> codigos(List<Problema> problemas) {
        return problemas.stream().map(Problema::codigo).toList();
    }

    @Nested
    class ChaveDeAcesso {
        private final ChaveAcessoRegra regra = new ChaveAcessoRegra();

        @Test
        void chaveCorretaNaoGeraProblema() {
            assertThat(regra.validar(comChave(CHAVE))).isEmpty();
        }

        @Test
        void digitoErrado() {
            var p = regra.validar(comChave(CHAVE.substring(0, 43) + "9"));
            assertThat(codigos(p)).containsExactly("CHAVE_DV");
            assertThat(p.getFirst().mensagem()).contains("deveria ser 4");
        }

        @Test
        void tamanhoErrado() {
            assertThat(codigos(regra.validar(comChave("123")))).containsExactly("CHAVE_FORMATO");
        }

        @Test
        void cnpjDaChaveDiferenteDoEmitente() {
            String base = "352612" + CNPJ_RJ + "550010000012341123456784".substring(0, 23);
            String chave = base + DigitoVerificador.chaveAcesso(base);
            assertThat(codigos(regra.validar(comChave(chave)))).containsExactly("CHAVE_CNPJ");
        }
    }

    @Nested
    class Documentos {
        private final DocumentoRegra regra = new DocumentoRegra();

        @Test
        void documentosValidos() {
            assertThat(regra.validar(comDocumentos(CNPJ_SP, CPF))).isEmpty();
        }

        @Test
        void cnpjECpfInvalidos() {
            assertThat(codigos(regra.validar(comDocumentos("11222333000100", "52998224700"))))
                    .containsExactly("DOC_EMITENTE", "DOC_DESTINATARIO");
        }
    }

    @Nested
    class Cfop {
        private final CfopRegra regra = new CfopRegra();

        @Test
        void vendaDentroDoEstadoCom5102() {
            assertThat(regra.validar(nota("SP", "1", List.of(item(1, "5102"))))).isEmpty();
        }

        @Test
        void vendaParaOutroEstadoCom5102SugereO6102() {
            var p = regra.validar(nota("RJ", "2", List.of(item(1, "5102"))));
            assertThat(codigos(p)).containsExactly("CFOP_DESTINO");
            assertThat(p.getFirst().mensagem()).contains("6102").contains("RJ");
        }

        @Test
        void cfopDeEntradaEmNotaDeSaida() {
            assertThat(codigos(regra.validar(nota("SP", "1", List.of(item(1, "1102"))))))
                    .containsExactly("CFOP_TIPO");
        }

        @Test
        void cfopMalFormado() {
            assertThat(codigos(regra.validar(nota("SP", "1", List.of(item(1, "4102"))))))
                    .containsExactly("CFOP_FORMATO");
        }

        @Test
        void idDestIncoerenteComAsUfs() {
            assertThat(codigos(regra.validar(nota("RJ", "1", List.of(item(1, "6102"))))))
                    .containsExactly("ID_DEST");
        }
    }

    @Nested
    class Cst {
        private final CstRegra regra = new CstRegra();

        @Test
        void cstECsosnValidos() {
            var itens = List.of(item(1, "5102", "00", "1", "1", "1", "0.01"),
                    item(2, "5102", "102", null, null, null, null));
            assertThat(regra.validar(nota("SP", "1", itens))).isEmpty();
        }

        @Test
        void cstECsosnInexistentes() {
            var itens = List.of(item(1, "5102", "99", null, null, null, null),
                    item(2, "5102", "999", null, null, null, null));
            assertThat(codigos(regra.validar(nota("SP", "1", itens))))
                    .containsExactly("CST_INVALIDO", "CSOSN_INVALIDO");
        }
    }

    @Nested
    class Icms {
        private final IcmsRegra regra = new IcmsRegra();

        @Test
        void calculoCorreto() {
            assertThat(regra.validar(nota("SP", "1", List.of(item(1, "5102", "00", "333.33", "333.33", "18.00", "60.00")))))
                    .isEmpty();
        }

        @Test
        void calculoErradoMostraOValorCerto() {
            var p = regra.validar(nota("SP", "1", List.of(item(1, "5102", "00", "100.00", "100.00", "12.00", "18.00"))));
            assertThat(codigos(p)).containsExactly("ICMS_CALCULO");
            assertThat(p.getFirst().mensagem()).contains("R$ 12,00");
        }
    }

    @Nested
    class Ipi {
        private final IpiRegra regra = new IpiRegra();

        @Test
        void ipiPorAliquotaCorreto() {
            assertThat(regra.validar(nota("SP", "1", List.of(comIpi(1, ipiAliquota("50", "100.00", "10.00", "10.00"))))))
                    .isEmpty();
        }

        @Test
        void ipiPorUnidadeCorreto() {
            assertThat(regra.validar(nota("SP", "1", List.of(comIpi(1, ipiPorUnidade("12.0000", "1.5000", "18.00"))))))
                    .isEmpty();
        }

        @Test
        void naoTributadoDeSaida() {
            assertThat(regra.validar(nota("SP", "1", List.of(comIpi(1, ipiNaoTributado("53")))))).isEmpty();
        }

        @Test
        void calculoErradoMostraOValorCerto() {
            var p = regra.validar(nota("SP", "1", List.of(comIpi(1, ipiAliquota("50", "900.00", "5.00", "40.00")))));
            assertThat(codigos(p)).containsExactly("IPI_CALCULO");
            assertThat(p.getFirst().mensagem()).contains("R$ 45,00");
        }

        @Test
        void cstInexistente() {
            assertThat(codigos(regra.validar(nota("SP", "1", List.of(comIpi(1, ipiAliquota("60", "1", "1", "0.01")))))))
                    .containsExactly("IPI_CST_INVALIDO");
        }

        @Test
        void cstNoGrupoErrado() {
            assertThat(codigos(regra.validar(nota("SP", "1", List.of(comIpi(1, ipiAliquota("53", "1", "1", "0.01")))))))
                    .containsExactly("IPI_CST_GRUPO");
        }

        @Test
        void cstDeEntradaEmNotaDeSaida() {
            assertThat(codigos(regra.validar(nota("SP", "1", List.of(comIpi(1, ipiAliquota("00", "100.00", "10.00", "10.00")))))))
                    .containsExactly("IPI_CST_TIPO");
        }

        @Test
        void cstDeSaidaEmNotaDeEntrada() {
            assertThat(codigos(regra.validar(entrada(List.of(comIpi(1, ipiNaoTributado("53")))))))
                    .containsExactly("IPI_CST_TIPO");
        }

        @Test
        void enquadramentoInvalido() {
            var ipi = new io.github.almeideca.notacerta.dominio.NotaFiscal.Ipi("53", false, "9", null, null, null, null, null);
            assertThat(codigos(regra.validar(nota("SP", "1", List.of(comIpi(1, ipi))))))
                    .containsExactly("IPI_ENQUADRAMENTO");
        }

        @Test
        void itemSemIpiNaoGeraProblema() {
            assertThat(regra.validar(nota("SP", "1", List.of(item(1, "5102"))))).isEmpty();
        }
    }

    @Nested
    class Totais {
        private final TotaisRegra regra = new TotaisRegra();

        @Test
        void somaBate() {
            var itens = List.of(item(1, "5102"), item(2, "5102"));
            assertThat(regra.validar(comTotais(itens, "200.00", "36.00"))).isEmpty();
        }

        @Test
        void somaNaoBate() {
            var itens = List.of(item(1, "5102"), item(2, "5102"));
            var p = regra.validar(comTotais(itens, "250.00", "40.00"));
            assertThat(codigos(p)).containsExactly("TOTAL_PRODUTOS", "TOTAL_ICMS");
            assertThat(p.getFirst().mensagem()).contains("R$ 50,00");
        }

        @Test
        void totalDoIpi() {
            var itens = List.of(comIpi(1, ipiAliquota("50", "100.00", "10.00", "10.00")),
                    comIpi(2, ipiNaoTributado("53")));
            assertThat(regra.validar(comTotais(itens, "200.00", "36.00", "10.00"))).isEmpty();
            assertThat(codigos(regra.validar(comTotais(itens, "200.00", "36.00", "15.00")))).containsExactly("TOTAL_IPI");
        }

        @Test
        void notaSemItens() {
            assertThat(codigos(regra.validar(comTotais(List.of(), "0", "0")))).containsExactly("SEM_ITENS");
        }
    }
}
