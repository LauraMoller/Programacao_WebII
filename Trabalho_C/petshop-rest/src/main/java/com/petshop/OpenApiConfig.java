package com.petshop;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/** Informações gerais da documentação e o esquema de autenticação JWT. */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Pet Shop API",
        version = "1.0",
        description = """
                Web Service REST do Pet Shop (Trabalho D).
                Consultas (GET) de pets e tutores são públicas.
                Inserir, alterar e remover, e gerenciar usuários, exigem token de um usuário ADMIN.
                Para se autenticar: faça POST /auth/login, copie o token e clique em "Authorize".
                """))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}
