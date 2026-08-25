package uz.java.tenzorsoft.subscribe_master;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.AuditorAware;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import uz.java.tenzorsoft.subscribe_master.repository.SubscriptionRepository;
import uz.java.tenzorsoft.subscribe_master.repository.UserRepository;
import uz.java.tenzorsoft.subscribe_master.util.CustomUserDetails;

import java.util.List;
import java.util.Optional;

@SpringBootApplication
@EnableScheduling
@EnableMethodSecurity
@EnableCaching
public class SubscribeMasterApplication {

    public static void main(String[] args) {
        SpringApplication.run(SubscribeMasterApplication.class, args);
    }

    @Bean
    public AuditorAware<Long> auditorAware() {
        return ()->{
            Authentication authentication =
                    SecurityContextHolder.getContext()
                            .getAuthentication();

            if (authentication == null
                    || !authentication.isAuthenticated()
                    || authentication instanceof AnonymousAuthenticationToken) {

                return Optional.empty();
            }

            Object principal = authentication.getPrincipal();

            if (!(principal instanceof CustomUserDetails user)) {
                return Optional.empty();
            }
            return Optional.of(user.getUserId());
        };
    }

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Subscribe Master")
                        .contact(new Contact()
                                .email("imomalirabbbimqulov@gmail.com")
                                .url("https://github.com/alibackenddev")
                                .name("Rabbimqulov Imomali")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Developer Sever")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(
                        new Components()
                                .addSecuritySchemes(
                                        "bearerAuth",
                                        new SecurityScheme()
                                                .name("Bearer Auth")
                                                .type(SecurityScheme.Type.HTTP)
                                                .scheme("bearer")
                                                .bearerFormat("JWT"))
                );

    }

}
