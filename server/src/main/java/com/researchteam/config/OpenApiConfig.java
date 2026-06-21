package com.researchteam.config;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.*;
import org.springframework.context.annotation.*;
@Configuration public class OpenApiConfig {
 @Bean OpenAPI openAPI(){return new OpenAPI().info(new Info().title("科研团队人员管理系统 API").version("v1")).addSecurityItem(new SecurityRequirement().addList("bearerAuth")).schemaRequirement("bearerAuth",new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT"));}
}

