package io.github.almeideca.notacerta.regras;

import io.github.almeideca.notacerta.dominio.NotaFiscal;
import io.github.almeideca.notacerta.dominio.NotaFiscal.Participante;
import io.github.almeideca.notacerta.dominio.Problema;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/** Confere os dígitos verificadores do CNPJ/CPF do emitente e do destinatário. */
@Component
@Order(2)
public class DocumentoRegra implements Regra {

    @Override
    public List<Problema> validar(NotaFiscal nota) {
        List<Problema> p = new ArrayList<>();
        conferir(nota.emitente(), "emitente", "emit", p);
        conferir(nota.destinatario(), "destinatário", "dest", p);
        return p;
    }

    private void conferir(Participante part, String quem, String grupo, List<Problema> p) {
        if (part == null) {
            if ("emit".equals(grupo)) {
                p.add(Problema.erro("EMITENTE_AUSENTE", "emit", "A nota não tem o grupo do emitente (<emit>)."));
            }
            return;
        }
        String doc = part.documento();
        if (doc == null) {
            if ("emit".equals(grupo)) {
                p.add(Problema.erro("DOC_EMITENTE", "emit/CNPJ", "O emitente não tem CNPJ nem CPF."));
            }
            return;
        }
        boolean cnpj = doc.length() == 14;
        boolean ok = cnpj ? DigitoVerificador.cnpjValido(doc) : DigitoVerificador.cpfValido(doc);
        if (!ok) {
            String tipo = cnpj ? "CNPJ" : doc.length() == 11 ? "CPF" : "documento";
            p.add(Problema.erro(grupo.equals("emit") ? "DOC_EMITENTE" : "DOC_DESTINATARIO",
                    grupo + "/" + (cnpj ? "CNPJ" : "CPF"),
                    "O " + tipo + " do " + quem + " (" + doc + ") é inválido: os dígitos verificadores não conferem."));
        }
    }
}
