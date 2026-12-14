package io.github.almeideca.notacerta.api;

import io.github.almeideca.notacerta.dominio.ResultadoValidacao;
import io.github.almeideca.notacerta.leitura.XmlInvalidoException;
import io.github.almeideca.notacerta.regras.Validador;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/v1/nfe")
@Tag(name = "NF-e", description = "Validação de XML de Nota Fiscal Eletrônica (modelo 55)")
public class NfeController {

    private final Validador validador;

    public NfeController(Validador validador) {
        this.validador = validador;
    }

    @PostMapping(value = "/validar",
            consumes = {MediaType.APPLICATION_XML_VALUE, MediaType.TEXT_XML_VALUE, MediaType.TEXT_PLAIN_VALUE},
            produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Valida o XML de uma NF-e enviado no corpo da requisição",
            description = "Confere chave de acesso, CNPJ/CPF, CFOP, CST/CSOSN, cálculo do ICMS e do IPI e totais. "
                    + "Devolve a lista de problemas em português, com a correção sugerida.")
    @ApiResponse(responseCode = "200", description = "Validação feita (a nota pode ter problemas: veja o campo valida)")
    @ApiResponse(responseCode = "400", description = "O conteúdo não é um XML de NF-e legível")
    public ResultadoValidacao validar(
            @RequestBody(description = "Conteúdo do XML da NF-e", required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_XML_VALUE,
                            examples = @ExampleObject(name = "NF-e com erros", value = Exemplos.NFE_COM_ERROS)))
            @org.springframework.web.bind.annotation.RequestBody String xml) {
        return validador.validar(xml);
    }

    @PostMapping(value = "/validar/arquivo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Valida um arquivo .xml de NF-e enviado como upload")
    public ResultadoValidacao validarArquivo(@RequestPart("arquivo") MultipartFile arquivo) throws IOException {
        if (arquivo.isEmpty()) {
            throw new XmlInvalidoException("O arquivo enviado está vazio.");
        }
        return validador.validar(new String(arquivo.getBytes(), StandardCharsets.UTF_8));
    }
}
