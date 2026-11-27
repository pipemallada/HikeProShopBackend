package cl.hikeshop.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

// Swagger: http://localhost:8080/swagger-ui.html
// Boton "Authorize": pegar el accessToken que entrega /api/v1/auth/login
@Configuration
@OpenAPIDefinition(
        info = @Info(title = "HikeShop API", version = "v1",
                description = "API REST de la tienda HikeShop: productos, usuarios, boletas y autenticacion con JWT."),
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}
