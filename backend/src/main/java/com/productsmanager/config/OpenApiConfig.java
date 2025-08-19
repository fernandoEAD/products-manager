package com.productsmanager.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(title = "Gerenciador de Produtos - API", version = "1.0", description = "API para gerenciamento de produtos, pedidos, compradores e fornecedores."))
public class OpenApiConfig {
}