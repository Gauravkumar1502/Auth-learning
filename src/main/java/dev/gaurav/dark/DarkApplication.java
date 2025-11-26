package dev.gaurav.dark;

import dev.gaurav.dark.properties.CorsProperties;
import dev.gaurav.dark.properties.JwtProperties;
import dev.gaurav.dark.properties.ServerProperties;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.JdbcConnectionDetails;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
@EnableConfigurationProperties({
        CorsProperties.class,
        JwtProperties.class,
        ServerProperties.class
})
public class DarkApplication {

    public static void main(String[] args) {
        SpringApplication.run(DarkApplication.class, args);
    }

    @Bean
    CommandLineRunner commandLineRunner(JdbcConnectionDetails jdbcConnectionDetails) {
        return args -> {
            var details = """
                    class: %s
                    JDBC URL: %s
                    Username: %s
                    Password: %s
                    """.formatted(jdbcConnectionDetails.getClass().getName(),
                    jdbcConnectionDetails.getJdbcUrl(),
                    jdbcConnectionDetails.getUsername(),
                    jdbcConnectionDetails.getPassword());
            System.out.println("details: " + details);
            System.out.println("jdbcConnectionDetails: " + jdbcConnectionDetails);
        };
    }

}
