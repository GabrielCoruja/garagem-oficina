package com.gabriel.workshop.docs;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Configuration;

/**
 * Documentação da API, em /swagger-ui.html.
 */
@Configuration
public class OpenApiConfig implements OpenApiCustomizer {

  /**
   * Nome do esquema de segurança.
   */
  public final String schemeName = "Bearer Auth";

  @Override
  public void customise(OpenAPI openApi) {
    Info info = new Info()
        .title("Garagem Oficina")
        .description("Peças, revisões e estoque da Garagem Coruja. Entre em POST /auth/login"
            + " e mande o token no cabeçalho Authorization: Bearer <token>. As revisões abrem"
            + " sozinhas, quando a Locadora avisa a quilometragem pelo RabbitMQ.")
        .version("2.0.0");

    openApi.info(info);

    openApi.getComponents()
        .addSecuritySchemes(schemeName, new SecurityScheme()
            .type(SecurityScheme.Type.HTTP)
            .scheme("bearer")
            .bearerFormat("JWT"));

    openApi.addSecurityItem(new SecurityRequirement().addList(schemeName));
  }
}
