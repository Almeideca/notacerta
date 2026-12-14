package io.github.almeideca.notacerta.api;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI notaCertaOpenApi() {
        return new OpenAPI().info(new Info()
                .title("NotaCerta")
                .version("1.0.0")
                .description("API que valida o XML de NF-e e explica cada erro em português claro.")
                .contact(new Contact().name("Gustavo Lourenço").url("https://github.com/Almeideca"))
                .license(new License().name("MIT")));
    }
}
