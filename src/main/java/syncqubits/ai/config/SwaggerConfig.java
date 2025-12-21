package syncqubits.ai.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .servers(Arrays.asList(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Local Development Server"),
                        new Server()
                                .url("http://api.example.com")
                                .description("Production Server")
                ))
                .info(new Info()
                        .title("SyncQubits AI - Testimonials API")
                        .version("1.0.0")
                        .description("Complete RESTful API for managing testimonials with full CRUD operations, " +
                                "approval workflow, pagination, and comprehensive error handling")
                        .contact(new Contact()
                                .name("SyncQubits AI Team")
                                .email("support@syncqubits.ai")
                                .url("https://syncqubits.ai"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")));
    }
}

