package dev.gaurav.dark.config;

import gg.jte.ContentType;
import gg.jte.TemplateEngine;
import gg.jte.resolve.DirectoryCodeResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
@RequiredArgsConstructor
public class JteConfig {
    private final Environment environment;

    @Bean
    public TemplateEngine templateEngine() {
        boolean isDev = environment.acceptsProfiles(Profiles.of("dev"));
        if (isDev) {
            Path templatePath = Paths.get("src", "main", "jte");
            DirectoryCodeResolver codeResolver = new DirectoryCodeResolver(templatePath);
            return TemplateEngine.create(codeResolver, ContentType.Html);
        }

        return TemplateEngine.createPrecompiled(ContentType.Html);
    }
}
