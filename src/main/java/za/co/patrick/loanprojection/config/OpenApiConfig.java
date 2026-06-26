package za.co.patrick.loanprojection.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class OpenApiConfig {

    @Bean
    OpenAPI loanProjectionOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Loan Projection Engine API")
                        .description("REST API for calculating, persisting, and comparing loan projections.")
                        .version("v1")
                        .contact(new Contact().name("Patrick"))
                        .license(new License().name("Personal portfolio project")));
    }
}

