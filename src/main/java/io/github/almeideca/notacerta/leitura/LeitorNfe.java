package io.github.almeideca.notacerta.leitura;

import io.github.almeideca.notacerta.dominio.NotaFiscal;
import io.github.almeideca.notacerta.dominio.NotaFiscal.Item;
import io.github.almeideca.notacerta.dominio.NotaFiscal.Participante;
import io.github.almeideca.notacerta.dominio.NotaFiscal.Totais;
import io.github.almeideca.notacerta.dominio.NotaFiscal.TipoNota;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Lê o XML de uma NF-e (modelo 55, layout 4.00) e monta uma {@link NotaFiscal}.
 * Aceita tanto o {@code <NFe>} sozinho quanto o {@code <nfeProc>} autorizado.
 */
@Component
public class LeitorNfe {

    public NotaFiscal ler(String xml) {
        if (xml == null || xml.isBlank()) {
            throw new XmlInvalidoException("O corpo da requisição está vazio. Envie o conteúdo do XML da NF-e.");
        }
        Element inf = primeiro(documento(xml).getDocumentElement(), "infNFe")
                .orElseThrow(() -> new XmlInvalidoException(
                        "Não encontrei o grupo <infNFe>. O arquivo enviado é mesmo uma NF-e?"));

        Element ide = filho(inf, "ide");
        String id = inf.getAttribute("Id");
        String chave = id.startsWith("NFe") ? id.substring(3) : id;

        List<Item> itens = new ArrayList<>();
        for (Element det : filhos(inf, "det")) {
            itens.add(item(det));
        }

        return new NotaFiscal(
                chave,
                texto(ide, "cUF"),
                tipo(texto(ide, "tpNF")),
                texto(ide, "idDest"),
                participante(filho(inf, "emit"), "enderEmit"),
                participante(filho(inf, "dest"), "enderDest"),
                itens,
                totais(primeiro(inf, "ICMSTot").orElse(null)));
    }

    private Item item(Element det) {
        Element prod = filho(det, "prod");
        // ICMS/ICMS00, ICMS/ICMS20, ICMS/ICMSSN102... o grupo varia com a tributação
        Element icms = Optional.ofNullable(filho(filho(det, "imposto"), "ICMS"))
                .flatMap(this::primeiroFilho)
                .orElse(null);
        Element imposto = filho(det, "imposto");
        String cst = texto(icms, "CST");
        String csosn = texto(icms, "CSOSN");
        return new Item(
                inteiro(det.getAttribute("nItem")),
                texto(prod, "cProd"),
                texto(prod, "xProd"),
                texto(prod, "CFOP"),
                cst != null ? cst : csosn,
                cst == null && csosn != null,
                valor(prod, "vProd"),
                valor(icms, "vBC"),
                valor(icms, "pICMS"),
                valor(icms, "vICMS"),
                ipi(filho(imposto, "IPI")));
    }

    private NotaFiscal.Ipi ipi(Element ipi) {
        if (ipi == null) {
            return null;
        }
        Element trib = filho(ipi, "IPITrib");
        Element grupo = trib != null ? trib : filho(ipi, "IPINT");
        return new NotaFiscal.Ipi(
                texto(grupo, "CST"),
                trib != null,
                texto(ipi, "cEnq"),
                valor(trib, "vBC"),
                valor(trib, "pIPI"),
                valor(trib, "qUnid"),
                valor(trib, "vUnid"),
                valor(trib, "vIPI"));
    }

    private Participante participante(Element el, String grupoEndereco) {
        if (el == null) {
            return null;
        }
        String doc = Optional.ofNullable(texto(el, "CNPJ")).orElse(texto(el, "CPF"));
        return new Participante(doc, texto(el, "xNome"), texto(filho(el, grupoEndereco), "UF"));
    }

    private Totais totais(Element tot) {
        if (tot == null) {
            return null;
        }
        return new Totais(valor(tot, "vProd"), valor(tot, "vICMS"), valor(tot, "vIPI"), valor(tot, "vNF"));
    }

    private static TipoNota tipo(String tpNF) {
        if ("0".equals(tpNF)) return TipoNota.ENTRADA;
        if ("1".equals(tpNF)) return TipoNota.SAIDA;
        return TipoNota.DESCONHECIDO;
    }

    // ---------- leitura do XML ----------

    private static Document documento(String xml) {
        try {
            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            f.setNamespaceAware(true);
            // proteção contra XXE: nada de DTD nem entidades externas
            f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            f.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            f.setXIncludeAware(false);
            f.setExpandEntityReferences(false);
            var builder = f.newDocumentBuilder();
            builder.setErrorHandler(new DefaultHandler() {
                @Override
                public void fatalError(SAXParseException e) throws SAXException {
                    throw e; // sem imprimir "[Fatal Error]" no console
                }
            });
            return builder.parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
        } catch (SAXException e) {
            throw new XmlInvalidoException("O XML está mal formado: " + e.getMessage(), e);
        } catch (ParserConfigurationException | IOException e) {
            throw new XmlInvalidoException("Não foi possível ler o XML.", e);
        }
    }

    private static String nome(Node n) {
        return n.getLocalName() != null ? n.getLocalName() : n.getNodeName();
    }

    /** Procura o elemento em qualquer nível abaixo de {@code raiz}, incluindo ela mesma. */
    private static Optional<Element> primeiro(Element raiz, String nome) {
        if (nome.equals(nome(raiz))) {
            return Optional.of(raiz);
        }
        NodeList lista = raiz.getElementsByTagNameNS("*", nome);
        if (lista.getLength() == 0) {
            lista = raiz.getElementsByTagName(nome);
        }
        return lista.getLength() > 0 ? Optional.of((Element) lista.item(0)) : Optional.empty();
    }

    private Optional<Element> primeiroFilho(Element pai) {
        for (Node n = pai.getFirstChild(); n != null; n = n.getNextSibling()) {
            if (n instanceof Element e) return Optional.of(e);
        }
        return Optional.empty();
    }

    private static List<Element> filhos(Element pai, String nome) {
        List<Element> r = new ArrayList<>();
        if (pai == null) return r;
        for (Node n = pai.getFirstChild(); n != null; n = n.getNextSibling()) {
            if (n instanceof Element e && nome.equals(nome(e))) r.add(e);
        }
        return r;
    }

    private static Element filho(Element pai, String nome) {
        List<Element> r = filhos(pai, nome);
        return r.isEmpty() ? null : r.getFirst();
    }

    private static String texto(Element pai, String nome) {
        Element e = filho(pai, nome);
        if (e == null) return null;
        String t = e.getTextContent().trim();
        return t.isEmpty() ? null : t;
    }

    private static BigDecimal valor(Element pai, String nome) {
        String t = texto(pai, nome);
        if (t == null) return null;
        try {
            return new BigDecimal(t);
        } catch (NumberFormatException e) {
            throw new XmlInvalidoException("O campo <" + nome + "> tem um valor que não é número: \"" + t + "\".");
        }
    }

    private static int inteiro(String t) {
        try {
            return Integer.parseInt(t);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
