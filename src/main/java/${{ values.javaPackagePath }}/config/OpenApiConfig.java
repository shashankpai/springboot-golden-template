package ${{ values.javaPackage }}.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Configures the OpenAPI / Swagger UI metadata shown at {@code /swagger-ui.html}. */
@Configuration
public class OpenApiConfig {

  @Value("${spring.application.name:${{ values.serviceName }}}")
  private String applicationName;

  @Value("${server.port:${{ values.applicationPort }}}")
  private int serverPort;

  @Bean
  public OpenAPI openAPI() {
    return new OpenAPI()
        .info(
            new Info()
                .title(applicationName + " API")
                .description("${{ values.description }}")
                .version("v1")
                .contact(
                    new Contact()
                        .name("${{ values.owner }}")
                        .email("platform-engineering@example.com"))
                .license(new License().name("Apache 2.0").url("https://www.apache.org/licenses/LICENSE-2.0")))
        .servers(
            List.of(
                new Server()
                    .url("http://localhost:" + serverPort)
                    .description("Local development server")));
  }
}
