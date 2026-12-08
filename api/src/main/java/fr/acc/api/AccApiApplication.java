package fr.acc.api;

import fr.acc.api.config.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
public class AccApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(AccApiApplication.class, args);
    }
}
