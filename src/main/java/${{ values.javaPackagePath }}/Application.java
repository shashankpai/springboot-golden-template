package ${{ values.javaPackage }};

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Application entry point for ${{ values.serviceName }}.
 *
 * <p>Scans {@code @ConfigurationProperties} beans automatically and enables JPA auditing for
 * {@code @CreatedDate} / {@code @LastModifiedDate} population.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
@EnableJpaAuditing
public class Application {

  public static void main(String[] args) {
    SpringApplication.run(Application.class, args);
  }
}
