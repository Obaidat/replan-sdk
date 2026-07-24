package com.replan.config;

import com.replan.cases.Decision;
import com.replan.loan.Loan;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String BEARER_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI replanOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("RePlan API")
                        .description("Loan Restructuring Decision Support System — case review, "
                                + "restructuring scenarios, and committee decision workflow.")
                        .version("v1")
                        .contact(new Contact().name("RePlan Backend Team")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_SCHEME))
                .schemaRequirement(BEARER_SCHEME, new SecurityScheme()
                        .name(BEARER_SCHEME)
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT"));
    }
}
