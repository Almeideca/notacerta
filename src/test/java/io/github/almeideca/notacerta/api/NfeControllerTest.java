package io.github.almeideca.notacerta.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class NfeControllerTest {

    @Autowired
    private WebApplicationContext contexto;
    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).build();
    }

    private static String xml(String nome) throws IOException {
        try (InputStream in = NfeControllerTest.class.getResourceAsStream("/nfe/" + nome)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test
    void notaValida() throws Exception {
        mvc.perform(post("/api/v1/nfe/validar").contentType(MediaType.APPLICATION_XML).content(xml("nfe-valida.xml")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valida").value(true))
                .andExpect(jsonPath("$.erros").value(0));
    }

    @Test
    void notaComErrosListaCadaProblema() throws Exception {
        mvc.perform(post("/api/v1/nfe/validar").contentType(MediaType.APPLICATION_XML).content(xml("nfe-com-erros.xml")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valida").value(false))
                .andExpect(jsonPath("$.erros").value(8))
                .andExpect(jsonPath("$.problemas[*].codigo").value(containsInAnyOrder(
                        "CHAVE_DV", "ID_DEST", "CFOP_DESTINO", "CFOP_DESTINO",
                        "CST_INVALIDO", "ICMS_CALCULO", "IPI_CALCULO", "TOTAL_PRODUTOS")));
    }

    @Test
    void uploadDeArquivo() throws Exception {
        var arquivo = new MockMultipartFile("arquivo", "nota.xml", "text/xml", xml("nfe-valida.xml").getBytes(StandardCharsets.UTF_8));
        mvc.perform(multipart("/api/v1/nfe/validar/arquivo").file(arquivo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valida").value(true));
    }

    @Test
    void conteudoQueNaoEXmlDevolve400() throws Exception {
        mvc.perform(post("/api/v1/nfe/validar").contentType(MediaType.TEXT_PLAIN).content("isso não é xml"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.problemas[0].codigo").value("XML_INVALIDO"));
    }

    @Test
    void documentacaoSwaggerDisponivel() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("NotaCerta"));
    }
}
