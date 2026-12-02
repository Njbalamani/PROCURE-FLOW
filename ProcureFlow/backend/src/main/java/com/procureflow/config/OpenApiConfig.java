package com.procureflow.config;
import io.swagger.v3.oas.models.*; import io.swagger.v3.oas.models.info.Info; import io.swagger.v3.oas.models.security.*; import org.springframework.context.annotation.*;
@Configuration
public class OpenApiConfig {
  @Bean public OpenAPI api(){
    return new OpenAPI().info(new Info().title("ProcureFlow API").version("v1").description("Enterprise Procurement & Vendor Management Platform"))
      .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
      .components(new Components().addSecuritySchemes("bearerAuth", new SecurityScheme().name("bearerAuth").type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")));
  }
}
