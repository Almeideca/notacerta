package io.github.almeideca.notacerta.leitura;

/** O conteúdo enviado não é um XML de NF-e que dê para ler. */
public class XmlInvalidoException extends RuntimeException {
    public XmlInvalidoException(String mensagem) {
        super(mensagem);
    }

    public XmlInvalidoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
