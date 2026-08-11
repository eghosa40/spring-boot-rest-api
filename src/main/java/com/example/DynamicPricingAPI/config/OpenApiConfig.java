package com.example.DynamicPricingAPI.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    public static final String BEARER_AUTH_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI eCommerceOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("E-Commerce REST API")
                        .description("""
                                A Spring Boot e-commerce backend demonstrating RESTful API design, JWT authentication, role-based access control, relational persistence, testing, and cart/product management.

                                ## Portfolio Demo — Quick Start

                                1. Open **Authentication** and execute **Log in to the portfolio demo** using the pre-filled credentials.
                                2. Copy the returned `token`.
                                3. Click **Authorize** at the top of Swagger and paste the token (Swagger adds `Bearer ` automatically).
                                4. Open **Cart** and execute **Create a cart for the authenticated user** — no body is required.
                                5. Copy the returned cart `id`.
                                6. Add seeded product ID `1` using **Add a product to your cart**.
                                7. Execute **Calculate your cart total** with that cart ID.

                                **Demo credentials:** `demo@eghosa.dev` / `Demo123!`.

                                This account is a normal `USER`; ADMIN-only `/user` operations intentionally return `403 Forbidden`.
                                """)
                        .version("0.0.1-SNAPSHOT"))
                .components(new Components().addSecuritySchemes(BEARER_AUTH_SCHEME,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
