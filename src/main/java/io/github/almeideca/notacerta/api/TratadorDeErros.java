package io.github.almeideca.notacerta.api;

import io.github.almeideca.notacerta.dominio.Problema;
import io.github.almeideca.notacerta.dominio.ResultadoValidacao;
import io.github.almeideca.notacerta.leitura.XmlInvalidoException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

/** Devolve erros de leitura no mesmo formato da validação, para o cliente tratar tudo igual. */
@RestControllerAdvice
public class TratadorDeErros {

    @ExceptionHandler(XmlInvalidoException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResultadoValidacao xmlInvalido(XmlInvalidoException e) {
        return ResultadoValidacao.de(null, List.of(Problema.erro("XML_INVALIDO", "", e.getMessage())));
    }
}
