package bg.nerofinance.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Заглавие и описание на Swagger страницата: http://localhost:8080/swagger-ui.html */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI neroFinanceOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Nero Finance API")
                .version("1.0.0")
                .description("Backend за офис за бързи кредити: клиенти, продукти, промоции, "
                        + "заявки, одобрение, изплащане от каса, погасителен план и плащания.")
                .contact(new Contact().name("Nero Finance")));
    }
}
