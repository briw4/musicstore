package fr.formation.musicstore.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {
    @Bean
    public OpenAPI musicstoreApi() {
        return new OpenAPI().info(new Info().title("Music Store API").version("1.0")
                .description("Catalogue, clients, paniers, commandes et statistiques"));
    }
}
