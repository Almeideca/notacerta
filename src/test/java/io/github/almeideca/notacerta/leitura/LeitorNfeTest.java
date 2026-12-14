package io.github.almeideca.notacerta.leitura;

import io.github.almeideca.notacerta.dominio.NotaFiscal;
import io.github.almeideca.notacerta.dominio.NotaFiscal.TipoNota;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LeitorNfeTest {

    private final LeitorNfe leitor = new LeitorNfe();

    static String recurso(String nome) throws IOException {
        try (InputStream in = LeitorNfeTest.class.getResourceAsStream("/nfe/" + nome)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test
    void leNotaCompleta() throws IOException {
        NotaFiscal n = leitor.ler(recurso("nfe-valida.xml"));
        assertThat(n.chave()).hasSize(44).startsWith("35");
        assertThat(n.tipo()).isEqualTo(TipoNota.SAIDA);
        assertThat(n.emitente().documento()).isEqualTo("11222333000181");
        assertThat(n.emitente().uf()).isEqualTo("SP");
        assertThat(n.destinatario().documento()).isEqualTo("52998224725");
        assertThat(n.itens()).hasSize(2);
        assertThat(n.itens().getFirst().cfop()).isEqualTo("5102");
        assertThat(n.itens().getFirst().valorIcms()).isEqualByComparingTo("63.00");
        assertThat(n.totais().valorProdutos()).isEqualByComparingTo(new BigDecimal("500.00"));
        assertThat(n.totais().valorIpi()).isEqualByComparingTo("35.00");

        var ipi1 = n.itens().get(0).ipi();
        assertThat(ipi1.tributado()).isTrue();
        assertThat(ipi1.cst()).isEqualTo("50");
        assertThat(ipi1.enquadramento()).isEqualTo("999");
        assertThat(ipi1.valor()).isEqualByComparingTo("35.00");
        var ipi2 = n.itens().get(1).ipi();
        assertThat(ipi2.tributado()).isFalse();
        assertThat(ipi2.cst()).isEqualTo("53");
    }

    @Test
    void aceitaNfeProcAutorizada() throws IOException {
        String nfe = recurso("nfe-valida.xml").replaceFirst("<\\?xml[^>]*>", "");
        String proc = "<nfeProc xmlns=\"http://www.portalfiscal.inf.br/nfe\" versao=\"4.00\">" + nfe + "</nfeProc>";
        assertThat(leitor.ler(proc).itens()).hasSize(2);
    }

    @Test
    void leCsosnDoSimplesNacional() {
        String xml = """
                <NFe><infNFe Id="NFe123"><ide><tpNF>1</tpNF></ide>
                <det nItem="1"><prod><CFOP>5102</CFOP><vProd>10.00</vProd></prod>
                <imposto><ICMS><ICMSSN102><orig>0</orig><CSOSN>102</CSOSN></ICMSSN102></ICMS></imposto></det>
                </infNFe></NFe>""";
        var item = leitor.ler(xml).itens().getFirst();
        assertThat(item.cst()).isEqualTo("102");
        assertThat(item.simplesNacional()).isTrue();
    }

    @Test
    void xmlMalFormado() {
        assertThatThrownBy(() -> leitor.ler("<NFe><infNFe>"))
                .isInstanceOf(XmlInvalidoException.class).hasMessageContaining("mal formado");
    }

    @Test
    void xmlQueNaoENfe() {
        assertThatThrownBy(() -> leitor.ler("<pedido/>"))
                .isInstanceOf(XmlInvalidoException.class).hasMessageContaining("infNFe");
    }

    @Test
    void bloqueiaAtaqueXxe() {
        String xxe = """
                <?xml version="1.0"?>
                <!DOCTYPE foo [<!ENTITY x SYSTEM "file:///etc/passwd">]>
                <NFe><infNFe Id="&x;"/></NFe>""";
        assertThatThrownBy(() -> leitor.ler(xxe)).isInstanceOf(XmlInvalidoException.class);
    }
}
