package fr.formation.musicstore.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {
    @Bean
    public OpenAPI musicstoreApi() {
        return new OpenAPI().info(new Info().title("Music Store API").version("1.0")
                .description("Catalogue, clients, paniers, commandes et statistiques"))
                .components(new Components().addSecuritySchemes("bearerAuth", new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")));
    }

    @Bean
    public OpenApiCustomizer endpointSecurity() {
        return api -> api.getPaths().forEach((path, item) -> item.readOperationsMap().forEach((method, operation) -> {
            boolean publicEndpoint = path.startsWith("/api/auth/")
                    || (path.startsWith("/api/instruments") && method == PathItem.HttpMethod.GET);
            operation.setSecurity(publicEndpoint ? java.util.List.of()
                    : java.util.List.of(new SecurityRequirement().addList("bearerAuth")));
        }));
    }
}
